package grgs.primalcraft.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

/**
 * Small ground decoration block (tiny stone / tiny stick piles).
 */
public class GroundItemBlock extends Block
{
    private final VoxelShape shape;
    @Nullable
    private final Supplier<ItemStack> cloneItem;

    public GroundItemBlock(VoxelShape shape, MapColor color, SoundType sound, float strength)
    {
        this(shape, color, sound, strength, null);
    }

    public GroundItemBlock(VoxelShape shape, MapColor color, SoundType sound, float strength,
                           @Nullable Supplier<ItemStack> cloneItem)
    {
        super(BlockBehaviour.Properties.of()
                .mapColor(color)
                .strength(strength)
                .sound(sound)
                .noOcclusion()
                .noCollission()
                .instabreak());
        this.shape = shape;
        this.cloneItem = cloneItem;
    }

    public static GroundItemBlock tinyStick()
    {
        // Matches models/block/tiny_stick.json (1×3.5×1 centered post)
        return new GroundItemBlock(Block.box(7.5D, 0.0D, 7.5D, 8.5D, 3.5D, 8.5D),
                MapColor.WOOD, SoundType.WOOD, 0.1f);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context)
    {
        return this.shape;
    }

    @Override
    public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state)
    {
        if (cloneItem != null)
        {
            return cloneItem.get();
        }
        return super.getCloneItemStack(level, pos, state);
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos)
    {
        BlockPos below = pos.below();
        return Block.isFaceFull(level.getBlockState(below).getCollisionShape(level, below), Direction.UP);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                  LevelAccessor level, BlockPos pos, BlockPos neighborPos)
    {
        return !state.canSurvive(level, pos) ? Blocks.AIR.defaultBlockState()
                : super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }
}
