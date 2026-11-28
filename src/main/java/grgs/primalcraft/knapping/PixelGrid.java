package grgs.primalcraft.knapping;

/**
 * 16x16 pixel grid addressed as A1..P16 (columns A-P, rows 1-16).
 * Values are 0 (empty / transparent) or 1 (solid).
 * <p>
 * Model-space convention (before block FACING is applied):
 * <ul>
 *   <li>Columns A->P: west -> east (left -> right looking from south toward north)</li>
 *   <li>Rows 1->16: south face -> north face</li>
 * </ul>
 */
public final class PixelGrid
{
    public static final int SIZE = 16;
    public static final int COUNT = SIZE * SIZE;
    public static final String TAG_PIXELS = "Pixels";

    private final byte[] values = new byte[COUNT];

    public PixelGrid()
    {
    }

    public PixelGrid(PixelGrid other)
    {
        System.arraycopy(other.values, 0, this.values, 0, COUNT);
    }

    public static PixelGrid fromBitSet(java.util.BitSet mask)
    {
        PixelGrid grid = new PixelGrid();
        for (int i = 0; i < COUNT; i++)
        {
            grid.values[i] = (byte) (mask.get(i) ? 1 : 0);
        }
        return grid;
    }

    public static String key(int x, int y)
    {
        char col = (char) ('A' + net.minecraft.util.Mth.clamp(x, 0, SIZE - 1));
        int row = net.minecraft.util.Mth.clamp(y, 0, SIZE - 1) + 1;
        return col + Integer.toString(row);
    }

    public static int index(int x, int y)
    {
        return y * SIZE + x;
    }

    public static int[] parseKey(String key)
    {
        if (key == null || key.length() < 2)
        {
            return null;
        }
        char col = Character.toUpperCase(key.charAt(0));
        if (col < 'A' || col > 'P')
        {
            return null;
        }
        try
        {
            int row = Integer.parseInt(key.substring(1));
            if (row < 1 || row > SIZE)
            {
                return null;
            }
            return new int[]{col - 'A', row - 1};
        }
        catch (NumberFormatException e)
        {
            return null;
        }
    }

    public boolean get(int x, int y)
    {
        if (x < 0 || x >= SIZE || y < 0 || y >= SIZE)
        {
            return false;
        }
        return values[index(x, y)] == 1;
    }

    public void set(int x, int y, boolean solid)
    {
        if (x < 0 || x >= SIZE || y < 0 || y >= SIZE)
        {
            return;
        }
        values[index(x, y)] = (byte) (solid ? 1 : 0);
    }

    public static PixelGrid full()
    {
        PixelGrid grid = new PixelGrid();
        for (int y = 0; y < SIZE; y++)
        {
            for (int x = 0; x < SIZE; x++)
            {
                grid.set(x, y, true);
            }
        }
        return grid;
    }

    public boolean clear(int x, int y)
    {
        if (!get(x, y))
        {
            return false;
        }
        set(x, y, false);
        return true;
    }

    public boolean isEmpty()
    {
        for (int i = 0; i < COUNT; i++)
        {
            if (values[i] != 0)
            {
                return false;
            }
        }
        return true;
    }

    public boolean equalsGrid(PixelGrid other)
    {
        if (other == null)
        {
            return false;
        }
        for (int i = 0; i < COUNT; i++)
        {
            if (values[i] != other.values[i])
            {
                return false;
            }
        }
        return true;
    }

    /** True if {@code other} matches this grid under any 90° rotation or mirror. */
    public boolean equalsGridAnyOrientation(PixelGrid other)
    {
        if (other == null)
        {
            return false;
        }
        if (equalsGrid(other))
        {
            return true;
        }
        PixelGrid rotated = this;
        for (int i = 0; i < 3; i++)
        {
            rotated = rotated.rotate90Clockwise();
            if (rotated.equalsGrid(other))
            {
                return true;
            }
        }
        PixelGrid mirrored = mirrorHorizontal();
        if (mirrored.equalsGrid(other))
        {
            return true;
        }
        rotated = mirrored;
        for (int i = 0; i < 3; i++)
        {
            rotated = rotated.rotate90Clockwise();
            if (rotated.equalsGrid(other))
            {
                return true;
            }
        }
        return false;
    }

    public PixelGrid rotate90Clockwise()
    {
        PixelGrid out = new PixelGrid();
        for (int y = 0; y < SIZE; y++)
        {
            for (int x = 0; x < SIZE; x++)
            {
                out.values[index(SIZE - 1 - y, x)] = values[index(x, y)];
            }
        }
        return out;
    }

    public PixelGrid mirrorHorizontal()
    {
        PixelGrid out = new PixelGrid();
        for (int y = 0; y < SIZE; y++)
        {
            for (int x = 0; x < SIZE; x++)
            {
                out.values[index(SIZE - 1 - x, y)] = values[index(x, y)];
            }
        }
        return out;
    }

    public java.util.BitSet toBitSet()
    {
        java.util.BitSet bits = new java.util.BitSet(COUNT);
        for (int i = 0; i < COUNT; i++)
        {
            if (values[i] == 1)
            {
                bits.set(i);
            }
        }
        return bits;
    }

    public net.minecraft.nbt.CompoundTag save()
    {
        net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
        for (int y = 0; y < SIZE; y++)
        {
            for (int x = 0; x < SIZE; x++)
            {
                tag.putByte(key(x, y), values[index(x, y)]);
            }
        }
        return tag;
    }

    public void load(net.minecraft.nbt.CompoundTag tag)
    {
        for (int y = 0; y < SIZE; y++)
        {
            for (int x = 0; x < SIZE; x++)
            {
                String k = key(x, y);
                if (tag.contains(k))
                {
                    values[index(x, y)] = (byte) (tag.getByte(k) != 0 ? 1 : 0);
                }
                else
                {
                    values[index(x, y)] = 0;
                }
            }
        }
    }

    public static PixelGrid fromTag(net.minecraft.nbt.CompoundTag tag)
    {
        PixelGrid grid = new PixelGrid();
        if (tag != null)
        {
            grid.load(tag);
        }
        return grid;
    }

    /**
     * Loads A1..P16 keys from a JSON object ({@code 0}/{@code 1}). Missing keys are empty.
     */
    public static PixelGrid fromJsonPixels(com.google.gson.JsonObject pixels)
    {
        PixelGrid grid = new PixelGrid();
        if (pixels == null)
        {
            return grid;
        }
        for (var entry : pixels.entrySet())
        {
            int[] xy = parseKey(entry.getKey());
            if (xy == null)
            {
                continue;
            }
            int value = entry.getValue().getAsInt();
            grid.set(xy[0], xy[1], value != 0);
        }
        return grid;
    }

    /**
     * Builds a grid from a mask image. White / bright (luma ≥ 128) → 1, black / dark → 0.
     * Images larger than 16×16 are nearest-neighbor sampled into the grid.
     * <p>
     * {@link NativeImage#getPixelRGBA} returns ABGR packed as {@code A << 24 | B << 16 | G << 8 | R}.
     */
    public static PixelGrid fromMaskImage(com.mojang.blaze3d.platform.NativeImage image)
    {
        PixelGrid grid = new PixelGrid();
        if (image == null)
        {
            return grid;
        }
        int w = Math.max(1, image.getWidth());
        int h = Math.max(1, image.getHeight());
        for (int y = 0; y < SIZE; y++)
        {
            for (int x = 0; x < SIZE; x++)
            {
                int sx = Math.min(w - 1, (x * w) / SIZE);
                int sy = Math.min(h - 1, (y * h) / SIZE);
                int abgr = image.getPixelRGBA(sx, sy);
                int r = abgr & 0xFF;
                int g = (abgr >> 8) & 0xFF;
                int b = (abgr >> 16) & 0xFF;
                int luma = (r * 30 + g * 59 + b * 11) / 100;
                grid.set(x, y, luma >= 128);
            }
        }
        return grid;
    }
}
