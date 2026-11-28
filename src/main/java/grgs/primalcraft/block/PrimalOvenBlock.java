package grgs.primalcraft.block;

import grgs.primalcraft.block.entity.ModBlockEntities;
import grgs.primalcraft.block.entity.PrimalOvenBlockEntity;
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
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Built from a Stone Pile when the 4-layer Primal Oven pebble pattern is completed.
 * FACING points toward the side that was the diagram bottom (toward the builder).
 * Accepts charcoal as fuel; flint+stone / flint & steel lights an inner fire.
 */
public class PrimalOvenBlock extends HorizontalDirectionalBlock implements EntityBlock
{
    private static final Map<Direction, VoxelShape> SHAPES = new EnumMap<>(Direction.class);

    static
    {
        for (Direction facing : Direction.Plane.HORIZONTAL)
        {
            SHAPES.put(facing, shapeFromMask(StoneStationGrid.ovenMask(facing)));
        }
    }

    public PrimalOvenBlock()
    {
        super(BlockBehaviour.Properties.of()
                .mapColor(MapColor.STONE)
                .strength(0.8f)
                .sound(SoundType.STONE)
                .noOcclusion());
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    private static VoxelShape shapeFromMask(long mask)
    {
        VoxelShape shape = Shapes.empty();
        for (int cy = 0; cy < StoneStationGrid.SIZE; cy++)
        {
            for (int cz = 0; cz < StoneStationGrid.SIZE; cz++)
            {
                for (int cx = 0; cx < StoneStationGrid.SIZE; cx++)
                {
                    if ((mask & (1L << StoneStationGrid.index(cx, cy, cz))) == 0)
                    {
                        continue;
                    }
                    int x0 = cx * StoneStationGrid.CELL_PX;
                    int y0 = cy * StoneStationGrid.CELL_PX;
                    int z0 = cz * StoneStationGrid.CELL_PX;
                    shape = Shapes.or(shape, Block.box(x0, y0, z0,
                            x0 + StoneStationGrid.CELL_PX,
                            y0 + StoneStationGrid.CELL_PX,
                            z0 + StoneStationGrid.CELL_PX));
                }
            }
        }
        return shape.optimize();
    }

    public static VoxelShape shapeFor(Direction facing)
    {
        return SHAPES.getOrDefault(facing, Shapes.block());
    }

    public static long cellsFor(Direction facing)
    {
        return StoneStationGrid.ovenMask(facing);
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
        return new PrimalOvenBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                  BlockEntityType<T> type)
    {
        if (type != ModBlockEntities.PRIMAL_OVEN.get())
        {
            return null;
        }
        return (lvl, pos, st, be) -> PrimalOvenBlockEntity.tick(lvl, pos, st, (PrimalOvenBlockEntity) be);
    }

    @Override
    public RenderShape getRenderShape(BlockState state)
    {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context)
    {
        return shapeFor(state.getValue(FACING));
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context)
    {
        return shapeFor(state.getValue(FACING));
    }

    @Override
    public VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos pos)
    {
        return Shapes.empty();
    }

    @Override
    public int getLightEmission(BlockState state, BlockGetter level, BlockPos pos)
    {
        if (level.getBlockEntity(pos) instanceof PrimalOvenBlockEntity oven && oven.isLit())
        {
            return 12;
        }
        return 0;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit)
    {
        if (hand != InteractionHand.MAIN_HAND)
        {
            return InteractionResult.PASS;
        }
        if (!(level.getBlockEntity(pos) instanceof PrimalOvenBlockEntity oven))
        {
            return InteractionResult.PASS;
        }

        ItemStack held = player.getItemInHand(hand);

        if (held.is(Items.CHARCOAL))
        {
            if (!level.isClientSide && oven.tryInsertCharcoal(held))
            {
                if (!player.getAbilities().instabuild)
                {
                    held.shrink(1);
                }
                level.playSound(null, pos, SoundEvents.BUNDLE_INSERT, SoundSource.BLOCKS, 0.7f, 0.8f);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        if (held.is(Items.FLINT_AND_STEEL) || isFlintAndStone(player, held))
        {
            if (!oven.hasFuel())
            {
                return InteractionResult.FAIL;
            }
            if (!level.isClientSide && oven.tryLight())
            {
                level.playSound(null, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0f,
                        level.getRandom().nextFloat() * 0.4f + 0.8f);
                if (held.is(Items.FLINT_AND_STEEL))
                {
                    held.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
                }
                else if (!player.getAbilities().instabuild)
                {
                    if (level.getRandom().nextFloat() < 0.25f)
                    {
                        held.shrink(1);
                    }
                    ItemStack off = player.getOffhandItem();
                    if (off.is(ModItems.SMALL_STONE.get()) && level.getRandom().nextFloat() < 0.25f)
                    {
                        off.shrink(1);
                    }
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        if (held.isEmpty() && oven.hasFuel() && !oven.isLit())
        {
            if (!level.isClientSide)
            {
                ItemStack taken = oven.takeFuel();
                if (!taken.isEmpty() && !player.addItem(taken))
                {
                    popResource(level, pos.above(), taken);
                }
                level.playSound(null, pos, SoundEvents.BUNDLE_REMOVE_ONE, SoundSource.BLOCKS, 0.7f, 1.0f);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        return InteractionResult.PASS;
    }

    private static boolean isFlintAndStone(Player player, ItemStack main)
    {
        return main.is(Items.FLINT) && player.getOffhandItem().is(ModItems.SMALL_STONE.get());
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
        int count = Long.bitCount(cellsFor(state.getValue(FACING)));
        drops.add(new ItemStack(ModItems.SMALL_STONE.get(), count));
        BlockEntity be = builder.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        if (be instanceof PrimalOvenBlockEntity oven)
        {
            ItemStack fuel = oven.createFuelDrop();
            if (!fuel.isEmpty())
            {
                drops.add(fuel);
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
