package grgs.primalcraft.knapping;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;

import java.util.BitSet;

/**
 * 16x16 pixel grid addressed as A1..P16 (columns A-P, rows 1-16).
 * Values are 0 (empty / transparent) or 1 (solid).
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

    public static PixelGrid fromBitSet(BitSet mask)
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
        char col = (char) ('A' + Mth.clamp(x, 0, SIZE - 1));
        int row = Mth.clamp(y, 0, SIZE - 1) + 1;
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

    public boolean clear(int x, int y)
    {
        if (!get(x, y))
        {
            return false;
        }
        set(x, y, false);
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

    public BitSet toBitSet()
    {
        BitSet bits = new BitSet(COUNT);
        for (int i = 0; i < COUNT; i++)
        {
            if (values[i] == 1)
            {
                bits.set(i);
            }
        }
        return bits;
    }

    public CompoundTag save()
    {
        CompoundTag tag = new CompoundTag();
        for (int y = 0; y < SIZE; y++)
        {
            for (int x = 0; x < SIZE; x++)
            {
                tag.putByte(key(x, y), values[index(x, y)]);
            }
        }
        return tag;
    }

    public void load(CompoundTag tag)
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

    public static PixelGrid fromTag(CompoundTag tag)
    {
        PixelGrid grid = new PixelGrid();
        if (tag != null)
        {
            grid.load(tag);
        }
        return grid;
    }
}
