package grgs.primalcraft.client;

import grgs.primalcraft.item.ArmorPlating;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.IItemDecorator;

/** Draws a blue plating-progress bar in the durability bar slot. */
public final class ArmorPlatingBarDecorator implements IItemDecorator
{
    @Override
    public boolean render(GuiGraphics gui, Font font, ItemStack stack, int xOffset, int yOffset)
    {
        if (!ArmorPlating.showProgressBar(stack))
        {
            return false;
        }
        int width = ArmorPlating.getBarWidth(stack);
        if (width <= 0)
        {
            return false;
        }
        int x = xOffset + 2;
        int y = yOffset + 13;
        gui.fill(RenderType.guiOverlay(), x, y, x + 13, y + 2, 0xFF000000);
        gui.fill(RenderType.guiOverlay(), x, y, x + width, y + 1, 0xFF000000 | ArmorPlating.BAR_COLOR);
        return true;
    }
}
