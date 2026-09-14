package grgs.primalcraft.block;

import grgs.primalcraft.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * Ground stick with horizontal facing. Outline matches the Blockbench model.
 */
public class StickBlock extends HorizontalDirectionalBlock
{
    private static final VoxelShape SHAPE_NORTH = makeNorthShape();
    private static final VoxelShape SHAPE_EAST = rotateYClockwise(SHAPE_NORTH, 1);
    private static final VoxelShape SHAPE_SOUTH = rotateYClockwise(SHAPE_NORTH, 2);
    private static final VoxelShape SHAPE_WEST = rotateYClockwise(SHAPE_NORTH, 3);

    public StickBlock()
    {
        super(BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD)
                .strength(0.1f)
                .sound(SoundType.WOOD)
                .noOcclusion()
                .noCollission()
                .instabreak());
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    /**
     * Exact voxel outline matching the baked block model (rotation pre-applied).
     */
    private static VoxelShape makeNorthShape()
    {
        VoxelShape shape = Shapes.empty();
        shape = join(shape, Block.box(13.375D, 0.0D, 3.0D, 15.0D, 0.125D, 3.125D));
        shape = join(shape, Block.box(6.75D, 0.25D, 5.75D, 9.5D, 0.375D, 5.875D));
        shape = join(shape, Block.box(10.75D, 0.0D, 4.0D, 11.0D, 0.125D, 4.125D));
        shape = join(shape, Block.box(11.25D, 0.0D, 4.0D, 13.5D, 0.125D, 4.125D));
        shape = join(shape, Block.box(13.625D, 0.0D, 4.0D, 14.0D, 0.125D, 4.125D));
        shape = join(shape, Block.box(11.375D, 0.25D, 3.75D, 11.75D, 0.375D, 3.875D));
        shape = join(shape, Block.box(12.0D, 0.25D, 3.75D, 14.125D, 0.375D, 3.875D));
        shape = join(shape, Block.box(14.375D, 0.25D, 3.75D, 14.625D, 0.375D, 3.875D));
        shape = join(shape, Block.box(10.125D, 0.25D, 4.25D, 10.375D, 0.375D, 4.375D));
        shape = join(shape, Block.box(10.625D, 0.25D, 4.25D, 12.875D, 0.375D, 4.375D));
        shape = join(shape, Block.box(13.0D, 0.25D, 4.25D, 13.375D, 0.375D, 4.375D));
        shape = join(shape, Block.box(6.75D, 0.0D, 5.75D, 9.5D, 0.125D, 5.875D));
        shape = join(shape, Block.box(10.125D, 0.375D, 4.25D, 10.375D, 0.5D, 4.375D));
        shape = join(shape, Block.box(10.625D, 0.375D, 4.25D, 12.875D, 0.5D, 4.375D));
        shape = join(shape, Block.box(13.0D, 0.375D, 4.25D, 13.375D, 0.5D, 4.375D));
        shape = join(shape, Block.box(6.75D, 0.0D, 5.875D, 8.875D, 0.125D, 6.0D));
        shape = join(shape, Block.box(9.0D, 0.0D, 5.875D, 9.5D, 0.125D, 6.0D));
        shape = join(shape, Block.box(13.375D, 0.375D, 3.0D, 15.0D, 0.5D, 3.125D));
        shape = join(shape, Block.box(8.875D, 0.125D, 4.75D, 9.0D, 0.25D, 4.875D));
        shape = join(shape, Block.box(9.375D, 0.125D, 4.75D, 12.125D, 0.25D, 4.875D));
        shape = join(shape, Block.box(9.375D, 0.125D, 4.625D, 12.125D, 0.25D, 4.75D));
        shape = join(shape, Block.box(12.5D, 0.125D, 4.625D, 12.625D, 0.25D, 4.75D));
        shape = join(shape, Block.box(7.375D, 0.125D, 5.5D, 10.125D, 0.25D, 5.625D));
        shape = join(shape, Block.box(7.5D, 0.25D, 5.375D, 7.875D, 0.375D, 5.5D));
        shape = join(shape, Block.box(8.0D, 0.25D, 5.375D, 10.25D, 0.375D, 5.5D));
        shape = join(shape, Block.box(10.5D, 0.25D, 5.375D, 10.75D, 0.375D, 5.5D));
        shape = join(shape, Block.box(6.625D, 0.375D, 6.25D, 8.25D, 0.5D, 6.375D));
        shape = join(shape, Block.box(8.625D, 0.375D, 6.25D, 8.75D, 0.5D, 6.375D));
        shape = join(shape, Block.box(8.125D, 0.375D, 5.0D, 8.25D, 0.5D, 5.125D));
        shape = join(shape, Block.box(8.75D, 0.375D, 5.0D, 11.375D, 0.5D, 5.125D));
        shape = join(shape, Block.box(6.75D, 0.375D, 5.75D, 9.5D, 0.5D, 5.875D));
        shape = join(shape, Block.box(10.125D, 0.125D, 4.25D, 10.375D, 0.25D, 4.375D));
        shape = join(shape, Block.box(10.625D, 0.125D, 4.25D, 12.875D, 0.25D, 4.375D));
        shape = join(shape, Block.box(13.0D, 0.125D, 4.25D, 13.375D, 0.25D, 4.375D));
        shape = join(shape, Block.box(8.125D, 0.125D, 5.0D, 8.25D, 0.25D, 5.125D));
        shape = join(shape, Block.box(8.75D, 0.125D, 5.0D, 11.375D, 0.25D, 5.125D));
        shape = join(shape, Block.box(12.75D, 0.25D, 3.125D, 12.875D, 0.375D, 3.25D));
        shape = join(shape, Block.box(13.25D, 0.25D, 3.125D, 14.875D, 0.375D, 3.25D));
        shape = join(shape, Block.box(8.75D, 0.0D, 4.875D, 9.25D, 0.125D, 5.0D));
        shape = join(shape, Block.box(9.375D, 0.0D, 4.875D, 11.5D, 0.125D, 5.0D));
        shape = join(shape, Block.box(11.875D, 0.0D, 4.875D, 12.0D, 0.125D, 5.0D));
        shape = join(shape, Block.box(10.75D, 0.375D, 4.0D, 11.0D, 0.5D, 4.125D));
        shape = join(shape, Block.box(11.25D, 0.375D, 4.0D, 13.5D, 0.5D, 4.125D));
        shape = join(shape, Block.box(13.625D, 0.375D, 4.0D, 14.0D, 0.5D, 4.125D));
        shape = join(shape, Block.box(12.0D, 0.125D, 3.625D, 14.75D, 0.25D, 3.75D));
        shape = join(shape, Block.box(12.0D, 0.25D, 3.5D, 12.5D, 0.375D, 3.625D));
        shape = join(shape, Block.box(12.625D, 0.25D, 3.5D, 14.75D, 0.375D, 3.625D));
        shape = join(shape, Block.box(8.125D, 0.0D, 5.25D, 10.75D, 0.125D, 5.375D));
        shape = join(shape, Block.box(10.125D, 0.25D, 4.375D, 12.75D, 0.375D, 4.5D));
        shape = join(shape, Block.box(13.25D, 0.25D, 4.375D, 13.375D, 0.375D, 4.5D));
        shape = join(shape, Block.box(6.75D, 0.0D, 6.0D, 8.875D, 0.125D, 6.125D));
        shape = join(shape, Block.box(8.125D, 0.375D, 5.125D, 8.5D, 0.5D, 5.25D));
        shape = join(shape, Block.box(8.625D, 0.375D, 5.125D, 10.875D, 0.5D, 5.25D));
        shape = join(shape, Block.box(11.125D, 0.375D, 5.125D, 11.375D, 0.5D, 5.25D));
        shape = join(shape, Block.box(12.625D, 0.125D, 3.375D, 14.75D, 0.25D, 3.5D));
        shape = join(shape, Block.box(10.75D, 0.125D, 4.125D, 13.375D, 0.25D, 4.25D));
        shape = join(shape, Block.box(7.375D, 0.25D, 5.5D, 10.125D, 0.375D, 5.625D));
        shape = join(shape, Block.box(12.0D, 0.375D, 3.625D, 14.75D, 0.5D, 3.75D));
        shape = join(shape, Block.box(7.5D, 0.125D, 5.375D, 7.875D, 0.25D, 5.5D));
        shape = join(shape, Block.box(8.0D, 0.125D, 5.375D, 10.25D, 0.25D, 5.5D));
        shape = join(shape, Block.box(10.5D, 0.125D, 5.375D, 10.75D, 0.25D, 5.5D));
        shape = join(shape, Block.box(13.375D, 0.125D, 2.875D, 13.5D, 0.25D, 3.0D));
        shape = join(shape, Block.box(13.875D, 0.125D, 2.875D, 14.875D, 0.25D, 3.0D));
        shape = join(shape, Block.box(6.5D, 0.125D, 6.375D, 8.125D, 0.25D, 6.5D));
        shape = join(shape, Block.box(11.375D, 0.125D, 3.75D, 11.75D, 0.25D, 3.875D));
        shape = join(shape, Block.box(12.0D, 0.125D, 3.75D, 14.125D, 0.25D, 3.875D));
        shape = join(shape, Block.box(14.375D, 0.125D, 3.75D, 14.625D, 0.25D, 3.875D));
        shape = join(shape, Block.box(10.75D, 0.0D, 4.125D, 13.375D, 0.125D, 4.25D));
        shape = join(shape, Block.box(8.75D, 0.125D, 4.875D, 9.25D, 0.25D, 5.0D));
        shape = join(shape, Block.box(9.375D, 0.125D, 4.875D, 11.5D, 0.25D, 5.0D));
        shape = join(shape, Block.box(11.875D, 0.125D, 4.875D, 12.0D, 0.25D, 5.0D));
        shape = join(shape, Block.box(12.0D, 0.25D, 3.625D, 14.75D, 0.375D, 3.75D));
        shape = join(shape, Block.box(9.375D, 0.25D, 4.625D, 12.125D, 0.375D, 4.75D));
        shape = join(shape, Block.box(12.5D, 0.25D, 4.625D, 12.625D, 0.375D, 4.75D));
        shape = join(shape, Block.box(6.625D, 0.0D, 6.125D, 8.25D, 0.125D, 6.25D));
        shape = join(shape, Block.box(8.375D, 0.0D, 6.125D, 8.75D, 0.125D, 6.25D));
        shape = join(shape, Block.box(8.125D, 0.375D, 5.25D, 10.75D, 0.5D, 5.375D));
        shape = join(shape, Block.box(9.375D, 0.0D, 4.625D, 12.125D, 0.125D, 4.75D));
        shape = join(shape, Block.box(12.5D, 0.0D, 4.625D, 12.625D, 0.125D, 4.75D));
        shape = join(shape, Block.box(11.375D, 0.375D, 3.75D, 11.75D, 0.5D, 3.875D));
        shape = join(shape, Block.box(12.0D, 0.375D, 3.75D, 14.125D, 0.5D, 3.875D));
        shape = join(shape, Block.box(14.375D, 0.375D, 3.75D, 14.625D, 0.5D, 3.875D));
        shape = join(shape, Block.box(6.625D, 0.125D, 6.25D, 8.25D, 0.25D, 6.375D));
        shape = join(shape, Block.box(8.625D, 0.125D, 6.25D, 8.75D, 0.25D, 6.375D));
        shape = join(shape, Block.box(6.625D, 0.375D, 6.125D, 8.25D, 0.5D, 6.25D));
        shape = join(shape, Block.box(8.375D, 0.375D, 6.125D, 8.75D, 0.5D, 6.25D));
        shape = join(shape, Block.box(13.375D, 0.125D, 3.0D, 15.0D, 0.25D, 3.125D));
        shape = join(shape, Block.box(6.75D, 0.375D, 5.875D, 8.875D, 0.5D, 6.0D));
        shape = join(shape, Block.box(9.0D, 0.375D, 5.875D, 9.5D, 0.5D, 6.0D));
        shape = join(shape, Block.box(12.0D, 0.0D, 3.625D, 14.75D, 0.125D, 3.75D));
        shape = join(shape, Block.box(8.875D, 0.0D, 4.75D, 9.0D, 0.125D, 4.875D));
        shape = join(shape, Block.box(9.375D, 0.0D, 4.75D, 12.125D, 0.125D, 4.875D));
        shape = join(shape, Block.box(6.875D, 0.0D, 5.625D, 7.125D, 0.125D, 5.75D));
        shape = join(shape, Block.box(7.375D, 0.0D, 5.625D, 9.5D, 0.125D, 5.75D));
        shape = join(shape, Block.box(9.75D, 0.0D, 5.625D, 10.125D, 0.125D, 5.75D));
        shape = join(shape, Block.box(12.0D, 0.125D, 3.5D, 12.5D, 0.25D, 3.625D));
        shape = join(shape, Block.box(12.625D, 0.125D, 3.5D, 14.75D, 0.25D, 3.625D));
        shape = join(shape, Block.box(8.125D, 0.25D, 5.125D, 8.5D, 0.375D, 5.25D));
        shape = join(shape, Block.box(8.625D, 0.25D, 5.125D, 10.875D, 0.375D, 5.25D));
        shape = join(shape, Block.box(11.125D, 0.25D, 5.125D, 11.375D, 0.375D, 5.25D));
        shape = join(shape, Block.box(11.375D, 0.0D, 3.75D, 11.75D, 0.125D, 3.875D));
        shape = join(shape, Block.box(12.0D, 0.0D, 3.75D, 14.125D, 0.125D, 3.875D));
        shape = join(shape, Block.box(14.375D, 0.0D, 3.75D, 14.625D, 0.125D, 3.875D));
        shape = join(shape, Block.box(10.125D, 0.375D, 4.375D, 12.75D, 0.5D, 4.5D));
        shape = join(shape, Block.box(13.25D, 0.375D, 4.375D, 13.375D, 0.5D, 4.5D));
        shape = join(shape, Block.box(12.625D, 0.25D, 3.375D, 14.75D, 0.375D, 3.5D));
        shape = join(shape, Block.box(10.75D, 0.25D, 4.125D, 13.375D, 0.375D, 4.25D));
        shape = join(shape, Block.box(9.5D, 0.25D, 4.5D, 9.625D, 0.375D, 4.625D));
        shape = join(shape, Block.box(10.0D, 0.25D, 4.5D, 12.125D, 0.375D, 4.625D));
        shape = join(shape, Block.box(12.25D, 0.25D, 4.5D, 12.75D, 0.375D, 4.625D));
        shape = join(shape, Block.box(8.125D, 0.25D, 5.25D, 10.75D, 0.375D, 5.375D));
        shape = join(shape, Block.box(6.625D, 0.25D, 6.125D, 8.25D, 0.375D, 6.25D));
        shape = join(shape, Block.box(8.375D, 0.25D, 6.125D, 8.75D, 0.375D, 6.25D));
        shape = join(shape, Block.box(8.75D, 0.375D, 4.875D, 9.25D, 0.5D, 5.0D));
        shape = join(shape, Block.box(9.375D, 0.375D, 4.875D, 11.5D, 0.5D, 5.0D));
        shape = join(shape, Block.box(11.875D, 0.375D, 4.875D, 12.0D, 0.5D, 5.0D));
        shape = join(shape, Block.box(6.625D, 0.25D, 6.5D, 7.625D, 0.375D, 6.625D));
        shape = join(shape, Block.box(8.0D, 0.25D, 6.5D, 8.125D, 0.375D, 6.625D));
        shape = join(shape, Block.box(9.375D, 0.375D, 4.625D, 12.125D, 0.5D, 4.75D));
        shape = join(shape, Block.box(12.5D, 0.375D, 4.625D, 12.625D, 0.5D, 4.75D));
        shape = join(shape, Block.box(6.75D, 0.375D, 6.0D, 8.875D, 0.5D, 6.125D));
        shape = join(shape, Block.box(6.875D, 0.375D, 6.625D, 7.5D, 0.5D, 6.75D));
        shape = join(shape, Block.box(12.75D, 0.25D, 3.25D, 13.125D, 0.375D, 3.375D));
        shape = join(shape, Block.box(13.25D, 0.25D, 3.25D, 14.875D, 0.375D, 3.375D));
        shape = join(shape, Block.box(8.125D, 0.0D, 5.125D, 8.5D, 0.125D, 5.25D));
        shape = join(shape, Block.box(8.625D, 0.0D, 5.125D, 10.875D, 0.125D, 5.25D));
        shape = join(shape, Block.box(11.125D, 0.0D, 5.125D, 11.375D, 0.125D, 5.25D));
        shape = join(shape, Block.box(11.375D, 0.0D, 3.875D, 14.125D, 0.125D, 4.0D));
        shape = join(shape, Block.box(10.75D, 0.375D, 4.125D, 13.375D, 0.5D, 4.25D));
        shape = join(shape, Block.box(10.75D, 0.125D, 4.0D, 11.0D, 0.25D, 4.125D));
        shape = join(shape, Block.box(11.25D, 0.125D, 4.0D, 13.5D, 0.25D, 4.125D));
        shape = join(shape, Block.box(13.625D, 0.125D, 4.0D, 14.0D, 0.25D, 4.125D));
        shape = join(shape, Block.box(8.875D, 0.375D, 4.75D, 9.0D, 0.5D, 4.875D));
        shape = join(shape, Block.box(9.375D, 0.375D, 4.75D, 12.125D, 0.5D, 4.875D));
        shape = join(shape, Block.box(10.125D, 0.125D, 4.375D, 12.75D, 0.25D, 4.5D));
        shape = join(shape, Block.box(13.25D, 0.125D, 4.375D, 13.375D, 0.25D, 4.5D));
        shape = join(shape, Block.box(8.125D, 0.125D, 5.125D, 8.5D, 0.25D, 5.25D));
        shape = join(shape, Block.box(8.625D, 0.125D, 5.125D, 10.875D, 0.25D, 5.25D));
        shape = join(shape, Block.box(11.125D, 0.125D, 5.125D, 11.375D, 0.25D, 5.25D));
        shape = join(shape, Block.box(9.5D, 0.0D, 4.5D, 9.625D, 0.125D, 4.625D));
        shape = join(shape, Block.box(10.0D, 0.0D, 4.5D, 12.125D, 0.125D, 4.625D));
        shape = join(shape, Block.box(12.25D, 0.0D, 4.5D, 12.75D, 0.125D, 4.625D));
        shape = join(shape, Block.box(9.5D, 0.125D, 4.5D, 9.625D, 0.25D, 4.625D));
        shape = join(shape, Block.box(10.0D, 0.125D, 4.5D, 12.125D, 0.25D, 4.625D));
        shape = join(shape, Block.box(12.25D, 0.125D, 4.5D, 12.75D, 0.25D, 4.625D));
        shape = join(shape, Block.box(10.75D, 0.25D, 4.0D, 11.0D, 0.375D, 4.125D));
        shape = join(shape, Block.box(11.25D, 0.25D, 4.0D, 13.5D, 0.375D, 4.125D));
        shape = join(shape, Block.box(13.625D, 0.25D, 4.0D, 14.0D, 0.375D, 4.125D));
        shape = join(shape, Block.box(6.625D, 0.125D, 6.5D, 7.625D, 0.25D, 6.625D));
        shape = join(shape, Block.box(8.0D, 0.125D, 6.5D, 8.125D, 0.25D, 6.625D));
        shape = join(shape, Block.box(6.875D, 0.375D, 5.625D, 7.125D, 0.5D, 5.75D));
        shape = join(shape, Block.box(7.375D, 0.375D, 5.625D, 9.5D, 0.5D, 5.75D));
        shape = join(shape, Block.box(9.75D, 0.375D, 5.625D, 10.125D, 0.5D, 5.75D));
        shape = join(shape, Block.box(12.75D, 0.375D, 3.125D, 12.875D, 0.5D, 3.25D));
        shape = join(shape, Block.box(13.25D, 0.375D, 3.125D, 14.875D, 0.5D, 3.25D));
        shape = join(shape, Block.box(6.75D, 0.125D, 6.0D, 8.875D, 0.25D, 6.125D));
        shape = join(shape, Block.box(11.375D, 0.125D, 3.875D, 14.125D, 0.25D, 4.0D));
        shape = join(shape, Block.box(6.5D, 0.25D, 6.375D, 8.125D, 0.375D, 6.5D));
        shape = join(shape, Block.box(8.125D, 0.125D, 5.25D, 10.75D, 0.25D, 5.375D));
        shape = join(shape, Block.box(6.625D, 0.125D, 6.125D, 8.25D, 0.25D, 6.25D));
        shape = join(shape, Block.box(8.375D, 0.125D, 6.125D, 8.75D, 0.25D, 6.25D));
        shape = join(shape, Block.box(7.375D, 0.375D, 5.5D, 10.125D, 0.5D, 5.625D));
        shape = join(shape, Block.box(12.625D, 0.0D, 3.375D, 14.75D, 0.125D, 3.5D));
        shape = join(shape, Block.box(7.375D, 0.0D, 5.5D, 10.125D, 0.125D, 5.625D));
        shape = join(shape, Block.box(12.625D, 0.375D, 3.375D, 14.75D, 0.5D, 3.5D));
        shape = join(shape, Block.box(9.5D, 0.375D, 4.5D, 9.625D, 0.5D, 4.625D));
        shape = join(shape, Block.box(10.0D, 0.375D, 4.5D, 12.125D, 0.5D, 4.625D));
        shape = join(shape, Block.box(12.25D, 0.375D, 4.5D, 12.75D, 0.5D, 4.625D));
        shape = join(shape, Block.box(14.0D, 0.0D, 2.75D, 14.625D, 0.125D, 2.875D));
        shape = join(shape, Block.box(6.75D, 0.125D, 5.75D, 9.5D, 0.25D, 5.875D));
        shape = join(shape, Block.box(11.375D, 0.25D, 3.875D, 14.125D, 0.375D, 4.0D));
        shape = join(shape, Block.box(11.375D, 0.375D, 3.875D, 14.125D, 0.5D, 4.0D));
        shape = join(shape, Block.box(8.125D, 0.25D, 5.0D, 8.25D, 0.375D, 5.125D));
        shape = join(shape, Block.box(8.75D, 0.25D, 5.0D, 11.375D, 0.375D, 5.125D));
        shape = join(shape, Block.box(7.5D, 0.0D, 5.375D, 7.875D, 0.125D, 5.5D));
        shape = join(shape, Block.box(8.0D, 0.0D, 5.375D, 10.25D, 0.125D, 5.5D));
        shape = join(shape, Block.box(10.5D, 0.0D, 5.375D, 10.75D, 0.125D, 5.5D));
        shape = join(shape, Block.box(6.75D, 0.25D, 5.875D, 8.875D, 0.375D, 6.0D));
        shape = join(shape, Block.box(9.0D, 0.25D, 5.875D, 9.5D, 0.375D, 6.0D));
        shape = join(shape, Block.box(12.75D, 0.375D, 3.25D, 13.125D, 0.5D, 3.375D));
        shape = join(shape, Block.box(13.25D, 0.375D, 3.25D, 14.875D, 0.5D, 3.375D));
        shape = join(shape, Block.box(7.5D, 0.375D, 5.375D, 7.875D, 0.5D, 5.5D));
        shape = join(shape, Block.box(8.0D, 0.375D, 5.375D, 10.25D, 0.5D, 5.5D));
        shape = join(shape, Block.box(10.5D, 0.375D, 5.375D, 10.75D, 0.5D, 5.5D));
        shape = join(shape, Block.box(12.0D, 0.0D, 3.5D, 12.5D, 0.125D, 3.625D));
        shape = join(shape, Block.box(12.625D, 0.0D, 3.5D, 14.75D, 0.125D, 3.625D));
        shape = join(shape, Block.box(10.125D, 0.0D, 4.375D, 12.75D, 0.125D, 4.5D));
        shape = join(shape, Block.box(13.25D, 0.0D, 4.375D, 13.375D, 0.125D, 4.5D));
        shape = join(shape, Block.box(6.5D, 0.0D, 6.375D, 8.125D, 0.125D, 6.5D));
        shape = join(shape, Block.box(8.75D, 0.25D, 4.875D, 9.25D, 0.375D, 5.0D));
        shape = join(shape, Block.box(9.375D, 0.25D, 4.875D, 11.5D, 0.375D, 5.0D));
        shape = join(shape, Block.box(11.875D, 0.25D, 4.875D, 12.0D, 0.375D, 5.0D));
        shape = join(shape, Block.box(14.0D, 0.375D, 2.75D, 14.625D, 0.5D, 2.875D));
        shape = join(shape, Block.box(6.75D, 0.25D, 6.0D, 8.875D, 0.375D, 6.125D));
        shape = join(shape, Block.box(12.75D, 0.0D, 3.125D, 12.875D, 0.125D, 3.25D));
        shape = join(shape, Block.box(13.25D, 0.0D, 3.125D, 14.875D, 0.125D, 3.25D));
        shape = join(shape, Block.box(6.75D, 0.125D, 5.875D, 8.875D, 0.25D, 6.0D));
        shape = join(shape, Block.box(9.0D, 0.125D, 5.875D, 9.5D, 0.25D, 6.0D));
        shape = join(shape, Block.box(13.375D, 0.25D, 3.0D, 15.0D, 0.375D, 3.125D));
        shape = join(shape, Block.box(12.75D, 0.0D, 3.25D, 13.125D, 0.125D, 3.375D));
        shape = join(shape, Block.box(13.25D, 0.0D, 3.25D, 14.875D, 0.125D, 3.375D));
        shape = join(shape, Block.box(8.875D, 0.25D, 4.75D, 9.0D, 0.375D, 4.875D));
        shape = join(shape, Block.box(9.375D, 0.25D, 4.75D, 12.125D, 0.375D, 4.875D));
        shape = join(shape, Block.box(12.0D, 0.375D, 3.5D, 12.5D, 0.5D, 3.625D));
        shape = join(shape, Block.box(12.625D, 0.375D, 3.5D, 14.75D, 0.5D, 3.625D));
        shape = join(shape, Block.box(14.0D, 0.125D, 2.75D, 14.625D, 0.25D, 2.875D));
        shape = join(shape, Block.box(13.375D, 0.25D, 2.875D, 13.5D, 0.375D, 3.0D));
        shape = join(shape, Block.box(13.875D, 0.25D, 2.875D, 14.875D, 0.375D, 3.0D));
        shape = join(shape, Block.box(6.5D, 0.375D, 6.375D, 8.125D, 0.5D, 6.5D));
        shape = join(shape, Block.box(10.125D, 0.0D, 4.25D, 10.375D, 0.125D, 4.375D));
        shape = join(shape, Block.box(10.625D, 0.0D, 4.25D, 12.875D, 0.125D, 4.375D));
        shape = join(shape, Block.box(13.0D, 0.0D, 4.25D, 13.375D, 0.125D, 4.375D));
        shape = join(shape, Block.box(6.875D, 0.125D, 5.625D, 7.125D, 0.25D, 5.75D));
        shape = join(shape, Block.box(7.375D, 0.125D, 5.625D, 9.5D, 0.25D, 5.75D));
        shape = join(shape, Block.box(9.75D, 0.125D, 5.625D, 10.125D, 0.25D, 5.75D));
        shape = join(shape, Block.box(6.875D, 0.25D, 5.625D, 7.125D, 0.375D, 5.75D));
        shape = join(shape, Block.box(7.375D, 0.25D, 5.625D, 9.5D, 0.375D, 5.75D));
        shape = join(shape, Block.box(9.75D, 0.25D, 5.625D, 10.125D, 0.375D, 5.75D));
        shape = join(shape, Block.box(6.625D, 0.375D, 6.5D, 7.625D, 0.5D, 6.625D));
        shape = join(shape, Block.box(8.0D, 0.375D, 6.5D, 8.125D, 0.5D, 6.625D));
        shape = join(shape, Block.box(6.625D, 0.0D, 6.25D, 8.25D, 0.125D, 6.375D));
        shape = join(shape, Block.box(8.625D, 0.0D, 6.25D, 8.75D, 0.125D, 6.375D));
        shape = join(shape, Block.box(12.75D, 0.125D, 3.125D, 12.875D, 0.25D, 3.25D));
        shape = join(shape, Block.box(13.25D, 0.125D, 3.125D, 14.875D, 0.25D, 3.25D));
        shape = join(shape, Block.box(14.0D, 0.25D, 2.625D, 14.25D, 0.375D, 2.75D));
        shape = join(shape, Block.box(12.75D, 0.125D, 3.25D, 13.125D, 0.25D, 3.375D));
        shape = join(shape, Block.box(13.25D, 0.125D, 3.25D, 14.875D, 0.25D, 3.375D));
        shape = join(shape, Block.box(14.0D, 0.25D, 2.75D, 14.625D, 0.375D, 2.875D));
        shape = join(shape, Block.box(8.125D, 0.0D, 5.0D, 8.25D, 0.125D, 5.125D));
        shape = join(shape, Block.box(8.75D, 0.0D, 5.0D, 11.375D, 0.125D, 5.125D));
        shape = join(shape, Block.box(13.375D, 0.375D, 2.875D, 13.5D, 0.5D, 3.0D));
        shape = join(shape, Block.box(13.875D, 0.375D, 2.875D, 14.875D, 0.5D, 3.0D));
        shape = join(shape, Block.box(7.25D, 0.25D, 6.75D, 7.5D, 0.375D, 6.875D));
        shape = join(shape, Block.box(13.375D, 0.0D, 2.875D, 13.5D, 0.125D, 3.0D));
        shape = join(shape, Block.box(13.875D, 0.0D, 2.875D, 14.875D, 0.125D, 3.0D));
        shape = join(shape, Block.box(6.875D, 0.25D, 6.625D, 7.5D, 0.375D, 6.75D));
        shape = join(shape, Block.box(14.0D, 0.0D, 2.625D, 14.25D, 0.125D, 2.75D));
        shape = join(shape, Block.box(6.625D, 0.25D, 6.25D, 8.25D, 0.375D, 6.375D));
        shape = join(shape, Block.box(8.625D, 0.25D, 6.25D, 8.75D, 0.375D, 6.375D));
        shape = join(shape, Block.box(6.875D, 0.0D, 6.625D, 7.5D, 0.125D, 6.75D));
        shape = join(shape, Block.box(14.0D, 0.375D, 2.625D, 14.25D, 0.5D, 2.75D));
        shape = join(shape, Block.box(7.25D, 0.375D, 6.75D, 7.5D, 0.5D, 6.875D));
        shape = join(shape, Block.box(6.625D, 0.0D, 6.5D, 7.625D, 0.125D, 6.625D));
        shape = join(shape, Block.box(8.0D, 0.0D, 6.5D, 8.125D, 0.125D, 6.625D));
        shape = join(shape, Block.box(14.0D, 0.125D, 2.625D, 14.25D, 0.25D, 2.75D));
        shape = join(shape, Block.box(6.875D, 0.125D, 6.625D, 7.5D, 0.25D, 6.75D));
        shape = join(shape, Block.box(7.25D, 0.0D, 6.75D, 7.5D, 0.125D, 6.875D));
        shape = join(shape, Block.box(7.25D, 0.125D, 6.75D, 7.5D, 0.25D, 6.875D));
        return shape.optimize();
    }

    private static VoxelShape join(VoxelShape a, VoxelShape b)
    {
        return Shapes.joinUnoptimized(a, b, BooleanOp.OR);
    }

    private static VoxelShape rotateYClockwise(VoxelShape shape, int times)
    {
        VoxelShape result = shape;
        for (int i = 0; i < times; i++)
        {
            VoxelShape[] buffer = {Shapes.empty()};
            result.forAllBoxes((minX, minY, minZ, maxX, maxY, maxZ) ->
                    buffer[0] = join(buffer[0],
                            Shapes.box(minZ, minY, 1.0D - maxX, maxZ, maxY, 1.0D - minX)));
            result = buffer[0];
        }
        return result.optimize();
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
        return switch (state.getValue(FACING))
        {
            case SOUTH -> SHAPE_SOUTH;
            case WEST -> SHAPE_WEST;
            case EAST -> SHAPE_EAST;
            default -> SHAPE_NORTH;
        };
    }

    @Override
    public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state)
    {
        return new ItemStack(Items.STICK);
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

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit)
    {
        if (hand != InteractionHand.MAIN_HAND)
        {
            return InteractionResult.PASS;
        }
        ItemStack held = player.getItemInHand(hand);
        if (!held.is(ModItems.SMALL_STONE.get()))
        {
            return InteractionResult.PASS;
        }

        if (!level.isClientSide)
        {
            level.removeBlock(pos, false);
            ItemEntity drop = new ItemEntity(level,
                    pos.getX() + 0.5D, pos.getY() + 0.1D, pos.getZ() + 0.5D,
                    new ItemStack(ModItems.SMALL_STICK.get()));
            drop.setDefaultPickUpDelay();
            level.addFreshEntity(drop);
            level.playSound(null, pos, SoundEvents.STONE_HIT, SoundSource.BLOCKS, 0.8f, 1.1f);
        }

        player.swing(hand, true);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
