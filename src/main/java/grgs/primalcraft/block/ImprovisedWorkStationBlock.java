package grgs.primalcraft.block;

import grgs.primalcraft.block.entity.ImprovisedWorkStationBlockEntity;
import grgs.primalcraft.item.ModItems;
import grgs.primalcraft.util.ToolTiers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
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

            if (!held.is(ModItems.SMALL_STICK.get())
                    || !player.getOffhandItem().is(ModItems.SMALL_STONE.get()))
            {
                return InteractionResult.PASS;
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

            if (!level.isClientSide && station.fractureKnappingPixel(pixel[0], pixel[1]))
            {
                level.playSound(null, pos, SoundEvents.STONE_HIT, SoundSource.BLOCKS, 0.7f, 1.25f);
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

        // Empty hand → take craft items.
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

        // Small stone with empty top → SmallStoneItem demotes to pile.
        if (held.is(ModItems.SMALL_STONE.get()) && !station.hasItem())
        {
            return InteractionResult.PASS;
        }

        // Finish assembly: knife needs small stone; tools/sword need fiber or string.
        if (held.is(ModItems.SMALL_STONE.get()) || IwsCrafting.isCordBinder(held))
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
