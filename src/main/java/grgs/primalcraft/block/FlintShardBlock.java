package grgs.primalcraft.block;

import grgs.primalcraft.block.entity.FlintShardBlockEntity;
import grgs.primalcraft.item.ModItems;
import grgs.primalcraft.knapping.PixelGrid;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.List;

/**
 * Legacy knapping block registration (item places onto {@link ImprovisedWorkStationBlock} instead).
 * Keeps pixel math / shape helpers shared with IWS knapping.
 */
public class FlintShardBlock extends HorizontalDirectionalBlock implements EntityBlock
{
    private static final VoxelShape FALLBACK_SHAPE = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 1.0D, 16.0D);

    public FlintShardBlock()
    {
        super(BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_GRAY)
                .strength(0.3f)
                .sound(SoundType.STONE)
                .noOcclusion()
                .noCollission()
                .instabreak());
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        builder.add(FACING);
    }

    /** Never place as a free-standing block — use {@link grgs.primalcraft.item.FlintShardItem} on an IWS. */
    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos)
    {
        return false;
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context)
    {
        return null;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context)
    {
        if (level.getBlockEntity(pos) instanceof FlintShardBlockEntity shard)
        {
            return shard.getOutlineShape(state.getValue(FACING));
        }
        return FALLBACK_SHAPE;
    }

    @Override
    public RenderShape getRenderShape(BlockState state)
    {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state)
    {
        return new FlintShardBlockEntity(pos, state);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack)
    {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level.getBlockEntity(pos) instanceof FlintShardBlockEntity shard)
        {
            CompoundTag tag = BlockItem.getBlockEntityData(stack);
            if (tag != null && tag.contains(PixelGrid.TAG_PIXELS))
            {
                shard.loadFromItem(tag);
            }
            else
            {
                shard.resetToDefaultPixels();
            }
        }
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit)
    {
        return InteractionResult.PASS;
    }

    @Nullable
    public static int[] hitToPixel(Direction facing, Vec3 location, BlockPos pos)
    {
        return hitToPixel(facing, location, pos, (x, y) -> true);
    }

    /**
     * Maps a hit to a grid cell. {@code hasPixel} snaps to a neighbour when the exact cell is empty.
     */
    @Nullable
    public static int[] hitToPixel(Direction facing, Vec3 location, BlockPos pos,
                                   java.util.function.BiPredicate<Integer, Integer> hasPixel)
    {
        double lx = location.x - pos.getX();
        double lz = location.z - pos.getZ();
        lx = Mth.clamp(lx, 0.0D, 0.9999D);
        lz = Mth.clamp(lz, 0.0D, 0.9999D);

        double localX;
        double localZ;
        switch (facing)
        {
            case SOUTH ->
            {
                localX = 1.0D - lx;
                localZ = lz;
            }
            case WEST ->
            {
                localX = 1.0D - lz;
                localZ = 1.0D - lx;
            }
            case EAST ->
            {
                localX = lz;
                localZ = lx;
            }
            default ->
            {
                localX = lx;
                localZ = 1.0D - lz;
            }
        }

        int px = Mth.clamp((int) (localX * PixelGrid.SIZE), 0, PixelGrid.SIZE - 1);
        int py = Mth.clamp((int) (localZ * PixelGrid.SIZE), 0, PixelGrid.SIZE - 1);

        if (hasPixel.test(px, py))
        {
            return new int[]{px, py};
        }

        int bestX = -1;
        int bestY = -1;
        double bestDist = Double.MAX_VALUE;
        for (int dy = -1; dy <= 1; dy++)
        {
            for (int dx = -1; dx <= 1; dx++)
            {
                int nx = px + dx;
                int ny = py + dy;
                if (!hasPixel.test(nx, ny))
                {
                    continue;
                }
                double cx = (nx + 0.5D) / PixelGrid.SIZE;
                double cy = (ny + 0.5D) / PixelGrid.SIZE;
                double dist = (cx - localX) * (cx - localX) + (cy - localZ) * (cy - localZ);
                if (dist < bestDist)
                {
                    bestDist = dist;
                    bestX = nx;
                    bestY = ny;
                }
            }
        }
        return bestX >= 0 ? new int[]{bestX, bestY} : null;
    }

    @Nullable
    public static int[] hitToPixel(Direction facing, Vec3 location, BlockPos pos,
                                   FlintShardBlockEntity shard)
    {
        return hitToPixel(facing, location, pos, shard::hasPixel);
    }

    public static float[] localCellToWorld(Direction facing, int col, int row)
    {
        float mx0 = col / 16.0f;
        float mx1 = (col + 1) / 16.0f;
        float mz0 = (PixelGrid.SIZE - 1 - row) / 16.0f;
        float mz1 = (PixelGrid.SIZE - row) / 16.0f;
        return switch (facing)
        {
            case SOUTH -> new float[]{1.0f - mx1, 1.0f - mx0, 1.0f - mz1, 1.0f - mz0};
            case WEST -> new float[]{mz0, mz1, 1.0f - mx1, 1.0f - mx0};
            case EAST -> new float[]{1.0f - mz1, 1.0f - mz0, mx0, mx1};
            default -> new float[]{mx0, mx1, mz0, mz1};
        };
    }

    public static VoxelShape singlePixelShape(int px, int py, Direction facing)
    {
        return singlePixelShape(px, py, facing, 0.0D);
    }

    /** Pixel cube with bottom at {@code yOffset} (block-local). */
    public static VoxelShape singlePixelShape(int px, int py, Direction facing, double yOffset)
    {
        float[] w = localCellToWorld(facing, px, py);
        return Shapes.box(w[0], yOffset, w[2], w[1], yOffset + 1.0D / 16.0D, w[3]);
    }

    @Override
    public void playerDestroy(Level level, Player player, BlockPos pos, BlockState state,
                              @Nullable BlockEntity blockEntity, ItemStack tool)
    {
        if (!level.isClientSide && blockEntity instanceof FlintShardBlockEntity shard)
        {
            ItemStack drop = shard.resolveDrop();
            if (!drop.isEmpty())
            {
                popResource(level, pos, drop);
            }
        }
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder)
    {
        return Collections.emptyList();
    }

    @Override
    public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state)
    {
        ItemStack stack = new ItemStack(this);
        if (level.getBlockEntity(pos) instanceof FlintShardBlockEntity shard)
        {
            shard.saveToItem(stack);
        }
        return stack;
    }

    public static VoxelShape shapeFromPixels(PixelGrid pixels, Direction facing)
    {
        return shapeFromPixels(pixels, facing, 0.0D);
    }

    public static VoxelShape shapeFromPixels(PixelGrid pixels, Direction facing, double yOffset)
    {
        VoxelShape shape = Shapes.empty();
        for (int y = 0; y < PixelGrid.SIZE; y++)
        {
            for (int x = 0; x < PixelGrid.SIZE; x++)
            {
                if (!pixels.get(x, y))
                {
                    continue;
                }
                shape = Shapes.joinUnoptimized(shape, singlePixelShape(x, y, facing, yOffset), BooleanOp.OR);
            }
        }
        return shape.optimize();
    }

    public static VoxelShape shapeFromPixels(PixelGrid pixels)
    {
        return shapeFromPixels(pixels, Direction.NORTH);
    }
}
