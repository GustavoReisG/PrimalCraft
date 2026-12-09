package grgs.primalcraft.client;

import grgs.primalcraft.item.ShieldPlating;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.IItemDecorator;

/** Plating progress on wooden shields (same blue bar as armor). */
public final class ShieldPlatingBarDecorator implements IItemDecorator
{
    @Override
    public boolean render(GuiGraphics gui, Font font, ItemStack stack, int xOffset, int yOffset)
    {
        if (!ShieldPlating.showProgressBar(stack))
        {
            return false;
        }
        int width = ShieldPlating.getBarWidth(stack);
        if (width <= 0)
        {
            return false;
        }
        int x = xOffset + 2;
        int y = yOffset + 13;
        gui.fill(RenderType.guiOverlay(), x, y, x + 13, y + 2, 0xFF000000);
        gui.fill(RenderType.guiOverlay(), x, y, x + width, y + 1, 0xFF000000 | ShieldPlating.BAR_COLOR);
        return true;
    }
}
