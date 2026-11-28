package grgs.primalcraft.block;

import grgs.primalcraft.item.ModItems;
import grgs.primalcraft.util.ToolTiers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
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
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.List;

/**
 * Ground tiny stone with horizontal facing. Outline matches the rotated Blockbench model.
 */
public class SmallStoneBlock extends HorizontalDirectionalBlock
{
    private static final VoxelShape SHAPE_NORTH = makeNorthShape();
    private static final VoxelShape SHAPE_EAST = rotateYClockwise(SHAPE_NORTH, 1);
    private static final VoxelShape SHAPE_SOUTH = rotateYClockwise(SHAPE_NORTH, 2);
    private static final VoxelShape SHAPE_WEST = rotateYClockwise(SHAPE_NORTH, 3);

    public SmallStoneBlock()
    {
        super(BlockBehaviour.Properties.of()
                .mapColor(MapColor.STONE)
                .strength(0.3f)
                .sound(SoundType.STONE)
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
        shape = join(shape, Block.box(8.25D, 0.0D, 10.875D, 14.125D, 0.125D, 11.0D));
        shape = join(shape, Block.box(8.125D, 0.0D, 10.75D, 14.125D, 0.125D, 10.875D));
        shape = join(shape, Block.box(8.375D, 0.375D, 9.875D, 14.125D, 0.5D, 10.0D));
        shape = join(shape, Block.box(10.75D, 0.125D, 13.125D, 11.5D, 0.25D, 13.25D));
        shape = join(shape, Block.box(9.25D, 0.75D, 10.625D, 13.0D, 0.875D, 10.75D));
        shape = join(shape, Block.box(8.0D, 0.125D, 10.375D, 14.0D, 0.25D, 10.5D));
        shape = join(shape, Block.box(8.375D, 0.375D, 11.125D, 13.75D, 0.5D, 11.25D));
        shape = join(shape, Block.box(9.0D, 0.625D, 10.25D, 13.125D, 0.75D, 10.375D));
        shape = join(shape, Block.box(9.375D, 0.5D, 11.125D, 13.25D, 0.625D, 11.25D));
        shape = join(shape, Block.box(9.375D, 0.5D, 11.0D, 13.125D, 0.625D, 11.125D));
        shape = join(shape, Block.box(9.0D, 0.875D, 10.125D, 13.375D, 1.0D, 10.25D));
        shape = join(shape, Block.box(8.5D, 0.125D, 11.625D, 13.75D, 0.25D, 11.75D));
        shape = join(shape, Block.box(8.125D, 0.375D, 10.625D, 14.125D, 0.5D, 10.75D));
        shape = join(shape, Block.box(8.25D, 0.125D, 10.125D, 13.875D, 0.25D, 10.25D));
        shape = join(shape, Block.box(8.25D, 0.0D, 9.75D, 14.25D, 0.125D, 9.875D));
        shape = join(shape, Block.box(8.625D, 0.375D, 8.875D, 13.875D, 0.5D, 9.0D));
        shape = join(shape, Block.box(8.75D, 0.125D, 12.0D, 9.0D, 0.25D, 12.125D));
        shape = join(shape, Block.box(9.25D, 0.125D, 12.0D, 13.5D, 0.25D, 12.125D));
        shape = join(shape, Block.box(8.25D, 0.0D, 11.0D, 14.0D, 0.125D, 11.125D));
        shape = join(shape, Block.box(8.375D, 0.375D, 10.0D, 13.875D, 0.5D, 10.125D));
        shape = join(shape, Block.box(8.25D, 0.375D, 10.125D, 13.875D, 0.5D, 10.25D));
        shape = join(shape, Block.box(9.25D, 0.75D, 10.75D, 13.0D, 0.875D, 10.875D));
        shape = join(shape, Block.box(8.125D, 0.25D, 10.5D, 14.0D, 0.375D, 10.625D));
        shape = join(shape, Block.box(9.5D, 0.5D, 9.625D, 13.125D, 0.625D, 9.75D));
        shape = join(shape, Block.box(9.75D, 0.75D, 9.5D, 13.125D, 0.875D, 9.625D));
        shape = join(shape, Block.box(10.125D, 0.125D, 8.25D, 13.625D, 0.25D, 8.375D));
        shape = join(shape, Block.box(8.5D, 0.0D, 9.5D, 14.125D, 0.125D, 9.625D));
        shape = join(shape, Block.box(8.5D, 0.125D, 9.5D, 14.125D, 0.25D, 9.625D));
        shape = join(shape, Block.box(9.5D, 0.375D, 8.5D, 13.75D, 0.5D, 8.625D));
        shape = join(shape, Block.box(8.125D, 0.375D, 10.5D, 14.0D, 0.5D, 10.625D));
        shape = join(shape, Block.box(9.0D, 0.5D, 10.125D, 13.375D, 0.625D, 10.25D));
        shape = join(shape, Block.box(9.75D, 0.5D, 12.0D, 10.25D, 0.625D, 12.125D));
        shape = join(shape, Block.box(10.375D, 0.5D, 12.0D, 11.5D, 0.625D, 12.125D));
        shape = join(shape, Block.box(8.625D, 0.25D, 9.375D, 14.125D, 0.375D, 9.5D));
        shape = join(shape, Block.box(9.5D, 0.0D, 12.625D, 12.625D, 0.125D, 12.75D));
        shape = join(shape, Block.box(9.5D, 0.125D, 12.625D, 12.625D, 0.25D, 12.75D));
        shape = join(shape, Block.box(8.5D, 0.375D, 11.625D, 13.75D, 0.5D, 11.75D));
        shape = join(shape, Block.box(8.625D, 0.375D, 11.75D, 13.5D, 0.5D, 11.875D));
        shape = join(shape, Block.box(9.5D, 0.25D, 12.5D, 13.0D, 0.375D, 12.625D));
        shape = join(shape, Block.box(8.125D, 0.25D, 10.625D, 14.125D, 0.375D, 10.75D));
        shape = join(shape, Block.box(8.625D, 0.0D, 8.875D, 13.875D, 0.125D, 9.0D));
        shape = join(shape, Block.box(11.0D, 0.375D, 7.875D, 12.875D, 0.5D, 8.0D));
        shape = join(shape, Block.box(9.625D, 0.875D, 11.75D, 12.125D, 1.0D, 11.875D));
        shape = join(shape, Block.box(9.875D, 0.125D, 8.375D, 13.625D, 0.25D, 8.5D));
        shape = join(shape, Block.box(9.25D, 0.375D, 8.625D, 13.75D, 0.5D, 8.75D));
        shape = join(shape, Block.box(8.5D, 0.125D, 11.5D, 13.875D, 0.25D, 11.625D));
        shape = join(shape, Block.box(8.375D, 0.125D, 11.375D, 13.875D, 0.25D, 11.5D));
        shape = join(shape, Block.box(9.375D, 0.75D, 11.125D, 13.25D, 0.875D, 11.25D));
        shape = join(shape, Block.box(9.375D, 0.875D, 11.125D, 13.25D, 1.0D, 11.25D));
        shape = join(shape, Block.box(8.375D, 0.125D, 9.875D, 14.125D, 0.25D, 10.0D));
        shape = join(shape, Block.box(9.625D, 0.625D, 11.625D, 12.5D, 0.75D, 11.75D));
        shape = join(shape, Block.box(10.5D, 0.75D, 12.375D, 10.625D, 0.875D, 12.5D));
        shape = join(shape, Block.box(10.75D, 0.375D, 8.0D, 13.0D, 0.5D, 8.125D));
        shape = join(shape, Block.box(13.375D, 0.375D, 8.0D, 13.5D, 0.5D, 8.125D));
        shape = join(shape, Block.box(8.375D, 0.125D, 11.125D, 13.75D, 0.25D, 11.25D));
        shape = join(shape, Block.box(8.25D, 0.375D, 11.0D, 14.0D, 0.5D, 11.125D));
        shape = join(shape, Block.box(9.625D, 0.5D, 11.75D, 12.125D, 0.625D, 11.875D));
        shape = join(shape, Block.box(8.625D, 0.25D, 9.125D, 14.0D, 0.375D, 9.25D));
        shape = join(shape, Block.box(8.25D, 0.25D, 11.0D, 14.0D, 0.375D, 11.125D));
        shape = join(shape, Block.box(8.125D, 0.0D, 10.5D, 14.0D, 0.125D, 10.625D));
        shape = join(shape, Block.box(8.5D, 0.375D, 9.5D, 14.125D, 0.5D, 9.625D));
        shape = join(shape, Block.box(11.375D, 0.0D, 7.75D, 12.375D, 0.125D, 7.875D));
        shape = join(shape, Block.box(12.625D, 0.0D, 7.75D, 12.875D, 0.125D, 7.875D));
        shape = join(shape, Block.box(8.375D, 0.125D, 10.0D, 13.875D, 0.25D, 10.125D));
        shape = join(shape, Block.box(9.5D, 0.125D, 8.5D, 13.75D, 0.25D, 8.625D));
        shape = join(shape, Block.box(9.5D, 0.875D, 9.625D, 13.125D, 1.0D, 9.75D));
        shape = join(shape, Block.box(8.5D, 0.0D, 9.0D, 14.0D, 0.125D, 9.125D));
        shape = join(shape, Block.box(10.75D, 0.25D, 8.0D, 13.0D, 0.375D, 8.125D));
        shape = join(shape, Block.box(13.375D, 0.25D, 8.0D, 13.5D, 0.375D, 8.125D));
        shape = join(shape, Block.box(9.25D, 0.875D, 10.875D, 13.125D, 1.0D, 11.0D));
        shape = join(shape, Block.box(8.25D, 0.375D, 9.625D, 14.25D, 0.5D, 9.75D));
        shape = join(shape, Block.box(11.875D, 0.75D, 8.625D, 12.125D, 0.875D, 8.75D));
        shape = join(shape, Block.box(8.0D, 0.25D, 10.375D, 14.0D, 0.375D, 10.5D));
        shape = join(shape, Block.box(9.0D, 0.75D, 10.25D, 13.125D, 0.875D, 10.375D));
        shape = join(shape, Block.box(8.125D, 0.375D, 10.75D, 14.125D, 0.5D, 10.875D));
        shape = join(shape, Block.box(9.125D, 0.875D, 9.75D, 13.125D, 1.0D, 9.875D));
        shape = join(shape, Block.box(8.625D, 0.0D, 9.375D, 14.125D, 0.125D, 9.5D));
        shape = join(shape, Block.box(8.625D, 0.125D, 9.375D, 14.125D, 0.25D, 9.5D));
        shape = join(shape, Block.box(9.0D, 0.5D, 10.0D, 13.25D, 0.625D, 10.125D));
        shape = join(shape, Block.box(8.125D, 0.0D, 10.625D, 14.125D, 0.125D, 10.75D));
        shape = join(shape, Block.box(9.5D, 0.0D, 12.5D, 13.0D, 0.125D, 12.625D));
        shape = join(shape, Block.box(8.375D, 0.0D, 9.875D, 14.125D, 0.125D, 10.0D));
        shape = join(shape, Block.box(8.625D, 0.25D, 8.875D, 13.875D, 0.375D, 9.0D));
        shape = join(shape, Block.box(8.5D, 0.25D, 9.0D, 14.0D, 0.375D, 9.125D));
        shape = join(shape, Block.box(8.75D, 0.25D, 12.0D, 9.0D, 0.375D, 12.125D));
        shape = join(shape, Block.box(9.25D, 0.25D, 12.0D, 13.5D, 0.375D, 12.125D));
        shape = join(shape, Block.box(8.25D, 0.25D, 10.125D, 13.875D, 0.375D, 10.25D));
        shape = join(shape, Block.box(10.625D, 0.75D, 9.125D, 12.875D, 0.875D, 9.25D));
        shape = join(shape, Block.box(10.375D, 0.625D, 12.25D, 11.0D, 0.75D, 12.375D));
        shape = join(shape, Block.box(8.25D, 0.375D, 9.75D, 14.25D, 0.5D, 9.875D));
        shape = join(shape, Block.box(9.125D, 0.75D, 10.375D, 12.875D, 0.875D, 10.5D));
        shape = join(shape, Block.box(8.375D, 0.25D, 11.375D, 13.875D, 0.375D, 11.5D));
        shape = join(shape, Block.box(9.0D, 0.0D, 8.75D, 13.875D, 0.125D, 8.875D));
        shape = join(shape, Block.box(8.25D, 0.125D, 11.0D, 14.0D, 0.25D, 11.125D));
        shape = join(shape, Block.box(9.625D, 0.5D, 11.625D, 12.5D, 0.625D, 11.75D));
        shape = join(shape, Block.box(9.25D, 0.875D, 10.625D, 13.0D, 1.0D, 10.75D));
        shape = join(shape, Block.box(9.75D, 0.875D, 11.875D, 11.875D, 1.0D, 12.0D));
        shape = join(shape, Block.box(8.5D, 0.0D, 11.5D, 13.875D, 0.125D, 11.625D));
        shape = join(shape, Block.box(11.0D, 0.25D, 7.875D, 12.875D, 0.375D, 8.0D));
        shape = join(shape, Block.box(9.5D, 0.75D, 11.25D, 13.25D, 0.875D, 11.375D));
        shape = join(shape, Block.box(9.25D, 0.625D, 10.875D, 13.125D, 0.75D, 11.0D));
        shape = join(shape, Block.box(9.25D, 0.875D, 10.75D, 13.0D, 1.0D, 10.875D));
        shape = join(shape, Block.box(8.375D, 0.375D, 11.375D, 13.875D, 0.5D, 11.5D));
        shape = join(shape, Block.box(9.75D, 0.75D, 12.0D, 10.25D, 0.875D, 12.125D));
        shape = join(shape, Block.box(10.375D, 0.75D, 12.0D, 11.5D, 0.875D, 12.125D));
        shape = join(shape, Block.box(9.5D, 0.0D, 8.5D, 13.75D, 0.125D, 8.625D));
        shape = join(shape, Block.box(8.0D, 0.0D, 10.375D, 14.0D, 0.125D, 10.5D));
        shape = join(shape, Block.box(9.0D, 0.75D, 10.125D, 13.375D, 0.875D, 10.25D));
        shape = join(shape, Block.box(8.5D, 0.0D, 11.625D, 13.75D, 0.125D, 11.75D));
        shape = join(shape, Block.box(9.5D, 0.75D, 11.375D, 13.0D, 0.875D, 11.5D));
        shape = join(shape, Block.box(8.25D, 0.125D, 9.625D, 14.25D, 0.25D, 9.75D));
        shape = join(shape, Block.box(10.125D, 0.25D, 13.0D, 10.5D, 0.375D, 13.125D));
        shape = join(shape, Block.box(10.75D, 0.25D, 13.0D, 11.75D, 0.375D, 13.125D));
        shape = join(shape, Block.box(9.5D, 0.125D, 12.75D, 9.75D, 0.25D, 12.875D));
        shape = join(shape, Block.box(10.125D, 0.125D, 12.75D, 12.375D, 0.25D, 12.875D));
        shape = join(shape, Block.box(8.625D, 0.375D, 9.25D, 14.0D, 0.5D, 9.375D));
        shape = join(shape, Block.box(8.375D, 0.25D, 10.0D, 13.875D, 0.375D, 10.125D));
        shape = join(shape, Block.box(11.375D, 0.375D, 7.75D, 12.375D, 0.5D, 7.875D));
        shape = join(shape, Block.box(12.625D, 0.375D, 7.75D, 12.875D, 0.5D, 7.875D));
        shape = join(shape, Block.box(10.75D, 0.25D, 13.125D, 11.5D, 0.375D, 13.25D));
        shape = join(shape, Block.box(8.125D, 0.25D, 10.75D, 14.125D, 0.375D, 10.875D));
        shape = join(shape, Block.box(8.5D, 0.125D, 9.0D, 14.0D, 0.25D, 9.125D));
        shape = join(shape, Block.box(8.375D, 0.375D, 11.25D, 13.75D, 0.5D, 11.375D));
        shape = join(shape, Block.box(9.375D, 0.375D, 12.375D, 13.25D, 0.5D, 12.5D));
        shape = join(shape, Block.box(10.375D, 0.75D, 9.25D, 13.0D, 0.875D, 9.375D));
        shape = join(shape, Block.box(8.625D, 0.125D, 9.125D, 14.0D, 0.25D, 9.25D));
        shape = join(shape, Block.box(10.5D, 0.375D, 8.125D, 13.0D, 0.5D, 8.25D));
        shape = join(shape, Block.box(13.125D, 0.375D, 8.125D, 13.625D, 0.5D, 8.25D));
        shape = join(shape, Block.box(8.25D, 0.25D, 9.75D, 14.25D, 0.375D, 9.875D));
        shape = join(shape, Block.box(9.125D, 0.5D, 9.75D, 13.125D, 0.625D, 9.875D));
        shape = join(shape, Block.box(11.5D, 0.875D, 8.75D, 12.25D, 1.0D, 8.875D));
        shape = join(shape, Block.box(8.0D, 0.125D, 10.25D, 13.875D, 0.25D, 10.375D));
        shape = join(shape, Block.box(8.625D, 0.375D, 9.375D, 14.125D, 0.5D, 9.5D));
        shape = join(shape, Block.box(9.75D, 0.75D, 11.875D, 11.875D, 0.875D, 12.0D));
        shape = join(shape, Block.box(9.875D, 0.0D, 8.375D, 13.625D, 0.125D, 8.5D));
        shape = join(shape, Block.box(8.125D, 0.125D, 10.625D, 14.125D, 0.25D, 10.75D));
        shape = join(shape, Block.box(9.5D, 0.5D, 11.25D, 13.25D, 0.625D, 11.375D));
        shape = join(shape, Block.box(8.625D, 0.25D, 11.75D, 13.5D, 0.375D, 11.875D));
        shape = join(shape, Block.box(8.0D, 0.375D, 10.25D, 13.875D, 0.5D, 10.375D));
        shape = join(shape, Block.box(9.0D, 0.625D, 10.125D, 13.375D, 0.75D, 10.25D));
        shape = join(shape, Block.box(9.25D, 0.75D, 10.875D, 13.125D, 0.875D, 11.0D));
        shape = join(shape, Block.box(8.125D, 0.125D, 10.75D, 14.125D, 0.25D, 10.875D));
        shape = join(shape, Block.box(9.5D, 0.5D, 11.375D, 13.0D, 0.625D, 11.5D));
        shape = join(shape, Block.box(9.125D, 0.875D, 10.375D, 12.875D, 1.0D, 10.5D));
        shape = join(shape, Block.box(8.25D, 0.0D, 9.625D, 14.25D, 0.125D, 9.75D));
        shape = join(shape, Block.box(9.0D, 0.25D, 8.75D, 13.875D, 0.375D, 8.875D));
        shape = join(shape, Block.box(8.625D, 0.125D, 11.875D, 13.5D, 0.25D, 12.0D));
        shape = join(shape, Block.box(8.625D, 0.375D, 9.125D, 14.0D, 0.5D, 9.25D));
        shape = join(shape, Block.box(10.5D, 0.125D, 8.125D, 13.0D, 0.25D, 8.25D));
        shape = join(shape, Block.box(13.125D, 0.125D, 8.125D, 13.625D, 0.25D, 8.25D));
        shape = join(shape, Block.box(10.5D, 0.25D, 8.125D, 13.0D, 0.375D, 8.25D));
        shape = join(shape, Block.box(13.125D, 0.25D, 8.125D, 13.625D, 0.375D, 8.25D));
        shape = join(shape, Block.box(8.375D, 0.25D, 11.125D, 13.75D, 0.375D, 11.25D));
        shape = join(shape, Block.box(9.25D, 0.0D, 8.625D, 13.75D, 0.125D, 8.75D));
        shape = join(shape, Block.box(11.625D, 0.375D, 7.625D, 12.25D, 0.5D, 7.75D));
        shape = join(shape, Block.box(9.125D, 0.875D, 10.5D, 13.0D, 1.0D, 10.625D));
        shape = join(shape, Block.box(8.625D, 0.125D, 8.875D, 13.875D, 0.25D, 9.0D));
        shape = join(shape, Block.box(8.25D, 0.25D, 9.625D, 14.25D, 0.375D, 9.75D));
        shape = join(shape, Block.box(9.75D, 0.5D, 9.5D, 13.125D, 0.625D, 9.625D));
        shape = join(shape, Block.box(8.25D, 0.0D, 10.125D, 13.875D, 0.125D, 10.25D));
        shape = join(shape, Block.box(8.75D, 0.0D, 12.0D, 9.0D, 0.125D, 12.125D));
        shape = join(shape, Block.box(9.25D, 0.0D, 12.0D, 13.5D, 0.125D, 12.125D));
        shape = join(shape, Block.box(8.375D, 0.0D, 11.25D, 13.75D, 0.125D, 11.375D));
        shape = join(shape, Block.box(8.0D, 0.375D, 10.375D, 14.0D, 0.5D, 10.5D));
        shape = join(shape, Block.box(9.375D, 0.75D, 11.0D, 13.125D, 0.875D, 11.125D));
        shape = join(shape, Block.box(9.5D, 0.25D, 8.5D, 13.75D, 0.375D, 8.625D));
        shape = join(shape, Block.box(9.5D, 0.875D, 11.375D, 13.0D, 1.0D, 11.5D));
        shape = join(shape, Block.box(9.5D, 0.25D, 12.75D, 9.75D, 0.375D, 12.875D));
        shape = join(shape, Block.box(10.125D, 0.25D, 12.75D, 12.375D, 0.375D, 12.875D));
        shape = join(shape, Block.box(9.625D, 0.625D, 11.75D, 12.125D, 0.75D, 11.875D));
        shape = join(shape, Block.box(8.0D, 0.0D, 10.25D, 13.875D, 0.125D, 10.375D));
        shape = join(shape, Block.box(8.875D, 0.75D, 9.875D, 13.25D, 0.875D, 10.0D));
        shape = join(shape, Block.box(8.125D, 0.125D, 10.5D, 14.0D, 0.25D, 10.625D));
        shape = join(shape, Block.box(9.25D, 0.25D, 12.125D, 13.625D, 0.375D, 12.25D));
        shape = join(shape, Block.box(9.25D, 0.25D, 8.625D, 13.75D, 0.375D, 8.75D));
        shape = join(shape, Block.box(8.625D, 0.125D, 11.75D, 13.5D, 0.25D, 11.875D));
        shape = join(shape, Block.box(9.75D, 0.625D, 11.875D, 11.875D, 0.75D, 12.0D));
        shape = join(shape, Block.box(9.0D, 0.125D, 8.75D, 13.875D, 0.25D, 8.875D));
        shape = join(shape, Block.box(9.375D, 0.0D, 12.25D, 13.625D, 0.125D, 12.375D));
        shape = join(shape, Block.box(9.625D, 0.875D, 11.5D, 12.75D, 1.0D, 11.625D));
        shape = join(shape, Block.box(10.75D, 0.0D, 8.0D, 13.0D, 0.125D, 8.125D));
        shape = join(shape, Block.box(13.375D, 0.0D, 8.0D, 13.5D, 0.125D, 8.125D));
        shape = join(shape, Block.box(8.375D, 0.0D, 11.125D, 13.75D, 0.125D, 11.25D));
        shape = join(shape, Block.box(9.125D, 0.625D, 10.5D, 13.0D, 0.75D, 10.625D));
        shape = join(shape, Block.box(11.625D, 0.25D, 7.625D, 12.25D, 0.375D, 7.75D));
        shape = join(shape, Block.box(9.625D, 0.875D, 11.625D, 12.5D, 1.0D, 11.75D));
        shape = join(shape, Block.box(10.5D, 0.0D, 8.125D, 13.0D, 0.125D, 8.25D));
        shape = join(shape, Block.box(13.125D, 0.0D, 8.125D, 13.625D, 0.125D, 8.25D));
        shape = join(shape, Block.box(8.375D, 0.0D, 10.0D, 13.875D, 0.125D, 10.125D));
        shape = join(shape, Block.box(9.125D, 0.75D, 9.75D, 13.125D, 0.875D, 9.875D));
        shape = join(shape, Block.box(8.25D, 0.125D, 9.75D, 14.25D, 0.25D, 9.875D));
        shape = join(shape, Block.box(9.125D, 0.5D, 10.375D, 12.875D, 0.625D, 10.5D));
        shape = join(shape, Block.box(10.125D, 0.0D, 12.875D, 12.0D, 0.125D, 13.0D));
        shape = join(shape, Block.box(10.125D, 0.125D, 12.875D, 12.0D, 0.25D, 13.0D));
        shape = join(shape, Block.box(8.625D, 0.375D, 11.875D, 13.5D, 0.5D, 12.0D));
        shape = join(shape, Block.box(8.75D, 0.375D, 12.0D, 9.0D, 0.5D, 12.125D));
        shape = join(shape, Block.box(9.25D, 0.375D, 12.0D, 13.5D, 0.5D, 12.125D));
        shape = join(shape, Block.box(8.25D, 0.25D, 10.875D, 14.125D, 0.375D, 11.0D));
        shape = join(shape, Block.box(8.625D, 0.0D, 9.125D, 14.0D, 0.125D, 9.25D));
        shape = join(shape, Block.box(9.75D, 0.875D, 12.0D, 10.25D, 1.0D, 12.125D));
        shape = join(shape, Block.box(10.375D, 0.875D, 12.0D, 11.5D, 1.0D, 12.125D));
        shape = join(shape, Block.box(9.25D, 0.125D, 8.625D, 13.75D, 0.25D, 8.75D));
        shape = join(shape, Block.box(9.75D, 0.875D, 9.5D, 13.125D, 1.0D, 9.625D));
        shape = join(shape, Block.box(11.0D, 0.0D, 7.875D, 12.875D, 0.125D, 8.0D));
        shape = join(shape, Block.box(10.125D, 0.375D, 8.25D, 13.625D, 0.5D, 8.375D));
        shape = join(shape, Block.box(8.875D, 0.875D, 9.875D, 13.25D, 1.0D, 10.0D));
        shape = join(shape, Block.box(8.625D, 0.0D, 9.25D, 14.0D, 0.125D, 9.375D));
        shape = join(shape, Block.box(11.25D, 0.75D, 8.875D, 12.25D, 0.875D, 9.0D));
        shape = join(shape, Block.box(12.625D, 0.75D, 8.875D, 12.75D, 0.875D, 9.0D));
        shape = join(shape, Block.box(9.125D, 0.75D, 10.5D, 13.0D, 0.875D, 10.625D));
        shape = join(shape, Block.box(9.0D, 0.875D, 10.0D, 13.25D, 1.0D, 10.125D));
        shape = join(shape, Block.box(9.875D, 0.375D, 8.375D, 13.625D, 0.5D, 8.5D));
        shape = join(shape, Block.box(9.0D, 0.5D, 10.25D, 13.125D, 0.625D, 10.375D));
        shape = join(shape, Block.box(10.375D, 0.875D, 9.25D, 13.0D, 1.0D, 9.375D));
        shape = join(shape, Block.box(11.375D, 0.25D, 7.75D, 12.375D, 0.375D, 7.875D));
        shape = join(shape, Block.box(12.625D, 0.25D, 7.75D, 12.875D, 0.375D, 7.875D));
        shape = join(shape, Block.box(9.5D, 0.0D, 12.75D, 9.75D, 0.125D, 12.875D));
        shape = join(shape, Block.box(10.125D, 0.0D, 12.75D, 12.375D, 0.125D, 12.875D));
        shape = join(shape, Block.box(8.625D, 0.25D, 9.25D, 14.0D, 0.375D, 9.375D));
        shape = join(shape, Block.box(9.375D, 0.25D, 12.25D, 13.625D, 0.375D, 12.375D));
        shape = join(shape, Block.box(9.0D, 0.375D, 8.75D, 13.875D, 0.5D, 8.875D));
        shape = join(shape, Block.box(9.75D, 0.625D, 9.5D, 13.125D, 0.75D, 9.625D));
        shape = join(shape, Block.box(10.0D, 0.75D, 9.375D, 13.0D, 0.875D, 9.5D));
        shape = join(shape, Block.box(10.0D, 0.875D, 9.375D, 13.0D, 1.0D, 9.5D));
        shape = join(shape, Block.box(8.5D, 0.25D, 11.625D, 13.75D, 0.375D, 11.75D));
        shape = join(shape, Block.box(8.375D, 0.125D, 11.25D, 13.75D, 0.25D, 11.375D));
        shape = join(shape, Block.box(9.875D, 0.875D, 12.125D, 10.0D, 1.0D, 12.25D));
        shape = join(shape, Block.box(10.375D, 0.875D, 12.125D, 11.25D, 1.0D, 12.25D));
        shape = join(shape, Block.box(8.625D, 0.0D, 11.75D, 13.5D, 0.125D, 11.875D));
        shape = join(shape, Block.box(9.25D, 0.625D, 10.75D, 13.0D, 0.75D, 10.875D));
        shape = join(shape, Block.box(9.625D, 0.75D, 11.5D, 12.75D, 0.875D, 11.625D));
        shape = join(shape, Block.box(9.75D, 0.5D, 11.875D, 11.875D, 0.625D, 12.0D));
        shape = join(shape, Block.box(9.375D, 0.875D, 11.0D, 13.125D, 1.0D, 11.125D));
        shape = join(shape, Block.box(8.625D, 0.0D, 11.875D, 13.5D, 0.125D, 12.0D));
        shape = join(shape, Block.box(8.25D, 0.375D, 10.875D, 14.125D, 0.5D, 11.0D));
        shape = join(shape, Block.box(9.625D, 0.75D, 11.625D, 12.5D, 0.875D, 11.75D));
        shape = join(shape, Block.box(10.875D, 0.25D, 13.25D, 11.125D, 0.375D, 13.375D));
        shape = join(shape, Block.box(8.0D, 0.25D, 10.25D, 13.875D, 0.375D, 10.375D));
        shape = join(shape, Block.box(8.625D, 0.125D, 9.25D, 14.0D, 0.25D, 9.375D));
        shape = join(shape, Block.box(8.875D, 0.5D, 9.875D, 13.25D, 0.625D, 10.0D));
        shape = join(shape, Block.box(9.5D, 0.375D, 12.625D, 12.625D, 0.5D, 12.75D));
        shape = join(shape, Block.box(11.0D, 0.875D, 9.0D, 12.875D, 1.0D, 9.125D));
        shape = join(shape, Block.box(8.5D, 0.375D, 11.5D, 13.875D, 0.5D, 11.625D));
        shape = join(shape, Block.box(9.875D, 0.75D, 12.125D, 10.0D, 0.875D, 12.25D));
        shape = join(shape, Block.box(10.375D, 0.75D, 12.125D, 11.25D, 0.875D, 12.25D));
        shape = join(shape, Block.box(10.625D, 0.875D, 9.125D, 12.875D, 1.0D, 9.25D));
        shape = join(shape, Block.box(10.125D, 0.25D, 8.25D, 13.625D, 0.375D, 8.375D));
        shape = join(shape, Block.box(8.5D, 0.375D, 9.0D, 14.0D, 0.5D, 9.125D));
        shape = join(shape, Block.box(9.25D, 0.125D, 12.125D, 13.625D, 0.25D, 12.25D));
        shape = join(shape, Block.box(9.5D, 0.75D, 9.625D, 13.125D, 0.875D, 9.75D));
        shape = join(shape, Block.box(9.875D, 0.25D, 8.375D, 13.625D, 0.375D, 8.5D));
        shape = join(shape, Block.box(9.125D, 0.625D, 10.375D, 12.875D, 0.75D, 10.5D));
        shape = join(shape, Block.box(8.25D, 0.125D, 10.875D, 14.125D, 0.25D, 11.0D));
        shape = join(shape, Block.box(9.75D, 0.625D, 12.0D, 10.25D, 0.75D, 12.125D));
        shape = join(shape, Block.box(10.375D, 0.625D, 12.0D, 11.5D, 0.75D, 12.125D));
        shape = join(shape, Block.box(9.375D, 0.25D, 12.375D, 13.25D, 0.375D, 12.5D));
        shape = join(shape, Block.box(10.625D, 0.625D, 9.125D, 12.875D, 0.75D, 9.25D));
        shape = join(shape, Block.box(10.125D, 0.0D, 8.25D, 13.625D, 0.125D, 8.375D));
        shape = join(shape, Block.box(8.375D, 0.0D, 11.375D, 13.875D, 0.125D, 11.5D));
        shape = join(shape, Block.box(9.625D, 0.5D, 11.5D, 12.75D, 0.625D, 11.625D));
        shape = join(shape, Block.box(9.25D, 0.5D, 10.875D, 13.125D, 0.625D, 11.0D));
        shape = join(shape, Block.box(9.0D, 0.75D, 10.0D, 13.25D, 0.875D, 10.125D));
        shape = join(shape, Block.box(9.25D, 0.5D, 10.625D, 13.0D, 0.625D, 10.75D));
        shape = join(shape, Block.box(8.375D, 0.25D, 9.875D, 14.125D, 0.375D, 10.0D));
        shape = join(shape, Block.box(9.375D, 0.375D, 12.25D, 13.625D, 0.5D, 12.375D));
        shape = join(shape, Block.box(11.5D, 0.625D, 8.75D, 12.25D, 0.75D, 8.875D));
        shape = join(shape, Block.box(9.375D, 0.625D, 11.125D, 13.25D, 0.75D, 11.25D));
        shape = join(shape, Block.box(9.5D, 0.625D, 11.25D, 13.25D, 0.75D, 11.375D));
        shape = join(shape, Block.box(9.0D, 0.875D, 10.25D, 13.125D, 1.0D, 10.375D));
        shape = join(shape, Block.box(9.125D, 0.5D, 10.5D, 13.0D, 0.625D, 10.625D));
        shape = join(shape, Block.box(9.125D, 0.625D, 9.75D, 13.125D, 0.75D, 9.875D));
        shape = join(shape, Block.box(8.625D, 0.25D, 11.875D, 13.5D, 0.375D, 12.0D));
        shape = join(shape, Block.box(11.0D, 0.75D, 9.0D, 12.875D, 0.875D, 9.125D));
        shape = join(shape, Block.box(9.375D, 0.625D, 11.0D, 13.125D, 0.75D, 11.125D));
        shape = join(shape, Block.box(9.625D, 0.75D, 11.75D, 12.125D, 0.875D, 11.875D));
        shape = join(shape, Block.box(9.5D, 0.875D, 11.25D, 13.25D, 1.0D, 11.375D));
        shape = join(shape, Block.box(9.25D, 0.0D, 12.125D, 13.625D, 0.125D, 12.25D));
        shape = join(shape, Block.box(11.0D, 0.125D, 7.875D, 12.875D, 0.25D, 8.0D));
        shape = join(shape, Block.box(12.0D, 0.375D, 7.5D, 12.25D, 0.5D, 7.625D));
        shape = join(shape, Block.box(9.375D, 0.125D, 12.375D, 13.25D, 0.25D, 12.5D));
        shape = join(shape, Block.box(9.25D, 0.625D, 10.625D, 13.0D, 0.75D, 10.75D));
        shape = join(shape, Block.box(11.5D, 0.75D, 8.75D, 12.25D, 0.875D, 8.875D));
        shape = join(shape, Block.box(10.75D, 0.125D, 8.0D, 13.0D, 0.25D, 8.125D));
        shape = join(shape, Block.box(13.375D, 0.125D, 8.0D, 13.5D, 0.25D, 8.125D));
        shape = join(shape, Block.box(9.5D, 0.25D, 12.625D, 12.625D, 0.375D, 12.75D));
        shape = join(shape, Block.box(9.375D, 0.125D, 12.25D, 13.625D, 0.25D, 12.375D));
        shape = join(shape, Block.box(10.125D, 0.0D, 13.0D, 10.5D, 0.125D, 13.125D));
        shape = join(shape, Block.box(10.75D, 0.0D, 13.0D, 11.75D, 0.125D, 13.125D));
        shape = join(shape, Block.box(9.25D, 0.375D, 12.125D, 13.625D, 0.5D, 12.25D));
        shape = join(shape, Block.box(10.0D, 0.625D, 9.375D, 13.0D, 0.75D, 9.5D));
        shape = join(shape, Block.box(10.375D, 0.5D, 9.25D, 13.0D, 0.625D, 9.375D));
        shape = join(shape, Block.box(10.75D, 0.375D, 13.125D, 11.5D, 0.5D, 13.25D));
        shape = join(shape, Block.box(11.625D, 0.125D, 7.625D, 12.25D, 0.25D, 7.75D));
        shape = join(shape, Block.box(8.5D, 0.25D, 9.5D, 14.125D, 0.375D, 9.625D));
        shape = join(shape, Block.box(10.625D, 0.5D, 9.125D, 12.875D, 0.625D, 9.25D));
        shape = join(shape, Block.box(9.5D, 0.625D, 11.375D, 13.0D, 0.75D, 11.5D));
        shape = join(shape, Block.box(9.25D, 0.5D, 10.75D, 13.0D, 0.625D, 10.875D));
        shape = join(shape, Block.box(9.0D, 0.625D, 10.0D, 13.25D, 0.75D, 10.125D));
        shape = join(shape, Block.box(11.625D, 0.0D, 7.625D, 12.25D, 0.125D, 7.75D));
        shape = join(shape, Block.box(10.125D, 0.375D, 12.875D, 12.0D, 0.5D, 13.0D));
        shape = join(shape, Block.box(9.375D, 0.0D, 12.375D, 13.25D, 0.125D, 12.5D));
        shape = join(shape, Block.box(10.375D, 0.625D, 9.25D, 13.0D, 0.75D, 9.375D));
        shape = join(shape, Block.box(9.875D, 0.625D, 12.125D, 10.0D, 0.75D, 12.25D));
        shape = join(shape, Block.box(10.375D, 0.625D, 12.125D, 11.25D, 0.75D, 12.25D));
        shape = join(shape, Block.box(12.0D, 0.0D, 7.5D, 12.25D, 0.125D, 7.625D));
        shape = join(shape, Block.box(9.5D, 0.125D, 12.5D, 13.0D, 0.25D, 12.625D));
        shape = join(shape, Block.box(10.875D, 0.0D, 13.25D, 11.125D, 0.125D, 13.375D));
        shape = join(shape, Block.box(9.5D, 0.625D, 9.625D, 13.125D, 0.75D, 9.75D));
        shape = join(shape, Block.box(10.125D, 0.25D, 12.875D, 12.0D, 0.375D, 13.0D));
        shape = join(shape, Block.box(9.5D, 0.375D, 12.5D, 13.0D, 0.5D, 12.625D));
        shape = join(shape, Block.box(10.375D, 0.875D, 12.25D, 11.0D, 1.0D, 12.375D));
        shape = join(shape, Block.box(10.0D, 0.5D, 9.375D, 13.0D, 0.625D, 9.5D));
        shape = join(shape, Block.box(8.875D, 0.625D, 9.875D, 13.25D, 0.75D, 10.0D));
        shape = join(shape, Block.box(11.375D, 0.125D, 7.75D, 12.375D, 0.25D, 7.875D));
        shape = join(shape, Block.box(12.625D, 0.125D, 7.75D, 12.875D, 0.25D, 7.875D));
        shape = join(shape, Block.box(9.625D, 0.625D, 11.5D, 12.75D, 0.75D, 11.625D));
        shape = join(shape, Block.box(11.0D, 0.5D, 9.0D, 12.875D, 0.625D, 9.125D));
        shape = join(shape, Block.box(9.875D, 0.5D, 12.125D, 10.0D, 0.625D, 12.25D));
        shape = join(shape, Block.box(10.375D, 0.5D, 12.125D, 11.25D, 0.625D, 12.25D));
        shape = join(shape, Block.box(8.5D, 0.25D, 11.5D, 13.875D, 0.375D, 11.625D));
        shape = join(shape, Block.box(11.25D, 0.875D, 8.875D, 12.25D, 1.0D, 9.0D));
        shape = join(shape, Block.box(12.625D, 0.875D, 8.875D, 12.75D, 1.0D, 9.0D));
        shape = join(shape, Block.box(8.375D, 0.25D, 11.25D, 13.75D, 0.375D, 11.375D));
        shape = join(shape, Block.box(10.375D, 0.5D, 12.25D, 11.0D, 0.625D, 12.375D));
        shape = join(shape, Block.box(10.375D, 0.75D, 12.25D, 11.0D, 0.875D, 12.375D));
        shape = join(shape, Block.box(10.125D, 0.375D, 13.0D, 10.5D, 0.5D, 13.125D));
        shape = join(shape, Block.box(10.75D, 0.375D, 13.0D, 11.75D, 0.5D, 13.125D));
        shape = join(shape, Block.box(11.875D, 0.875D, 8.625D, 12.125D, 1.0D, 8.75D));
        shape = join(shape, Block.box(9.5D, 0.375D, 12.75D, 9.75D, 0.5D, 12.875D));
        shape = join(shape, Block.box(10.125D, 0.375D, 12.75D, 12.375D, 0.5D, 12.875D));
        shape = join(shape, Block.box(11.875D, 0.5D, 8.625D, 12.125D, 0.625D, 8.75D));
        shape = join(shape, Block.box(11.25D, 0.5D, 8.875D, 12.25D, 0.625D, 9.0D));
        shape = join(shape, Block.box(12.625D, 0.5D, 8.875D, 12.75D, 0.625D, 9.0D));
        shape = join(shape, Block.box(10.125D, 0.125D, 13.0D, 10.5D, 0.25D, 13.125D));
        shape = join(shape, Block.box(10.75D, 0.125D, 13.0D, 11.75D, 0.25D, 13.125D));
        shape = join(shape, Block.box(11.5D, 0.5D, 8.75D, 12.25D, 0.625D, 8.875D));
        shape = join(shape, Block.box(10.5D, 0.875D, 12.375D, 10.625D, 1.0D, 12.5D));
        shape = join(shape, Block.box(11.0D, 0.625D, 9.0D, 12.875D, 0.75D, 9.125D));
        shape = join(shape, Block.box(10.875D, 0.375D, 13.25D, 11.125D, 0.5D, 13.375D));
        shape = join(shape, Block.box(10.5D, 0.625D, 12.375D, 10.625D, 0.75D, 12.5D));
        shape = join(shape, Block.box(12.0D, 0.125D, 7.5D, 12.25D, 0.25D, 7.625D));
        shape = join(shape, Block.box(10.875D, 0.125D, 13.25D, 11.125D, 0.25D, 13.375D));
        shape = join(shape, Block.box(11.25D, 0.625D, 8.875D, 12.25D, 0.75D, 9.0D));
        shape = join(shape, Block.box(12.625D, 0.625D, 8.875D, 12.75D, 0.75D, 9.0D));
        shape = join(shape, Block.box(11.875D, 0.625D, 8.625D, 12.125D, 0.75D, 8.75D));
        shape = join(shape, Block.box(10.5D, 0.5D, 12.375D, 10.625D, 0.625D, 12.5D));
        shape = join(shape, Block.box(10.75D, 0.0D, 13.125D, 11.5D, 0.125D, 13.25D));
        shape = join(shape, Block.box(12.0D, 0.25D, 7.5D, 12.25D, 0.375D, 7.625D));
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
        return new ItemStack(this);
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder)
    {
        ItemStack tool = builder.getParameter(LootContextParams.TOOL);
        if (tool == null || !ToolTiers.isFlintOrBetterPickaxe(tool))
        {
            return Collections.emptyList();
        }
        return List.of(new ItemStack(ModItems.SMALL_STONE.get()));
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
