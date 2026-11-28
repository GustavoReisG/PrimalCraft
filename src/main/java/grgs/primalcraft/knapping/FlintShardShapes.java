package grgs.primalcraft.knapping;

/**
 * Default flint-plate occupancy grid, loaded from
 * {@code data/<namespace>/knapping_patterns/flint_plate.png} (white=1, black=0).
 * Default fallback is a full 16×16 solid plate.
 * <p>
 * Coordinate convention (model space before FACING rotate):
 * Columns A-P = west → east; rows 1-16 = south → north.
 * IWS sets FACING = playerLook.opposite() so texture/item bottom faces the player.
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

    /** Hardcoded fallback if the datapack file is missing: full plate. */
    private static PixelGrid fallback()
    {
        PixelGrid grid = new PixelGrid();
        for (int y = 0; y < PixelGrid.SIZE; y++)
        {
            for (int x = 0; x < PixelGrid.SIZE; x++)
            {
                grid.set(x, y, true);
            }
        }
        return grid;
    }
}