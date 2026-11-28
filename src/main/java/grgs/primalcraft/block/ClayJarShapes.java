package grgs.primalcraft.block;

import grgs.primalcraft.block.entity.ClayBlockEntity;
import grgs.primalcraft.pottery.ClayPatterns;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Shared voxel outlines for clay jar / bucket pottery blocks. */
public final class ClayJarShapes
{
    public static final VoxelShape LARGE_JAR = buildShape(ClayPatterns.LARGE_JAR_OUTER_TOP_TO_BOTTOM);
    public static final VoxelShape MEDIUM_JAR = buildShape(ClayPatterns.MEDIUM_JAR_OUTER_TOP_TO_BOTTOM);
    public static final VoxelShape SMALL_JAR = buildShape(ClayPatterns.SMALL_JAR_OUTER_TOP_TO_BOTTOM);
    public static final VoxelShape TINY_JAR = buildShape(ClayPatterns.TINY_JAR_OUTER_TOP_TO_BOTTOM);
    public static final VoxelShape BUCKET = buildShape(ClayPatterns.BUCKET_OUTER_TOP_TO_BOTTOM);

    private ClayJarShapes()
    {
    }

    private static VoxelShape buildShape(int[] outerTopToBottom)
    {
        VoxelShape shape = Shapes.empty();
        for (int layer = 0; layer < ClayBlockEntity.LAYERS; layer++)
        {
            int outer = ClayPatterns.outerForLayer(outerTopToBottom, layer);
            int hole = ClayPatterns.holeForLayer(outerTopToBottom, layer);
            VoxelShape disk = ClayBlockEntity.shapeForLayer(layer, outer, hole);
            if (!disk.isEmpty())
            {
                shape = Shapes.joinUnoptimized(shape, disk, BooleanOp.OR);
            }
        }
        return shape.optimize();
    }
}
