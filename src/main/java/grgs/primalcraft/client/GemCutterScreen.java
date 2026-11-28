package grgs.primalcraft.client;

import grgs.primalcraft.block.GemCutterRecipes;
import grgs.primalcraft.inventory.GemCutterMenu;
import grgs.primalcraft.network.ModNetwork;
import grgs.primalcraft.network.SelectGemCutterRecipePacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * Mirrors vanilla {@code StonecutterScreen}: 4×3 recipe grid (16×18 cells),
 * scrollbar at x=119, button sprites at v=166/184/202.
 */
public class GemCutterScreen extends AbstractContainerScreen<GemCutterMenu>
{
    private static final ResourceLocation TEXTURE =
            new ResourceLocation("textures/gui/container/stonecutter.png");

    private static final int RECIPES_X = 52;
    private static final int RECIPES_Y = 15;
    private static final int RECIPE_COLS = 4;
    private static final int RECIPE_ROWS = 3;
    /** Vanilla stonecutter button size — width 16, height 18 (not square). */
    private static final int RECIPE_BTN_W = 16;
    private static final int RECIPE_BTN_H = 18;
    private static final int SCROLLER_X = 119;
    private static final int SCROLLER_Y = 15;
    private static final int SCROLLER_W = 12;
    private static final int SCROLLER_H = 15;
    private static final int SCROLLER_AREA_H = 54;

    private float scrollOffs;
    private boolean scrolling;
    private int startIndex;

    public GemCutterScreen(GemCutterMenu menu, Inventory inventory, Component title)
    {
        super(menu, inventory, title);
        this.titleLabelY--;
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
        int x = this.leftPos;
        int y = this.topPos;
        graphics.blit(TEXTURE, x, y, 0, 0, this.imageWidth, this.imageHeight);

        int maxScroll = maxScroll(this.menu.recipes().size());
        int scrollV = maxScroll > 0 ? 0 : 12;
        graphics.blit(TEXTURE, x + SCROLLER_X, y + SCROLLER_Y + (int) (41.0f * this.scrollOffs),
                176 + scrollV, 0, SCROLLER_W, SCROLLER_H);

        renderRecipes(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderTooltip(GuiGraphics graphics, int mouseX, int mouseY)
    {
        super.renderTooltip(graphics, mouseX, mouseY);
        List<GemCutterRecipes.Recipe> recipes = this.menu.recipes();
        int index = recipeAt(mouseX, mouseY);
        if (index >= 0 && index < recipes.size())
        {
            graphics.renderTooltip(this.font, recipes.get(index).resultStack(), mouseX, mouseY);
        }
    }

    private void renderRecipes(GuiGraphics graphics, int mouseX, int mouseY)
    {
        List<GemCutterRecipes.Recipe> recipes = this.menu.recipes();
        int selected = this.menu.selectedIndex();
        int shown = RECIPE_COLS * RECIPE_ROWS;
        for (int i = this.startIndex; i < recipes.size() && i - this.startIndex < shown; i++)
        {
            int slot = i - this.startIndex;
            int col = slot % RECIPE_COLS;
            int row = slot / RECIPE_COLS;
            int bx = this.leftPos + RECIPES_X + col * RECIPE_BTN_W;
            int by = this.topPos + RECIPES_Y + row * RECIPE_BTN_H;

            // Vanilla sprites: idle=166, selected=184, hover=202 (each 18px tall).
            int v = 166;
            if (i == selected)
            {
                v = 184;
            }
            else if (mouseX >= bx && mouseY >= by && mouseX < bx + RECIPE_BTN_W && mouseY < by + RECIPE_BTN_H)
            {
                v = 202;
            }
            graphics.blit(TEXTURE, bx, by, 0, v, RECIPE_BTN_W, RECIPE_BTN_H);

            ItemStack stack = recipes.get(i).resultStack();
            // Item sits 1px down inside the 18px-tall button, centered in X.
            graphics.renderItem(stack, bx, by + 1);
            graphics.renderItemDecorations(this.font, stack, bx, by + 1);
        }
    }

    private int recipeAt(double mouseX, double mouseY)
    {
        int localX = (int) mouseX - this.leftPos - RECIPES_X;
        int localY = (int) mouseY - this.topPos - RECIPES_Y;
        if (localX < 0 || localY < 0 || localX >= RECIPE_COLS * RECIPE_BTN_W
                || localY >= RECIPE_ROWS * RECIPE_BTN_H)
        {
            return -1;
        }
        int col = localX / RECIPE_BTN_W;
        int row = localY / RECIPE_BTN_H;
        return this.startIndex + col + row * RECIPE_COLS;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button)
    {
        this.scrolling = false;
        int index = recipeAt(mouseX, mouseY);
        List<GemCutterRecipes.Recipe> recipes = this.menu.recipes();
        if (index >= 0 && index < recipes.size())
        {
            Minecraft.getInstance().getSoundManager()
                    .play(SimpleSoundInstance.forUI(SoundEvents.UI_STONECUTTER_SELECT_RECIPE, 1.0f));
            ModNetwork.CHANNEL.sendToServer(new SelectGemCutterRecipePacket(index));
            return true;
        }
        int scrollX = this.leftPos + SCROLLER_X;
        int scrollY = this.topPos + 9;
        if (mouseX >= scrollX && mouseX < scrollX + SCROLLER_W
                && mouseY >= scrollY && mouseY < scrollY + SCROLLER_AREA_H)
        {
            this.scrolling = true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY)
    {
        int maxScroll = maxScroll(this.menu.recipes().size());
        if (this.scrolling && maxScroll > 0)
        {
            int top = this.topPos + RECIPES_Y;
            int bottom = top + SCROLLER_AREA_H;
            this.scrollOffs = ((float) mouseY - top - 7.5f) / (bottom - top - 15.0f);
            this.scrollOffs = Mth.clamp(this.scrollOffs, 0.0f, 1.0f);
            this.startIndex = (int) (this.scrollOffs * maxScroll + 0.5f) * RECIPE_COLS;
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta)
    {
        int maxScroll = maxScroll(this.menu.recipes().size());
        if (maxScroll > 0)
        {
            float step = 1.0f / maxScroll;
            this.scrollOffs = Mth.clamp(this.scrollOffs - (float) delta * step, 0.0f, 1.0f);
            this.startIndex = (int) (this.scrollOffs * maxScroll + 0.5f) * RECIPE_COLS;
        }
        return true;
    }

    private static int maxScroll(int recipeCount)
    {
        return Math.max(0, (recipeCount + RECIPE_COLS - 1) / RECIPE_COLS - RECIPE_ROWS);
    }
}
