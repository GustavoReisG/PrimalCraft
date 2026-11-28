package grgs.primalcraft.pottery;

import grgs.primalcraft.block.entity.ClayBlockEntity;
import grgs.primalcraft.item.ModItems;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

/**
 * Target clay layer patterns that award an item when carved on the IPB.
 * Outer sizes are listed top→bottom (LVL16…LVL1). Hole = outer−2 except bottom (LVL1) = 0;
 * outer 0 means empty layer (hole 0).
 */
public final class ClayPatterns
{
    /** Large clay jar — outer diameters from top (LVL16) to bottom (LVL1). Capacity 4. */
    public static final int[] LARGE_JAR_OUTER_TOP_TO_BOTTOM = {
            6, 8, 10, 12, 14, 14, 14, 14, 14, 14, 14, 14, 14, 14, 12, 10
    };

    /** Medium clay jar — outer diameters from top (LVL16) to bottom (LVL1). Capacity 3. */
    public static final int[] MEDIUM_JAR_OUTER_TOP_TO_BOTTOM = {
            0, 0, 6, 8, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 8
    };

    /** Small clay jar — outer diameters from top (LVL16) to bottom (LVL1). Capacity 2. */
    public static final int[] SMALL_JAR_OUTER_TOP_TO_BOTTOM = {
            0, 0, 0, 0, 0, 0, 6, 8, 10, 10, 10, 10, 10, 10, 10, 8
    };

    /** Tiny clay jar — outer diameters from top (LVL16) to bottom (LVL1). Capacity 1. */
    public static final int[] TINY_JAR_OUTER_TOP_TO_BOTTOM = {
            0, 0, 0, 0, 0, 0, 0, 0, 6, 8, 8, 8, 8, 8, 8, 6
    };

    /** Clay bucket — outer diameters from top (LVL16) to bottom (LVL1). */
    public static final int[] BUCKET_OUTER_TOP_TO_BOTTOM = {
            0, 0, 0, 0, 12, 12, 12, 12, 12, 12, 12, 12, 12, 12, 10, 8
    };

    private ClayPatterns()
    {
    }

    public static int outerForLayer(int[] outerTopToBottom, int layerIndex)
    {
        return outerTopToBottom[ClayBlockEntity.LAYERS - 1 - layerIndex];
    }

    public static int holeForLayer(int[] outerTopToBottom, int layerIndex)
    {
        int outer = outerForLayer(outerTopToBottom, layerIndex);
        if (outer <= 0)
        {
            return 0;
        }
        return layerIndex == 0 ? 0 : Math.max(0, outer - 2);
    }

    public static int jarHoleForLayer(int layerIndex)
    {
        return holeForLayer(LARGE_JAR_OUTER_TOP_TO_BOTTOM, layerIndex);
    }

    public static int jarOuterForLayer(int layerIndex)
    {
        return outerForLayer(LARGE_JAR_OUTER_TOP_TO_BOTTOM, layerIndex);
    }

    public static int bucketHoleForLayer(int layerIndex)
    {
        return holeForLayer(BUCKET_OUTER_TOP_TO_BOTTOM, layerIndex);
    }

    public static int bucketOuterForLayer(int layerIndex)
    {
        return outerForLayer(BUCKET_OUTER_TOP_TO_BOTTOM, layerIndex);
    }

    public static Optional<ItemStack> match(ClayBlockEntity clay)
    {
        if (matchesPattern(clay, LARGE_JAR_OUTER_TOP_TO_BOTTOM))
        {
            return Optional.of(new ItemStack(ModItems.CLAY_LARGE_JAR.get()));
        }
        if (matchesPattern(clay, MEDIUM_JAR_OUTER_TOP_TO_BOTTOM))
        {
            return Optional.of(new ItemStack(ModItems.CLAY_MEDIUM_JAR.get()));
        }
        if (matchesPattern(clay, SMALL_JAR_OUTER_TOP_TO_BOTTOM))
        {
            return Optional.of(new ItemStack(ModItems.CLAY_SMALL_JAR.get()));
        }
        if (matchesPattern(clay, TINY_JAR_OUTER_TOP_TO_BOTTOM))
        {
            return Optional.of(new ItemStack(ModItems.CLAY_TINY_JAR.get()));
        }
        if (matchesPattern(clay, BUCKET_OUTER_TOP_TO_BOTTOM))
        {
            return Optional.of(new ItemStack(ModItems.CLAY_BUCKET.get()));
        }
        return Optional.empty();
    }

    public static boolean matchesJar(ClayBlockEntity clay)
    {
        return matchesPattern(clay, LARGE_JAR_OUTER_TOP_TO_BOTTOM)
                || matchesPattern(clay, MEDIUM_JAR_OUTER_TOP_TO_BOTTOM)
                || matchesPattern(clay, SMALL_JAR_OUTER_TOP_TO_BOTTOM)
                || matchesPattern(clay, TINY_JAR_OUTER_TOP_TO_BOTTOM);
    }

    public static boolean matchesBucket(ClayBlockEntity clay)
    {
        return matchesPattern(clay, BUCKET_OUTER_TOP_TO_BOTTOM);
    }

    private static boolean matchesPattern(ClayBlockEntity clay, int[] outerTopToBottom)
    {
        for (int i = 0; i < ClayBlockEntity.LAYERS; i++)
        {
            if (clay.getSize(i) != outerForLayer(outerTopToBottom, i)
                    || clay.getHole(i) != holeForLayer(outerTopToBottom, i))
            {
                return false;
            }
        }
        return true;
    }
}
