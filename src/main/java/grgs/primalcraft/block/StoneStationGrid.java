package grgs.primalcraft.block;

import net.minecraft.core.Direction;

import java.util.Optional;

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

    /**
     * Primal Oven layers (cy 0..3). Each row is west→east; last row faces the player (FACING).
     * <pre>
     * y0: 1111 / 1111 / 1111 / 1111
     * y1: 1111 / 1001 / 1001 / 1001
     * y2: 1111 / 1001 / 1001 / 1111
     * y3: 1111 / 1001 / 1001 / 1111
     * </pre>
     */
    private static final int[][][] OVEN_LAYERS = {
            {
                    {1, 1, 1, 1},
                    {1, 1, 1, 1},
                    {1, 1, 1, 1},
                    {1, 1, 1, 1}
            },
            {
                    {1, 1, 1, 1},
                    {1, 0, 0, 1},
                    {1, 0, 0, 1},
                    {1, 0, 0, 1}
            },
            {
                    {1, 1, 1, 1},
                    {1, 0, 0, 1},
                    {1, 0, 0, 1},
                    {1, 1, 1, 1}
            },
            {
                    {1, 1, 1, 1},
                    {1, 0, 0, 1},
                    {1, 0, 0, 1},
                    {1, 1, 1, 1}
            }
    };

    /**
     * Improvised Potter's Bench layers (cy 0..3). Pedestal base, stem, full top slab.
     * Each row is west→east; last row faces the player (FACING).
     * <pre>
     * y0: 0110 / 1111 / 1111 / 0110
     * y1: 0000 / 0110 / 0110 / 0000
     * y2: 0000 / 0110 / 0110 / 0000
     * y3: 1111 / 1111 / 1111 / 1111
     * </pre>
     */
    private static final int[][][] POTTERS_BENCH_LAYERS = {
            {
                    {0, 1, 1, 0},
                    {1, 1, 1, 1},
                    {1, 1, 1, 1},
                    {0, 1, 1, 0}
            },
            {
                    {0, 0, 0, 0},
                    {0, 1, 1, 0},
                    {0, 1, 1, 0},
                    {0, 0, 0, 0}
            },
            {
                    {0, 0, 0, 0},
                    {0, 1, 1, 0},
                    {0, 1, 1, 0},
                    {0, 0, 0, 0}
            },
            {
                    {1, 1, 1, 1},
                    {1, 1, 1, 1},
                    {1, 1, 1, 1},
                    {1, 1, 1, 1}
            }
    };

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

    /**
     * Builds the Primal Oven cell mask for a facing.
     * Pattern row 3 (diagram bottom) sits on the FACING side (toward the player).
     */
    public static long ovenMask(Direction facing)
    {
        return maskFromLayers(OVEN_LAYERS, facing);
    }

    /** True if {@code cells} matches the oven pattern for some horizontal facing. */
    public static Optional<Direction> matchOvenFacing(long cells)
    {
        for (Direction facing : Direction.Plane.HORIZONTAL)
        {
            if (cells == ovenMask(facing))
            {
                return Optional.of(facing);
            }
        }
        return Optional.empty();
    }

    /**
     * Builds the Improvised Potter's Bench cell mask for a facing.
     * Pattern row 3 (diagram bottom) sits on the FACING side (toward the player).
     */
    public static long pottersBenchMask(Direction facing)
    {
        return maskFromLayers(POTTERS_BENCH_LAYERS, facing);
    }

    /** True if {@code cells} matches the Improvised Potter's Bench pattern for some horizontal facing. */
    public static Optional<Direction> matchPottersBenchFacing(long cells)
    {
        for (Direction facing : Direction.Plane.HORIZONTAL)
        {
            if (cells == pottersBenchMask(facing))
            {
                return Optional.of(facing);
            }
        }
        return Optional.empty();
    }

    private static long maskFromLayers(int[][][] layers, Direction facing)
    {
        long mask = 0L;
        for (int cy = 0; cy < SIZE; cy++)
        {
            for (int row = 0; row < SIZE; row++)
            {
                for (int col = 0; col < SIZE; col++)
                {
                    if (layers[cy][row][col] == 0)
                    {
                        continue;
                    }
                    int[] xz = localToWorldCell(facing, col, row);
                    mask |= 1L << index(xz[0], cy, xz[1]);
                }
            }
        }
        return mask;
    }

    /**
     * Pattern (col, row): col west→east in diagram, row 0 = away from player, row 3 = toward FACING.
     * Returns world {@code [cx, cz]}.
     */
    public static int[] localToWorldCell(Direction facing, int col, int row)
    {
        return switch (facing)
        {
            case SOUTH -> new int[]{col, row};
            case NORTH -> new int[]{SIZE - 1 - col, SIZE - 1 - row};
            case WEST -> new int[]{row, SIZE - 1 - col};
            case EAST -> new int[]{SIZE - 1 - row, col};
            default -> new int[]{col, row};
        };
    }
}
