package grgs.primalcraft.item;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ToolActions;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import grgs.primalcraft.PrimalCraft;

/**
 * Extra area behaviors for upgraded hoe / shears / sword.
 */
@Mod.EventBusSubscriber(modid = PrimalCraft.MODID)
public final class AreaMiningEffects
{
    private static final ThreadLocal<Boolean> SWORD_AOE = ThreadLocal.withInitial(() -> false);
    /** Sweep-like bonus: 60% damage in 2.75-block radius (vanilla sweep is smaller/weaker). */
    private static final float SWORD_AOE_RATIO = 0.60f;
    private static final double SWORD_AOE_RANGE = 2.75D;

    private AreaMiningEffects()
    {
    }

    @SubscribeEvent
    public static void onHoeOrShearsUse(PlayerInteractEvent.RightClickBlock event)
    {
        Player player = event.getEntity();
        ItemStack stack = event.getItemStack();
        if (!AreaMining.hasUpgrade(stack) || player.isShiftKeyDown())
        {
            return;
        }
        Level level = event.getLevel();
        BlockPos origin = event.getPos();

        if (stack.getItem() instanceof HoeItem)
        {
            if (tryHoeArea(player, level, stack, origin, event))
            {
                event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
                event.setCanceled(true);
            }
            return;
        }

        if (stack.getItem() instanceof ShearsItem && !level.isClientSide)
        {
            // Block shearing of leaves/wool handled on break; right-click crops not needed.
        }
    }

    @SubscribeEvent
    public static void onShearSheep(PlayerInteractEvent.EntityInteract event)
    {
        if (!(event.getTarget() instanceof Sheep sheep) || event.getLevel().isClientSide)
        {
            return;
        }
        Player player = event.getEntity();
        ItemStack stack = event.getItemStack();
        if (!(stack.getItem() instanceof ShearsItem) || !AreaMining.hasUpgrade(stack) || player.isShiftKeyDown())
        {
            return;
        }
        if (!sheep.readyForShearing())
        {
            return;
        }
        // Let vanilla shear the primary sheep, then shear neighbors in 3×3.
        Level level = event.getLevel();
        BlockPos origin = sheep.blockPosition();
        AABB box = new AABB(origin.offset(-1, -1, -1), origin.offset(2, 2, 2));
        for (Sheep other : level.getEntitiesOfClass(Sheep.class, box, s -> s != sheep && s.readyForShearing()))
        {
            other.shear(SoundSource.PLAYERS);
            if (!player.getAbilities().instabuild)
            {
                stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(event.getHand()));
                if (stack.isEmpty())
                {
                    break;
                }
            }
        }
    }

    @SubscribeEvent
    public static void onSwordAreaHurt(LivingHurtEvent event)
    {
        if (SWORD_AOE.get() || event.getEntity().level().isClientSide)
        {
            return;
        }
        if (!(event.getSource().getEntity() instanceof ServerPlayer player))
        {
            return;
        }
        ItemStack weapon = player.getMainHandItem();
        if (!AreaMining.hasUpgrade(weapon)
                || !(weapon.getItem() instanceof SwordItem)
                || weapon.getItem() instanceof KnifeItem)
        {
            return;
        }
        if (player.isShiftKeyDown())
        {
            return;
        }

        LivingEntity primary = event.getEntity();
        float splash = event.getAmount() * SWORD_AOE_RATIO;
        if (splash <= 0.0f)
        {
            return;
        }

        AABB box = primary.getBoundingBox().inflate(SWORD_AOE_RANGE, 1.0D, SWORD_AOE_RANGE);
        SWORD_AOE.set(true);
        try
        {
            for (LivingEntity other : primary.level().getEntitiesOfClass(LivingEntity.class, box,
                    e -> e != primary && e != player && e.isAlive() && player.canAttack(e)))
            {
                other.hurt(event.getSource(), splash);
            }
        }
        finally
        {
            SWORD_AOE.set(false);
        }
    }

    private static boolean tryHoeArea(Player player, Level level, ItemStack stack, BlockPos origin,
                                      PlayerInteractEvent.RightClickBlock event)
    {
        BlockState originState = level.getBlockState(origin);
        boolean tilledAny = false;
        boolean harvestedAny = false;

        for (int dx = -1; dx <= 1; dx++)
        {
            for (int dz = -1; dz <= 1; dz++)
            {
                BlockPos pos = origin.offset(dx, 0, dz);
                BlockState state = level.getBlockState(pos);
                if (isMatureCrop(state))
                {
                    if (!level.isClientSide)
                    {
                        harvestCrop(level, pos, state, player);
                    }
                    harvestedAny = true;
                    continue;
                }
                BlockHitResult hit = new BlockHitResult(
                        Vec3.atCenterOf(pos), event.getFace(), pos, false);
                BlockState tilled = state.getToolModifiedState(
                        new UseOnContext(player, event.getHand(), hit),
                        ToolActions.HOE_TILL, false);
                if (tilled != null && !tilled.equals(state))
                {
                    if (!level.isClientSide)
                    {
                        level.setBlock(pos, tilled, Block.UPDATE_ALL_IMMEDIATE);
                        level.playSound(null, pos, SoundEvents.HOE_TILL, SoundSource.BLOCKS, 1.0f, 1.0f);
                        if (!player.getAbilities().instabuild)
                        {
                            stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(event.getHand()));
                        }
                    }
                    tilledAny = true;
                }
            }
        }
        return tilledAny || harvestedAny;
    }

    private static boolean isMatureCrop(BlockState state)
    {
        if (state.getBlock() instanceof CropBlock crop)
        {
            return crop.isMaxAge(state);
        }
        return false;
    }

    private static void harvestCrop(Level level, BlockPos pos, BlockState state, Player player)
    {
        if (!(level instanceof ServerLevel server))
        {
            return;
        }
        Block.dropResources(state, level, pos, level.getBlockEntity(pos), player, player.getMainHandItem());
        if (state.getBlock() instanceof CropBlock crop)
        {
            level.setBlock(pos, crop.getStateForAge(0), Block.UPDATE_ALL);
        }
        else
        {
            level.removeBlock(pos, false);
        }
    }

    public static boolean isShearsAreaBlock(BlockState state)
    {
        return state.is(BlockTags.LEAVES)
                || state.is(BlockTags.WOOL)
                || state.is(Blocks.COBWEB)
                || state.is(BlockTags.WOOL_CARPETS);
    }
}
