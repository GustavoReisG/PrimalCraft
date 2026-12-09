package grgs.primalcraft.client;

import grgs.primalcraft.item.AreaMining;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.IItemDecorator;

/**
 * 1px enchanted-looking gold border on the icon edge (inventory GUI only).
 * Does not add item foil — the tool only glints if actually enchanted.
 */
public final class AreaMiningDecorator implements IItemDecorator
{
    /** Enchant-like purple/magenta. */
    private static final int C_A = 0xFFC44CFF;
    /** Bright gold highlight. */
    private static final int C_B = 0xFFFFE08A;
    /** Deep gold. */
    private static final int C_C = 0xFFB8860B;

    @Override
    public boolean render(GuiGraphics gui, Font font, ItemStack stack, int xOffset, int yOffset)
    {
        if (!AreaMining.hasUpgrade(stack))
        {
            return false;
        }

        // Moving shimmer along the perimeter (enchant-glint feel, border only).
        float phase = (System.currentTimeMillis() % 2000L) / 2000.0f;

        // Top & bottom edges
        for (int i = 0; i < 16; i++)
        {
            gui.fill(RenderType.guiOverlay(),
                    xOffset + i, yOffset,
                    xOffset + i + 1, yOffset + 1,
                    shimmerColor(i, 0, phase));
            gui.fill(RenderType.guiOverlay(),
                    xOffset + i, yOffset + 15,
                    xOffset + i + 1, yOffset + 16,
                    shimmerColor(i, 15, phase));
        }
        // Left & right edges (skip corners already drawn)
        for (int i = 1; i < 15; i++)
        {
            gui.fill(RenderType.guiOverlay(),
                    xOffset, yOffset + i,
                    xOffset + 1, yOffset + i + 1,
                    shimmerColor(0, i, phase));
            gui.fill(RenderType.guiOverlay(),
                    xOffset + 15, yOffset + i,
                    xOffset + 16, yOffset + i + 1,
                    shimmerColor(15, i, phase));
        }
        return true;
    }

    private static int shimmerColor(int lx, int ly, float phase)
    {
        // Distance along a 60px perimeter loop for a traveling highlight.
        int along;
        if (ly == 0)
        {
            along = lx;
        }
        else if (lx == 15)
        {
            along = 16 + ly;
        }
        else if (ly == 15)
        {
            along = 32 + (15 - lx);
        }
        else
        {
            along = 48 + (15 - ly);
        }
        float wave = (along / 60.0f) + phase;
        float t = 0.5f + 0.5f * Mth.sin(wave * Mth.TWO_PI);
        if (t > 0.66f)
        {
            return lerpArgb(C_B, C_A, (t - 0.66f) / 0.34f);
        }
        if (t > 0.33f)
        {
            return lerpArgb(C_A, C_C, (t - 0.33f) / 0.33f);
        }
        return lerpArgb(C_C, C_B, t / 0.33f);
    }

    private static int lerpArgb(int from, int to, float t)
    {
        t = Mth.clamp(t, 0.0f, 1.0f);
        int a = (int) Mth.lerp(t, (from >>> 24) & 0xFF, (to >>> 24) & 0xFF);
        int r = (int) Mth.lerp(t, (from >>> 16) & 0xFF, (to >>> 16) & 0xFF);
        int g = (int) Mth.lerp(t, (from >>> 8) & 0xFF, (to >>> 8) & 0xFF);
        int b = (int) Mth.lerp(t, from & 0xFF, to & 0xFF);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }
}
