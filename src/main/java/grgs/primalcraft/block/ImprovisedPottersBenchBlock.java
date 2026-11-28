package grgs.primalcraft.block;

import grgs.primalcraft.block.entity.ImprovisedPottersBenchBlockEntity;
import grgs.primalcraft.item.ModItems;
import grgs.primalcraft.util.ToolTiers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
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
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Built from a Stone Pile when the Improvised Potter's Bench pebble pattern is completed.
 * Pedestal base + stem + full top slab for clay work.
 */
public class ImprovisedPottersBenchBlock extends HorizontalDirectionalBlock implements EntityBlock
{
    private static final Map<Direction, VoxelShape> SHAPES = new EnumMap<>(Direction.class);

    static
    {
        for (Direction facing : Direction.Plane.HORIZONTAL)
        {
            SHAPES.put(facing, shapeFromMask(StoneStationGrid.pottersBenchMask(facing)));
        }
    }

    public ImprovisedPottersBenchBlock()
    {
        super(BlockBehaviour.Properties.of()
                .mapColor(MapColor.STONE)
                .strength(0.6f)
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
        return StoneStationGrid.pottersBenchMask(facing);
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
        return new ImprovisedPottersBenchBlockEntity(pos, state);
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
        return drops;
    }

    @Override
    public void onRemove(BlockState state, net.minecraft.world.level.Level level, BlockPos pos,
                         BlockState newState, boolean isMoving)
    {
        if (!state.is(newState.getBlock()))
        {
            super.onRemove(state, level, pos, newState, isMoving);
        }
    }
}
