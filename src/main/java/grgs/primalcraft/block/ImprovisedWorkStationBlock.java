package grgs.primalcraft.block;

import grgs.primalcraft.block.entity.FiredClayJarBlockEntity;
import grgs.primalcraft.block.entity.ImprovisedWorkStationBlockEntity;
import grgs.primalcraft.block.entity.ModBlockEntities;
import grgs.primalcraft.item.CarveGuide;
import grgs.primalcraft.item.ClayMoldItem;
import grgs.primalcraft.item.CrucibleTongsItem;
import grgs.primalcraft.item.HammerItem;
import grgs.primalcraft.item.ModItems;
import grgs.primalcraft.pottery.MoldCasting;
import grgs.primalcraft.util.ToolTiers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Bottom stone platform. Tool assembly + flint-shard knapping (pixel NBT on the block entity).
 */
public class ImprovisedWorkStationBlock extends HorizontalDirectionalBlock implements EntityBlock
{
    /** Top of the bottom pebble layer / item frame height. */
    public static final float PLATFORM_HEIGHT = StoneStationGrid.CELL_PX / 16.0f;

    public ImprovisedWorkStationBlock()
    {
        super(BlockBehaviour.Properties.of()
                .mapColor(MapColor.STONE)
                .strength(0.4f)
                .sound(SoundType.STONE)
                .noOcclusion());
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        builder.add(FACING);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context)
    {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state)
    {
        return new ImprovisedWorkStationBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                  BlockEntityType<T> type)
    {
        if (level.isClientSide || type != ModBlockEntities.IMPROVISED_WORK_STATION.get())
        {
            return null;
        }
        return (lvl, pos, st, be) -> ImprovisedWorkStationBlockEntity.tick(
                lvl, pos, st, (ImprovisedWorkStationBlockEntity) be);
    }

    @Override
    public RenderShape getRenderShape(BlockState state)
    {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context)
    {
        if (level.getBlockEntity(pos) instanceof ImprovisedWorkStationBlockEntity station)
        {
            return station.platformShape();
        }
        return Shapes.box(0, 0, 0, 1, PLATFORM_HEIGHT, 1);
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context)
    {
        return getShape(state, level, pos, context);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit)
    {
        if (hand != InteractionHand.MAIN_HAND)
        {
            return InteractionResult.PASS;
        }
        if (!(level.getBlockEntity(pos) instanceof ImprovisedWorkStationBlockEntity station))
        {
            return InteractionResult.PASS;
        }

        ItemStack held = player.getItemInHand(hand);

        if (held.getItem() instanceof ClayMoldItem mold
                && !station.hasItem()
                && !station.hasKnapping()
                && !station.hasMold())
        {
            if (!level.isClientSide)
            {
                Direction facing = player.getDirection().getOpposite();
                level.setBlock(pos, state.setValue(FACING, facing), 3);
                if (level.getBlockEntity(pos) instanceof ImprovisedWorkStationBlockEntity fresh)
                {
                    fresh.startMold(mold.getMoldType(), mold.isFired());
                }
                if (!player.getAbilities().instabuild)
                {
                    held.shrink(1);
                }
                level.playSound(null, pos, SoundEvents.GRAVEL_PLACE, SoundSource.BLOCKS, 0.7f, 1.1f);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        // Clay mold on station: empty hand picks up; tongs pour molten; tool part imprints cavity.
        if (station.hasMold())
        {
            if (CrucibleTongsItem.isTongs(held) && CrucibleTongsItem.hasHeldJar(held))
            {
                return tryPourFromTongs(level, pos, player, hand, station);
            }
            if (held.isEmpty())
            {
                if (station.isCasting())
                {
                    return InteractionResult.FAIL;
                }
                if (!level.isClientSide)
                {
                    if (station.hasItem())
                    {
                        for (ItemStack taken : station.takeAll())
                        {
                            if (!player.addItem(taken))
                            {
                                popResource(level, pos.above(), taken);
                            }
                        }
                    }
                    else
                    {
                        ItemStack taken = station.takeMoldAsItem();
                        if (!taken.isEmpty() && !player.addItem(taken))
                        {
                            popResource(level, pos.above(), taken);
                        }
                    }
                    level.playSound(null, pos, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 0.8f, 1.0f);
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
            var moldType = grgs.primalcraft.pottery.ClayMoldType.fromToolPart(held);
            if (moldType.isPresent() && !station.isMoldFired())
            {
                if (station.hasItem() || station.isCasting())
                {
                    return InteractionResult.FAIL;
                }
                if (!level.isClientSide && station.tryInsertToolPart(held))
                {
                    if (!player.getAbilities().instabuild)
                    {
                        held.shrink(1);
                    }
                    level.playSound(null, pos, SoundEvents.GRAVEL_HIT, SoundSource.BLOCKS, 0.7f, 0.9f);
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
            return InteractionResult.PASS;
        }

        // Knapping: main = small stick, offhand = small stone.
        if (station.hasKnapping())
        {
            if (held.isEmpty())
            {
                if (!level.isClientSide)
                {
                    ItemStack taken = station.takeKnappingAsItem();
                    if (!taken.isEmpty())
                    {
                        if (!player.addItem(taken))
                        {
                            popResource(level, pos.above(), taken);
                        }
                        level.playSound(null, pos, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 0.8f, 1.0f);
                    }
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }

            // Knapping requires a chisel (obsidian: amethyst+ tier).
            boolean obsidianPlate = station.getKnappingMaterial()
                    == grgs.primalcraft.knapping.KnappingMaterial.OBSIDIAN;
            boolean chisel = CarveGuide.isChisel(held);
            if (!chisel)
            {
                return InteractionResult.PASS;
            }
            if (obsidianPlate && !CarveGuide.canCarveObsidian(held))
            {
                return InteractionResult.FAIL;
            }
            var guide = CarveGuide.getSelected(held, CarveGuide.Kind.FLINT);
            if (guide.isEmpty())
            {
                return InteractionResult.FAIL;
            }

            Direction facing = state.getValue(FACING);
            int[] pixel = FlintShardBlock.hitToPixel(facing, hit.getLocation(), pos, station::hasKnappingPixel);
            if (pixel == null)
            {
                return InteractionResult.PASS;
            }
            if (!station.hasKnappingPixel(pixel[0], pixel[1]))
            {
                return InteractionResult.PASS;
            }
            if (CarveGuide.isFlintPixelProtected(held, pixel[0], pixel[1]))
            {
                return InteractionResult.FAIL;
            }

            if (!level.isClientSide && station.fractureKnappingPixel(pixel[0], pixel[1]))
            {
                level.playSound(null, pos, SoundEvents.STONE_HIT, SoundSource.BLOCKS, 0.7f, 1.25f);
                if (!player.getAbilities().instabuild)
                {
                    held.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
                }
                station.matchKnappingResult().ifPresent(result ->
                {
                    station.clearKnapping();
                    popResource(level, pos.above(), result);
                    level.playSound(null, pos, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 0.9f, 1.0f);
                });
            }
            player.swing(hand, true);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        // Empty hand → take craft / surface items.
        if (held.isEmpty())
        {
            if (!station.hasItem())
            {
                return InteractionResult.PASS;
            }
            if (!level.isClientSide)
            {
                for (ItemStack taken : station.takeAll())
                {
                    if (!player.addItem(taken))
                    {
                        popResource(level, pos.above(), taken);
                    }
                }
                level.playSound(null, pos, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 0.8f, 1.0f);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        // Small stone: work flint→plate / stick→small stick; finish craft; or demote empty IWS.
        if (held.is(ModItems.SMALL_STONE.get()))
        {
            if (!station.hasItem())
            {
                return InteractionResult.PASS; // SmallStoneItem → stone pile
            }
            if (station.getItems().size() == 1
                    && (station.getItem().is(Items.FLINT) || station.getItem().is(Items.STICK)))
            {
                if (!level.isClientSide && station.tryWorkSurfaceWithStone())
                {
                    level.playSound(null, pos, SoundEvents.STONE_HIT, SoundSource.BLOCKS, 0.8f, 1.1f);
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
            if (!IwsCrafting.isValidBinder(station.getItems(), held))
            {
                return InteractionResult.FAIL;
            }
            if (!level.isClientSide)
            {
                if (station.tryCompleteCraft())
                {
                    if (!player.getAbilities().instabuild)
                    {
                        held.shrink(1);
                    }
                    level.playSound(null, pos, SoundEvents.ITEM_BREAK, SoundSource.BLOCKS, 1.0f, 0.9f);
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        // Fiber / string finishes non-knife assemblies.
        if (IwsCrafting.isCordBinder(held))
        {
            if (!IwsCrafting.isValidBinder(station.getItems(), held))
            {
                return InteractionResult.FAIL;
            }
            if (!level.isClientSide)
            {
                if (station.tryCompleteCraft())
                {
                    if (!player.getAbilities().instabuild)
                    {
                        held.shrink(1);
                    }
                    level.playSound(null, pos, SoundEvents.ITEM_BREAK, SoundSource.BLOCKS, 1.0f, 0.9f);
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        // Hammer: same surface work as stone + finish any valid IWS craft.
        if (held.getItem() instanceof HammerItem)
        {
            if (!station.hasItem())
            {
                return InteractionResult.FAIL;
            }
            if (station.getItems().size() == 1
                    && (station.getItem().is(Items.FLINT) || station.getItem().is(Items.STICK)))
            {
                if (!level.isClientSide && station.tryWorkSurface())
                {
                    held.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
                    level.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.45f, 1.4f);
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
            if (IwsCrafting.tryCraft(station.getItems()).isEmpty())
            {
                return InteractionResult.FAIL;
            }
            if (!level.isClientSide)
            {
                if (station.tryCompleteCraft())
                {
                    held.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
                    level.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.55f, 1.35f);
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        if (!IwsCrafting.isPlaceable(held))
        {
            return InteractionResult.PASS;
        }

        if (!IwsCrafting.canAdd(station.getItems(), held))
        {
            return InteractionResult.FAIL;
        }

        if (!level.isClientSide)
        {
            if (!station.hasItem())
            {
                Direction facing = player.getDirection().getOpposite();
                level.setBlock(pos, state.setValue(FACING, facing), 3);
            }
            if (level.getBlockEntity(pos) instanceof ImprovisedWorkStationBlockEntity fresh
                    && fresh.tryPlace(held))
            {
                if (!player.getAbilities().instabuild)
                {
                    held.shrink(1);
                }
                level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.8f, 1.1f);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    static InteractionResult tryPourFromTongs(Level level, BlockPos pos, Player player,
                                              InteractionHand hand,
                                              ImprovisedWorkStationBlockEntity station)
    {
        if (station.isCasting() || !station.isMoldFired() || station.getMoldType() == null)
        {
            return InteractionResult.FAIL;
        }
        ItemStack tongs = player.getItemInHand(hand);
        ItemStack jar = CrucibleTongsItem.getHeldJar(tongs);
        var metalOpt = FiredClayJarBlockEntity.metalOf(jar);
        if (metalOpt.isEmpty())
        {
            return InteractionResult.FAIL;
        }
        int cost = station.getMoldType().castCostMb();
        if (FiredClayJarBlockEntity.moltenOf(jar) < cost
                || MoldCasting.partFor(metalOpt.get(), station.getMoldType()).isEmpty())
        {
            return InteractionResult.FAIL;
        }
        if (!level.isClientSide)
        {
            if (!FiredClayJarBlockEntity.consumeMolten(jar, cost))
            {
                return InteractionResult.FAIL;
            }
            CrucibleTongsItem.setHeldJar(tongs, jar);
            player.setItemInHand(hand, tongs);
            if (!station.tryStartCast(metalOpt.get()))
            {
                return InteractionResult.FAIL;
            }
            level.playSound(null, pos, SoundEvents.BUCKET_EMPTY_LAVA, SoundSource.BLOCKS, 0.55f, 1.15f);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder)
    {
        List<ItemStack> drops = new ArrayList<>();
        ItemStack tool = builder.getParameter(LootContextParams.TOOL);
        if (tool == null || !ToolTiers.isFlintOrBetterPickaxe(tool))
        {
            return drops;
        }
        drops.add(new ItemStack(ModItems.SMALL_STONE.get(), 16));
        BlockEntity be = builder.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        if (be instanceof ImprovisedWorkStationBlockEntity station)
        {
            for (ItemStack stack : station.getItems())
            {
                drops.add(stack.copy());
            }
            if (station.hasKnapping())
            {
                drops.add(station.createKnappingItem());
            }
            if (station.hasMold())
            {
                ItemStack mold = station.createMoldItem();
                if (!mold.isEmpty())
                {
                    drops.add(mold);
                }
            }
        }
        return drops;
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving)
    {
        if (!state.is(newState.getBlock()))
        {
            super.onRemove(state, level, pos, newState, isMoving);
        }
    }
}
