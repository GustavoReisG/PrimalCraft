package grgs.primalcraft.block;

/**
 * Shared math for the 4×4×4 pebble pile grid (64 cells, each 4×4×4 px).
 */
public final class StoneStationGrid
{
    public static final int SIZE = 4;
    public static final int COUNT = SIZE * SIZE * SIZE;
    /** Cell size in Blockbench pixels. */
    public static final int CELL_PX = 16 / SIZE;

    /**
     * Exact mask for a full bottom layer only (cy = 0, all 16 cells).
     * This is the Improvised Work Station shape.
     */
    public static final long BOTTOM_LAYER_MASK;

    static
    {
        long mask = 0L;
        for (int cz = 0; cz < SIZE; cz++)
        {
            for (int cx = 0; cx < SIZE; cx++)
            {
                mask |= 1L << index(cx, 0, cz);
            }
        }
        BOTTOM_LAYER_MASK = mask;
    }

    private StoneStationGrid()
    {
    }

    public static int index(int cx, int cy, int cz)
    {
        return (cy * SIZE + cz) * SIZE + cx;
    }

    public static int clampCell(int v)
    {
        return Math.max(0, Math.min(SIZE - 1, v));
    }

    /** Maps a 0..1 local axis coordinate to a cell index 0..3. */
    public static int axisToCell(double local01)
    {
        double t = Math.max(0.0D, Math.min(0.999999D, local01));
        return clampCell((int) Math.floor(t * SIZE));
    }

    public static boolean isBottomLayerOnly(long cells)
    {
        return cells == BOTTOM_LAYER_MASK;
    }
}
