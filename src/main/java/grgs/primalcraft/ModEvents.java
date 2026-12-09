package grgs.primalcraft;

import grgs.primalcraft.block.ClayBlock;
import grgs.primalcraft.block.ImprovisedWorkStationBlock;
import grgs.primalcraft.block.IwsCrafting;
import grgs.primalcraft.block.JarPickup;
import grgs.primalcraft.block.ModBlocks;
import grgs.primalcraft.block.SmelterBlock;
import grgs.primalcraft.block.StoneStationBlock;
import grgs.primalcraft.block.StoneStationGrid;
import grgs.primalcraft.block.WorkStationBlock;
import grgs.primalcraft.block.WorkStationCrafting;
import grgs.primalcraft.block.entity.ClayBlockEntity;
import grgs.primalcraft.block.entity.ImprovisedWorkStationBlockEntity;
import grgs.primalcraft.block.entity.PrimalOvenBlockEntity;
import grgs.primalcraft.block.entity.SmelterBlockEntity;
import grgs.primalcraft.block.entity.StoneStationBlockEntity;
import grgs.primalcraft.fire.CharredLogBurning;
import grgs.primalcraft.item.AreaMining;
import grgs.primalcraft.item.AreaMiningBreak;
import grgs.primalcraft.item.CarveGuide;
import grgs.primalcraft.item.HammerCrushing;
import grgs.primalcraft.item.KnifeItem;
import grgs.primalcraft.item.ModItems;
import grgs.primalcraft.item.VanillaShearsReplace;
import grgs.primalcraft.pottery.ClayPatterns;
import grgs.primalcraft.util.ToolTiers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = PrimalCraft.MODID)
public final class ModEvents
{
    private static final float CONSUME_CHANCE = 0.25f;
    private static final int FIRE_SCAN_RANGE = 8;

    private ModEvents()
    {
    }

    /** Vanilla shears → iron shears (no craft; replaces minecraft:shears). */
    @SubscribeEvent
    public static void onPlayerLoginReplaceShears(PlayerEvent.PlayerLoggedInEvent event)
    {
        VanillaShearsReplace.replaceInInventory(event.getEntity());
    }

    @SubscribeEvent
    public static void onPlayerTickReplaceShears(TickEvent.PlayerTickEvent event)
    {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide)
        {
            return;
        }
        if (event.player.tickCount % 40 != 0)
        {
            return;
        }
        VanillaShearsReplace.replaceInInventory(event.player);
    }

    @SubscribeEvent
    public static void onShearsItemEntity(EntityJoinLevelEvent event)
    {
        if (event.getEntity() instanceof ItemEntity itemEntity)
        {
            VanillaShearsReplace.replaceItemEntity(itemEntity);
        }
    }

    @SubscribeEvent
    public static void onShearsPickup(EntityItemPickupEvent event)
    {
        VanillaShearsReplace.replaceItemEntity(event.getItem());
    }

    @SubscribeEvent
    public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event)
    {
        if (event.getFace() != null)
        {
            AreaMiningBreak.rememberFace(event.getEntity(), event.getFace());
        }
    }

    /** Face-aligned 3×3 for area-mining upgraded tools (sneak = single block). */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onAreaMiningBreak(BlockEvent.BreakEvent event)
    {
        if (event.isCanceled() || AreaMiningBreak.isBreakingAoe())
        {
            return;
        }
        Player player = event.getPlayer();
        if (player == null || !(event.getLevel() instanceof Level level))
        {
            return;
        }
        AreaMiningBreak.tryBreakArea(player, level, event.getPos(), event.getState());
    }

    @SubscribeEvent
    public static void onAreaMiningTooltip(ItemTooltipEvent event)
    {
        AreaMining.appendHoverText(event.getItemStack(), event.getToolTip());
    }

    /**
     * Breaking grass with any knife drops natural fiber.
     */
    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event)
    {
        Player player = event.getPlayer();
        if (player == null || player.isCreative())
        {
            return;
        }
        BlockState state = event.getState();
        if (!isHarvestableGrass(state))
        {
            return;
        }
        ItemStack tool = player.getMainHandItem();
        if (!(tool.getItem() instanceof KnifeItem))
        {
            return;
        }
        Level level = player.level();
        if (level.isClientSide)
        {
            return;
        }
        BlockPos pos = event.getPos();
        ItemStack fiber = new ItemStack(ModItems.NATURAL_FIBER.get());
        ItemEntity drop = new ItemEntity(level,
                pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, fiber);
        drop.setDefaultPickUpDelay();
        level.addFreshEntity(drop);
        tool.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(player.getUsedItemHand()));
    }

    /**
     * Hammer mining: crush stone down a tier (deepslate→cobble→gravel→sand→fine dust),
     * obsidian→shard, and 50% chance of +1 ore drop.
     */
    @SubscribeEvent
    public static void onHammerBreak(BlockEvent.BreakEvent event)
    {
        Player player = event.getPlayer();
        if (player == null)
        {
            return;
        }
        ItemStack tool = player.getMainHandItem();
        if (!HammerCrushing.isHammer(tool))
        {
            return;
        }
        Level level = player.level();
        BlockPos pos = event.getPos();
        BlockState state = event.getState();

        var crush = HammerCrushing.crushDrop(state);
        if (crush.isPresent())
        {
            event.setCanceled(true);
            if (level.isClientSide)
            {
                return;
            }
            level.removeBlock(pos, false);
            if (!player.getAbilities().instabuild)
            {
                Block.popResource(level, pos, crush.get());
                tool.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(player.getUsedItemHand()));
            }
            level.playSound(null, pos,
                    state.is(Blocks.OBSIDIAN) ? SoundEvents.GLASS_BREAK : SoundEvents.STONE_BREAK,
                    SoundSource.BLOCKS, 0.9f, state.is(Blocks.OBSIDIAN) ? 0.7f : 0.85f);
            return;
        }

        if (player.getAbilities().instabuild || level.isClientSide || !(level instanceof ServerLevel server))
        {
            return;
        }
        if (!HammerCrushing.isOre(state) || level.getRandom().nextFloat() >= 0.5f)
        {
            return;
        }
        // Bonus ore: duplicate one of the vanilla drops (same fortune/silk rules as getDrops).
        var drops = Block.getDrops(state, server, pos, level.getBlockEntity(pos), player, tool);
        for (ItemStack drop : drops)
        {
            if (!drop.isEmpty())
            {
                Block.popResource(level, pos, drop.copyWithCount(1));
                break;
            }
        }
    }

    private static boolean isHarvestableGrass(BlockState state)
    {
        return state.is(Blocks.GRASS) || state.is(Blocks.TALL_GRASS)
                || state.is(Blocks.FERN) || state.is(Blocks.LARGE_FERN);
    }

    /**
     * Main-hand flint + off-hand small stone: strike sparks, place fire.
     * 25% chance to consume flint and/or small stone (rolled separately).
     */
    @SubscribeEvent(priority = net.minecraftforge.eventbus.api.EventPriority.HIGH)
    public static void onFlintAndStone(PlayerInteractEvent.RightClickBlock event)
    {
        if (event.getHand() != InteractionHand.MAIN_HAND)
        {
            return;
        }
        Player player = event.getEntity();
        ItemStack main = player.getMainHandItem();
        ItemStack off = player.getOffhandItem();
        if (!main.is(Items.FLINT) || !off.is(ModItems.SMALL_STONE.get()))
        {
            return;
        }

        Level level = event.getLevel();
        BlockPos clicked = event.getPos();
        BlockState clickedState = level.getBlockState(clicked);

        // Primal Oven with fuel: light inner fire instead of placing world fire.
        if (clickedState.is(ModBlocks.PRIMAL_OVEN.get())
                && level.getBlockEntity(clicked) instanceof PrimalOvenBlockEntity oven
                && oven.hasFuel())
        {
            if (!level.isClientSide && oven.tryLight())
            {
                level.playSound(null, clicked, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0f,
                        level.getRandom().nextFloat() * 0.4f + 0.8f);
                if (!player.getAbilities().instabuild)
                {
                    if (level.getRandom().nextFloat() < CONSUME_CHANCE)
                    {
                        main.shrink(1);
                    }
                    if (level.getRandom().nextFloat() < CONSUME_CHANCE)
                    {
                        off.shrink(1);
                    }
                }
            }
            player.swing(InteractionHand.MAIN_HAND, true);
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
            return;
        }

        if (clickedState.is(ModBlocks.SMELTER.get()))
        {
            BlockPos masterPos = SmelterBlock.getMasterPos(clicked, clickedState);
            BlockState master = level.getBlockState(masterPos);
            if (master.is(ModBlocks.SMELTER.get())
                    && !master.getValue(SmelterBlock.LIT)
                    && level.getBlockEntity(masterPos) instanceof SmelterBlockEntity smelter
                    && smelter.hasBurnableFuel())
            {
                if (!level.isClientSide)
                {
                    level.setBlock(masterPos, master.setValue(SmelterBlock.LIT, true), Block.UPDATE_ALL);
                    level.playSound(null, masterPos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0f,
                            level.getRandom().nextFloat() * 0.4f + 0.8f);
                    if (!player.getAbilities().instabuild)
                    {
                        if (level.getRandom().nextFloat() < CONSUME_CHANCE)
                        {
                            main.shrink(1);
                        }
                        if (level.getRandom().nextFloat() < CONSUME_CHANCE)
                        {
                            off.shrink(1);
                        }
                    }
                }
                player.swing(InteractionHand.MAIN_HAND, true);
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
                return;
            }
        }

        Direction face = event.getFace();
        if (face == null)
        {
            return;
        }
        BlockPos firePos = clicked.relative(face);
        if (!BaseFireBlock.canBePlacedAt(level, firePos, face))
        {
            return;
        }

        if (!level.isClientSide)
        {
            BlockState fireState = BaseFireBlock.getState(level, firePos);
            level.setBlock(firePos, fireState, 11);
            level.playSound(null, firePos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0f,
                    level.getRandom().nextFloat() * 0.4f + 0.8f);

            if (!player.getAbilities().instabuild)
            {
                if (level.getRandom().nextFloat() < CONSUME_CHANCE)
                {
                    main.shrink(1);
                }
                if (level.getRandom().nextFloat() < CONSUME_CHANCE)
                {
                    off.shrink(1);
                }
            }

            // Start burn timers; logs burn away after CHAR_DELAY_TICKS (not instantly).
            CharredLogBurning.noteFireAt(level, firePos);
        }

        player.swing(InteractionHand.MAIN_HAND, true);
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
    }

    /**
     * Fiber / string on clay (on potter's bench) cuts a blank 16×16×1 mold slab.
     */
    @SubscribeEvent
    public static void onCutClayMold(PlayerInteractEvent.RightClickBlock event)
    {
        if (event.getHand() != InteractionHand.MAIN_HAND)
        {
            return;
        }
        ItemStack stack = event.getItemStack();
        if (!stack.is(ModItems.NATURAL_FIBER.get()) && !stack.is(Items.STRING))
        {
            return;
        }
        Player player = event.getEntity();
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);
        if (!state.is(ModBlocks.CLAY_BLOCK.get()))
        {
            return;
        }
        if (!ClayBlock.isOnPottersBench(level, pos))
        {
            return;
        }
        if (!(level.getBlockEntity(pos) instanceof ClayBlockEntity clay))
        {
            return;
        }

        if (!level.isClientSide)
        {
            if (clay.cutMoldSlab())
            {
                ItemStack mold = new ItemStack(ModItems.CLAY_MOLD.get());
                Block.popResource(level, pos.above(), mold);
                level.playSound(null, pos, SoundEvents.SHEEP_SHEAR, SoundSource.BLOCKS, 0.7f, 1.15f);
            }
        }
        player.swing(event.getHand(), true);
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
    }

    /**
     * Chisel carving on clay (replaces freehand stick carving). Protected by the selected clay guide.
     * Handled here so sneak+item still works.
     */
    @SubscribeEvent
    public static void onCarveClayWithChisel(PlayerInteractEvent.RightClickBlock event)
    {
        if (event.getHand() != InteractionHand.MAIN_HAND)
        {
            return;
        }
        ItemStack stack = event.getItemStack();
        if (!CarveGuide.isChisel(stack))
        {
            return;
        }
        Player player = event.getEntity();
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);
        if (!state.is(ModBlocks.CLAY_BLOCK.get()))
        {
            return;
        }
        if (!ClayBlock.isOnPottersBench(level, pos))
        {
            return;
        }
        if (!(level.getBlockEntity(pos) instanceof ClayBlockEntity clay))
        {
            return;
        }
        Integer layer = ClayBlock.hitToLayer(pos, event.getHitVec().getLocation(), clay);
        if (layer == null)
        {
            return;
        }

        // Require a clay guide selected so the gabarito applies.
        var guide = CarveGuide.getSelected(stack, CarveGuide.Kind.CLAY);
        if (guide.isEmpty())
        {
            player.swing(event.getHand(), true);
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.FAIL);
            return;
        }

        if (!level.isClientSide)
        {
            boolean changed;
            if (player.isShiftKeyDown())
            {
                if (!CarveGuide.canCarveClayHole(stack, layer, clay.getSize(layer), clay.getHole(layer)))
                {
                    event.setCanceled(true);
                    event.setCancellationResult(InteractionResult.FAIL);
                    return;
                }
                changed = clay.carveHole(layer);
            }
            else
            {
                if (!CarveGuide.canShrinkClayLayer(stack, layer, clay.getSize(layer)))
                {
                    event.setCanceled(true);
                    event.setCancellationResult(InteractionResult.FAIL);
                    return;
                }
                changed = clay.shrinkLayer(layer);
            }
            if (changed)
            {
                if (!player.getAbilities().instabuild)
                {
                    stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(event.getHand()));
                }
                level.playSound(null, pos, SoundEvents.GRAVEL_HIT, SoundSource.BLOCKS, 0.6f,
                        player.isShiftKeyDown() ? 1.35f : 1.2f);
                if (level.getBlockEntity(pos) instanceof ClayBlockEntity stillClay)
                {
                    ClayPatterns.match(stillClay).ifPresent(result ->
                    {
                        level.removeBlock(pos, false);
                        Block.popResource(level, pos, result);
                        level.playSound(null, pos, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 0.9f, 1.0f);
                    });
                }
            }
        }
        player.swing(event.getHand(), true);
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
    }

    /**
     * Right-click a stone pile cell with a chisel to remove only that 4×4×4 pebble.
     * Pickaxe (flint+) still breaks the whole pile.
     */
    @SubscribeEvent
    public static void onChiselStonePileCell(PlayerInteractEvent.RightClickBlock event)
    {
        if (event.getHand() != InteractionHand.MAIN_HAND)
        {
            return;
        }
        ItemStack stack = event.getItemStack();
        if (!CarveGuide.isChisel(stack))
        {
            return;
        }
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);
        Direction face = event.getFace();
        if (face == null)
        {
            return;
        }

        // Empty IWS bottom layer: demote to pile then clear the pointed cell.
        if (state.is(ModBlocks.IMPROVISED_WORK_STATION.get())
                && level.getBlockEntity(pos) instanceof ImprovisedWorkStationBlockEntity iws
                && !iws.hasItem()
                && !iws.hasKnapping())
        {
            Vec3 loc = event.getHitVec().getLocation();
            Vec3 into = loc.subtract(face.getStepX() * 0.001D, face.getStepY() * 0.001D, face.getStepZ() * 0.001D);
            int[] cell = StoneStationBlock.hitToCell(pos, into);
            if (cell[1] != 0)
            {
                return;
            }
            Player player = event.getEntity();
            if (!level.isClientSide)
            {
                long mask = StoneStationGrid.BOTTOM_LAYER_MASK
                        & ~(1L << StoneStationGrid.index(cell[0], cell[1], cell[2]));
                level.setBlock(pos, ModBlocks.STONE_PILE.get().defaultBlockState(), 3);
                if (level.getBlockEntity(pos) instanceof StoneStationBlockEntity pile)
                {
                    pile.setCellsMask(mask);
                }
                Block.popResource(level, pos, new ItemStack(ModItems.SMALL_STONE.get()));
                if (!player.getAbilities().instabuild)
                {
                    stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(event.getHand()));
                }
                level.playSound(null, pos, SoundEvents.STONE_HIT, SoundSource.BLOCKS, 0.7f, 1.3f);
            }
            player.swing(event.getHand(), true);
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
            return;
        }

        if (!state.is(ModBlocks.STONE_PILE.get())
                || !(level.getBlockEntity(pos) instanceof StoneStationBlockEntity pile))
        {
            return;
        }

        Vec3 loc = event.getHitVec().getLocation();
        Vec3 into = loc.subtract(face.getStepX() * 0.001D, face.getStepY() * 0.001D, face.getStepZ() * 0.001D);
        int[] cell = StoneStationBlock.hitToCell(pos, into);
        if (!pile.isFilled(cell[0], cell[1], cell[2]))
        {
            return;
        }

        Player player = event.getEntity();
        if (!level.isClientSide)
        {
            if (pile.clear(cell[0], cell[1], cell[2]))
            {
                Block.popResource(level, pos, new ItemStack(ModItems.SMALL_STONE.get()));
                if (!player.getAbilities().instabuild)
                {
                    stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(event.getHand()));
                }
                level.playSound(null, pos, SoundEvents.STONE_HIT, SoundSource.BLOCKS, 0.7f, 1.3f);
            }
        }
        player.swing(event.getHand(), true);
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
    }

    /**
     * Clay / fired jars can only be collected with crucible tongs (creative exempt).
     */
    @SubscribeEvent
    public static void onBreakJarWithoutTongs(BlockEvent.BreakEvent event)
    {
        Player player = event.getPlayer();
        if (player == null || player.getAbilities().instabuild)
        {
            return;
        }
        if (JarPickup.isJarBlock(event.getState()))
        {
            event.setCanceled(true);
        }
    }

    /**
     * Ground small_stone / stone pile: cancel break unless holding a flint+ pickaxe (creative exempt).
     */
    @SubscribeEvent
    public static void onBreakSmallStone(BlockEvent.BreakEvent event)
    {
        Player player = event.getPlayer();
        if (player == null || player.getAbilities().instabuild)
        {
            return;
        }
        BlockState state = event.getState();
        if (!state.is(ModBlocks.SMALL_STONE.get()) && !state.is(ModBlocks.STONE_PILE.get()))
        {
            return;
        }
        if (!ToolTiers.isFlintOrBetterPickaxe(player.getMainHandItem()))
        {
            event.setCanceled(true);
        }
    }

    /**
     * Vanilla clay block placed onto / above an Improvised Potter's Bench becomes primalcraft:clay_block.
     */
    @SubscribeEvent
    public static void onPlaceClayOnPottersBench(PlayerInteractEvent.RightClickBlock event)
    {
        ItemStack stack = event.getItemStack();
        if (!stack.is(Items.CLAY))
        {
            return;
        }
        Player player = event.getEntity();
        Level level = event.getLevel();
        BlockPos clicked = event.getPos();
        Direction face = event.getFace();
        if (face == null)
        {
            return;
        }

        BlockPos placePos = clicked.relative(face);
        // Only convert when the clay would sit directly on the Improvised Potter's Bench.
        if (!level.getBlockState(placePos.below()).is(ModBlocks.IMPROVISED_POTTERS_BENCH.get()))
        {
            return;
        }
        if (!level.getBlockState(placePos).canBeReplaced())
        {
            return;
        }
        BlockState clayState = ModBlocks.CLAY_BLOCK.get().defaultBlockState();
        if (!clayState.canSurvive(level, placePos))
        {
            return;
        }

        if (!level.isClientSide)
        {
            level.setBlock(placePos, clayState, 3);
            if (!player.getAbilities().instabuild)
            {
                stack.shrink(1);
            }
            level.playSound(null, placePos, SoundEvents.GRAVEL_PLACE, SoundSource.BLOCKS, 0.8f, 1.0f);
        }
        player.swing(event.getHand(), true);
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
    }

    /**
     * Vanilla flint / stick place on empty IWS or Work Station.
     * If the station already has parts that can accept the item, fall through to block use.
     */
    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event)
    {
        ItemStack stack = event.getItemStack();
        if (!stack.is(Items.FLINT) && !stack.is(Items.STICK))
        {
            return;
        }
        // Flint + small stone is handled by onFlintAndStone.
        if (stack.is(Items.FLINT) && event.getEntity().getOffhandItem().is(ModItems.SMALL_STONE.get()))
        {
            return;
        }

        Player player = event.getEntity();
        Level level = event.getLevel();
        BlockPos clicked = event.getPos();
        BlockState state = level.getBlockState(clicked);
        boolean iws = state.is(ModBlocks.IMPROVISED_WORK_STATION.get());
        boolean ws = state.is(ModBlocks.WORK_STATION.get());
        if (!iws && !ws)
        {
            return;
        }
        if (!(level.getBlockEntity(clicked) instanceof ImprovisedWorkStationBlockEntity station))
        {
            return;
        }
        if (station.hasKnapping() || station.hasMold())
        {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.FAIL);
            return;
        }
        if (station.hasItem())
        {
            boolean canAdd = iws
                    ? IwsCrafting.canAdd(station.getItems(), stack)
                    : WorkStationCrafting.canAdd(station.getItems(), stack);
            if (canAdd)
            {
                return; // let block.use place via tryPlace
            }
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.FAIL);
            return;
        }

        if (!level.isClientSide)
        {
            Direction facing = player.getDirection().getOpposite();
            if (iws)
            {
                level.setBlock(clicked, state.setValue(ImprovisedWorkStationBlock.FACING, facing), 3);
            }
            else
            {
                level.setBlock(clicked, state.setValue(WorkStationBlock.FACING, facing), 3);
            }
            if (level.getBlockEntity(clicked) instanceof ImprovisedWorkStationBlockEntity fresh)
            {
                fresh.tryPlaceSurface(stack);
            }
            if (!player.getAbilities().instabuild)
            {
                stack.shrink(1);
            }
            level.playSound(null, clicked, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.8f, 1.1f);
        }

        player.swing(event.getHand(), true);
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
    }

    /**
     * Spreading / lingering fire chars nearby logs after a short burn (instead of destroying them).
     */
    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event)
    {
        if (event.phase != TickEvent.Phase.END || event.level.isClientSide)
        {
            return;
        }
        if (!(event.level instanceof ServerLevel level))
        {
            return;
        }
        // Every 5 ticks keeps timers accurate without scanning every tick.
        if (level.getGameTime() % 5L != 0L)
        {
            return;
        }
        for (ServerPlayer player : level.players())
        {
            CharredLogBurning.tickArea(level, player.blockPosition(), FIRE_SCAN_RANGE);
            wetFineDustNear(level, player.blockPosition());
        }
    }

    /** Fine dust dropped into water becomes clay ball (same stack count). */
    private static void wetFineDustNear(ServerLevel level, BlockPos center)
    {
        AABB box = new AABB(center).inflate(FIRE_SCAN_RANGE);
        for (ItemEntity entity : level.getEntitiesOfClass(ItemEntity.class, box))
        {
            ItemStack stack = entity.getItem();
            if (stack.isEmpty() || !stack.is(ModItems.FINE_DUST.get()) || !entity.isInWater())
            {
                continue;
            }
            entity.setItem(new ItemStack(Items.CLAY_BALL, stack.getCount()));
            level.playSound(null, entity.blockPosition(),
                    SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, 0.35f, 1.2f);
        }
    }

    @SubscribeEvent
    public static void onNeighborNotify(BlockEvent.NeighborNotifyEvent event)
    {
        if (event.getLevel().isClientSide())
        {
            return;
        }
        if (!(event.getLevel() instanceof ServerLevel level))
        {
            return;
        }
        if (CharredLogBurning.isFire(event.getState()))
        {
            CharredLogBurning.noteFireAt(level, event.getPos());
        }
    }
}
