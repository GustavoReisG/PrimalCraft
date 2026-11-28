package grgs.primalcraft.pottery;

import grgs.primalcraft.block.entity.ClayBlockEntity;

/**
 * Fired jar sizes: ore-slot capacity and pottery outer pattern (top→bottom).
 */
public enum ClayJarSize
{
    TINY(4, ClayPatterns.TINY_JAR_OUTER_TOP_TO_BOTTOM),
    SMALL(8, ClayPatterns.SMALL_JAR_OUTER_TOP_TO_BOTTOM),
    MEDIUM(12, ClayPatterns.MEDIUM_JAR_OUTER_TOP_TO_BOTTOM),
    LARGE(16, ClayPatterns.LARGE_JAR_OUTER_TOP_TO_BOTTOM);

    public static final int MB_PER_ORE = 250;

    private final int oreSlots;
    private final int[] outerTopToBottom;

    ClayJarSize(int oreSlots, int[] outerTopToBottom)
    {
        this.oreSlots = oreSlots;
        this.outerTopToBottom = outerTopToBottom;
    }

    public int oreSlots()
    {
        return oreSlots;
    }

    public int capacityMb()
    {
        return oreSlots * MB_PER_ORE;
    }

    public int[] outerTopToBottom()
    {
        return outerTopToBottom;
    }

    /** Highest clay layer index (0 = LVL1). */
    public int maxClayLayer()
    {
        for (int i = ClayBlockEntity.LAYERS - 1; i >= 0; i--)
        {
            if (ClayPatterns.outerForLayer(outerTopToBottom, i) > 0)
            {
                return i;
            }
        }
        return 0;
    }

    /**
     * Fill surface Y in block pixels (0..16). Content sits on the solid floor (top of LVL1 = y 1)
     * and stops one layer below the rim ({@link #maxClayLayer()}).
     */
    public float fillSurfaceY(float fillFraction)
    {
        float clamped = Math.max(0f, Math.min(1f, fillFraction));
        int maxClay = maxClayLayer();
        float minY = 1f;
        float maxY = maxClay; // top of layer (maxClay - 1)
        if (maxY <= minY)
        {
            return minY;
        }
        return minY + (maxY - minY) * clamped;
    }

    /** Inner hole diameter at the layer just below the fill surface. */
    public int holeAtFillY(float fillY)
    {
        int layer = Math.max(0, Math.min(ClayBlockEntity.LAYERS - 1, (int) Math.floor(fillY) - 1));
        if (layer < 0)
        {
            layer = 0;
        }
        int hole = ClayPatterns.holeForLayer(outerTopToBottom, layer);
        if (hole <= 0)
        {
            // Solid floor layer — use cavity of the layer above if any.
            if (layer + 1 < ClayBlockEntity.LAYERS)
            {
                hole = ClayPatterns.holeForLayer(outerTopToBottom, layer + 1);
            }
        }
        return Math.max(2, hole);
    }
}
