package grgs.primalcraft.block;

import grgs.primalcraft.block.entity.FlintShardBlockEntity;
import grgs.primalcraft.item.ModItems;
import grgs.primalcraft.knapping.KnappingPatterns;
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
 * Flat ground knapping slab built from a 16x16 pixel grid (1/16 tall).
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

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context)
    {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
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
        // BER draws cubes from NBT so knapping updates the visual.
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
        if (hand != InteractionHand.MAIN_HAND)
        {
            return InteractionResult.PASS;
        }
        // Right hand = Tiny Stick, left hand = Tiny Stone
        if (!player.getMainHandItem().is(ModItems.TINY_STICK.get())
                || !player.getOffhandItem().is(ModItems.TINY_STONE.get()))
        {
            return InteractionResult.PASS;
        }
        if (!(level.getBlockEntity(pos) instanceof FlintShardBlockEntity shard))
        {
            return InteractionResult.PASS;
        }

        int[] pixel = hitToPixel(state.getValue(FACING), hit.getLocation(), pos, shard);
        if (pixel == null)
        {
            return InteractionResult.PASS;
        }

        int px = pixel[0];
        int py = pixel[1];
        if (!shard.hasPixel(px, py))
        {
            return InteractionResult.PASS;
        }

        if (!level.isClientSide && shard.fracturePixel(px, py))
        {
            level.playSound(null, pos, SoundEvents.STONE_HIT, SoundSource.BLOCKS, 0.7f, 1.25f);
            KnappingPatterns.match(shard.getPixels()).ifPresent(result ->
            {
                level.removeBlock(pos, false);
                popResource(level, pos, result);
                level.playSound(null, pos, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 0.9f, 1.0f);
            });
        }

        player.swing(hand, true);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Nullable
    public static int[] hitToPixel(Direction facing, Vec3 location, BlockPos pos)
    {
        return hitToPixel(facing, location, pos, null);
    }

    /**
     * Maps a hit to a grid cell using the same transform as rendering.
     */
    @Nullable
    public static int[] hitToPixel(Direction facing, Vec3 location, BlockPos pos,
                                   @Nullable FlintShardBlockEntity shard)
    {
        double lx = location.x - pos.getX();
        double lz = location.z - pos.getZ();
        lx = Mth.clamp(lx, 0.0D, 0.9999D);
        lz = Mth.clamp(lz, 0.0D, 0.9999D);

        // Inverse of {@link #localCellToWorld}.
        double localX;
        double localZ;
        switch (facing)
        {
            case SOUTH ->
            {
                localX = 1.0D - lx;
                localZ = 1.0D - lz;
            }
            case WEST ->
            {
                localX = 1.0D - lz;
                localZ = lx;
            }
            case EAST ->
            {
                localX = lz;
                localZ = 1.0D - lx;
            }
            default ->
            { // NORTH
                localX = lx;
                localZ = lz;
            }
        }

        int px = Mth.clamp((int) (localX * PixelGrid.SIZE), 0, PixelGrid.SIZE - 1);
        int py = Mth.clamp((int) (localZ * PixelGrid.SIZE), 0, PixelGrid.SIZE - 1);

        if (shard == null || shard.hasPixel(px, py))
        {
            return new int[]{px, py};
        }

        // Snap to nearest solid neighbour in local cell space.
        int bestX = -1;
        int bestY = -1;
        double bestDist = Double.MAX_VALUE;
        for (int dy = -1; dy <= 1; dy++)
        {
            for (int dx = -1; dx <= 1; dx++)
            {
                int nx = px + dx;
                int ny = py + dy;
                if (!shard.hasPixel(nx, ny))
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

    /**
     * Local cell (col,row) → world AABB in 0-1 block space. Shared by BER + outline.
     * Returns float[]{x0,x1,z0,z1}.
     */
    public static float[] localCellToWorld(Direction facing, int col, int row)
    {
        float lx0 = col / 16.0f;
        float lx1 = (col + 1) / 16.0f;
        float lz0 = row / 16.0f;
        float lz1 = (row + 1) / 16.0f;
        return switch (facing)
        {
            case SOUTH -> new float[]{1.0f - lx1, 1.0f - lx0, 1.0f - lz1, 1.0f - lz0};
            case WEST -> new float[]{lz0, lz1, 1.0f - lx1, 1.0f - lx0};
            case EAST -> new float[]{1.0f - lz1, 1.0f - lz0, lx0, lx1};
            default -> new float[]{lx0, lx1, lz0, lz1}; // NORTH
        };
    }

    /** Single 1/16 cube in world space for the given facing (matches BER). */
    public static VoxelShape singlePixelShape(int px, int py, Direction facing)
    {
        float[] w = localCellToWorld(facing, px, py);
        return Shapes.box(w[0], 0.0D, w[2], w[1], 1.0D / 16.0D, w[3]);
    }

    @Override
    public void playerDestroy(Level level, Player player, BlockPos pos, BlockState state,
                              @Nullable BlockEntity blockEntity, ItemStack tool)
    {
        // Breaking with hand/pickaxe destroys the entire shard (all pixels).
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

    /** Builds outline/collision from solid pixels using the same transform as the BER. */
    public static VoxelShape shapeFromPixels(PixelGrid pixels, Direction facing)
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
                shape = Shapes.joinUnoptimized(shape, singlePixelShape(x, y, facing), BooleanOp.OR);
            }
        }
        return shape.optimize();
    }

    public static VoxelShape shapeFromPixels(PixelGrid pixels)
    {
        return shapeFromPixels(pixels, Direction.NORTH);
    }

    public static VoxelShape rotateShapeY(VoxelShape shape, Direction facing)
    {
        int times = switch (facing)
        {
            case EAST -> 1;
            case SOUTH -> 2;
            case WEST -> 3;
            default -> 0;
        };
        VoxelShape result = shape;
        for (int i = 0; i < times; i++)
        {
            VoxelShape[] buffer = {Shapes.empty()};
            result.forAllBoxes((minX, minY, minZ, maxX, maxY, maxZ) ->
                    buffer[0] = Shapes.joinUnoptimized(buffer[0],
                            Shapes.box(minZ, minY, 1.0D - maxX, maxZ, maxY, 1.0D - minX),
                            BooleanOp.OR));
            result = buffer[0];
        }
        return result.optimize();
    }
}
