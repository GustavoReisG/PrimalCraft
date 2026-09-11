package grgs.primalcraft.knapping;

import grgs.primalcraft.item.ModItems;
import net.minecraft.world.item.ItemStack;

/**
 * Baked knapping targets. Each pattern is an exact A1-P16 match.
 */
public final class KnappingPatternsBootstrap
{
    private KnappingPatternsBootstrap()
    {
    }

    public static void registerAll()
    {
        KnappingPatterns.clear();
        KnappingPatterns.register("flint_blade", flintBladeGrid(), new ItemStack(ModItems.FLINT_BLADE.get()));
    }

    /**
     * From flint knife blade texture (44 solid cells):
     * I5-J5, H6-J6, G7-J8, F9-J13, G14-J14, H15-I15.
     */
    public static PixelGrid flintBladeGrid()
    {
        PixelGrid grid = new PixelGrid();
        byte[] values = new byte[] {
        0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, // 1: A1-P1
        0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, // 2: A2-P2
        0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, // 3: A3-P3
        0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, // 4: A4-P4
        0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0, 0, // 5: I5-J5
        0, 0, 0, 0, 0, 0, 0, 1, 1, 1, 0, 0, 0, 0, 0, 0, // 6: H6-J6
        0, 0, 0, 0, 0, 0, 1, 1, 1, 1, 0, 0, 0, 0, 0, 0, // 7: G7-J7
        0, 0, 0, 0, 0, 0, 1, 1, 1, 1, 0, 0, 0, 0, 0, 0, // 8: G8-J8
        0, 0, 0, 0, 0, 1, 1, 1, 1, 1, 0, 0, 0, 0, 0, 0, // 9: F9-J9
        0, 0, 0, 0, 0, 1, 1, 1, 1, 1, 0, 0, 0, 0, 0, 0, // 10: F10-J10
        0, 0, 0, 0, 0, 1, 1, 1, 1, 1, 0, 0, 0, 0, 0, 0, // 11: F11-J11
        0, 0, 0, 0, 0, 1, 1, 1, 1, 1, 0, 0, 0, 0, 0, 0, // 12: F12-J12
        0, 0, 0, 0, 0, 1, 1, 1, 1, 1, 0, 0, 0, 0, 0, 0, // 13: F13-J13
        0, 0, 0, 0, 0, 0, 1, 1, 1, 1, 0, 0, 0, 0, 0, 0, // 14: G14-J14
        0, 0, 0, 0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0, 0, 0, // 15: H15-I15
        0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, // 16: A16-P16
        };
        for (int i = 0; i < PixelGrid.COUNT; i++)
        {
            grid.set(i % PixelGrid.SIZE, i / PixelGrid.SIZE, values[i] != 0);
        }
        return grid;
    }
}
