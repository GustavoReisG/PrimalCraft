package grgs.primalcraft.client;

import grgs.primalcraft.inventory.SmelterMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/** Same texture and slot layout as the vanilla hopper. */
public class SmelterScreen extends AbstractContainerScreen<SmelterMenu>
{
    private static final ResourceLocation HOPPER_TEXTURE =
            new ResourceLocation("textures/gui/container/hopper.png");

    public SmelterScreen(SmelterMenu menu, Inventory inventory, Component title)
    {
        super(menu, inventory, title);
        this.imageHeight = 133;
        this.inventoryLabelY = this.imageHeight - 94;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick)
    {
        this.renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY)
    {
        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;
        graphics.blit(HOPPER_TEXTURE, x, y, 0, 0, this.imageWidth, this.imageHeight);
    }
}
