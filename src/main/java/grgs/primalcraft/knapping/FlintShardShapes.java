package grgs.primalcraft.knapping;

/**
 * Default flint-shard occupancy grid (A1..P16), loaded from datapack
 * data/&lt;namespace&gt;/pixel_shapes/flint_shard.json.
 * <p>
 * Coordinate convention (model space before FACING rotate):
 * Columns A-P = west to east (left to right looking from south toward north).
 * Rows 1-16 = south face to north face.
 * Placed blocks use FACING = placerLook.getOpposite() so the north face points at the player.
 */
public final class FlintShardShapes
{
    private static PixelGrid DEFAULT = fallback();

    private FlintShardShapes()
    {
    }

    public static void setDefault(PixelGrid grid)
    {
        DEFAULT = grid == null ? fallback() : new PixelGrid(grid);
    }

    public static PixelGrid create()
    {
        return new PixelGrid(DEFAULT);
    }

    public static PixelGrid pristine()
    {
        return DEFAULT;
    }

    /** Hardcoded fallback if the datapack file is missing. */
    private static PixelGrid fallback()
    {
        PixelGrid grid = new PixelGrid();
        byte[] values = new byte[]{
                0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
                0, 0, 0, 0, 0, 0, 1, 1, 1, 1, 1, 0, 0, 0, 0, 0,
                0, 0, 0, 0, 0, 1, 1, 1, 1, 1, 1, 1, 0, 0, 0, 0,
                0, 0, 0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0, 0, 0,
                0, 0, 0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0, 0, 0,
                0, 0, 0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0,
                0, 0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0,
                0, 0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0,
                0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0,
                0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0, 0,
                0, 0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0, 0, 0,
                0, 0, 0, 0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0, 0, 0,
                0, 0, 0, 0, 0, 1, 1, 1, 1, 1, 1, 1, 0, 0, 0, 0,
                0, 0, 0, 0, 0, 0, 1, 1, 1, 1, 1, 0, 0, 0, 0, 0,
                0, 0, 0, 0, 0, 0, 0, 1, 1, 1, 0, 0, 0, 0, 0, 0,
                0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
        };
        for (int i = 0; i < PixelGrid.COUNT; i++)
        {
            grid.set(i % PixelGrid.SIZE, i / PixelGrid.SIZE, values[i] != 0);
        }
        return grid;
    }
}
