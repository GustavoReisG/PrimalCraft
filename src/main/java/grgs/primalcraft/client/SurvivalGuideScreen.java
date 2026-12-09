package grgs.primalcraft.client;

import grgs.primalcraft.PrimalCraft;
import grgs.primalcraft.guide.SurvivalGuideContent;
import grgs.primalcraft.guide.SurvivalGuideContent.Page;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.PageButton;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Open book with two facing pages and per-page scroll (9px steps). */
public class SurvivalGuideScreen extends Screen
{
    private static final ResourceLocation BOOK_TEXTURE =
            new ResourceLocation(PrimalCraft.MODID, "textures/gui/survival_guide_book.png");
    private static final int BOOK_W = 280;
    private static final int BOOK_H = 180;
    private static final int LEFT_X = 18;
    private static final int RIGHT_X = 152;
    /** First text row — aligned to ruled lines (rule at 30). */
    private static final int PAGE_Y = 32;
    private static final int PAGE_W = 110;
    private static final int PAGE_BOTTOM = 151;
    private static final int LINE_H = 9;
    /** Guide photos/recipes occupy exactly 4 ruled lines. */
    private static final int PHOTO_H = LINE_H * 4;

    private final List<Page> pages = SurvivalGuideContent.pages();
    private final int[] scrollY;
    private int leftIndex;
    private PageButton forward;
    private PageButton back;

    @Nullable
    private ItemStack hoveredStack;
    private int hoveredX;
    private int hoveredY;

    public SurvivalGuideScreen()
    {
        super(Component.translatable("item.primalcraft.survival_guide"));
        this.scrollY = new int[Math.max(1, pages.size())];
    }

    @Override
    protected void init()
    {
        int left = (this.width - BOOK_W) / 2;
        int top = (this.height - BOOK_H) / 2;
        this.forward = this.addRenderableWidget(new PageButton(left + 230, top + 156, true, b -> turn(1), true));
        this.back = this.addRenderableWidget(new PageButton(left + 26, top + 156, false, b -> turn(-1), true));
        this.addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> this.onClose())
                .bounds(this.width / 2 - 100, top + BOOK_H + 8, 200, 20).build());
        refreshButtons();
    }

    private void turn(int spreads)
    {
        int lastLeft = pages.isEmpty() ? 0 : ((pages.size() - 1) / 2) * 2;
        this.leftIndex = Mth.clamp(leftIndex + spreads * 2, 0, lastLeft);
        refreshButtons();
    }

    private void refreshButtons()
    {
        int lastLeft = pages.isEmpty() ? 0 : ((pages.size() - 1) / 2) * 2;
        if (this.forward != null)
        {
            this.forward.visible = leftIndex < lastLeft;
        }
        if (this.back != null)
        {
            this.back.visible = leftIndex > 0;
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick)
    {
        this.hoveredStack = null;
        this.renderBackground(graphics);
        int left = (this.width - BOOK_W) / 2;
        int top = (this.height - BOOK_H) / 2;

        graphics.blit(BOOK_TEXTURE, left, top, 0, 0, BOOK_W, BOOK_H, BOOK_W, BOOK_H);

        if (!pages.isEmpty())
        {
            renderPageColumn(graphics, left + LEFT_X, top, pages.get(leftIndex), leftIndex, mouseX, mouseY);
            if (leftIndex + 1 < pages.size())
            {
                renderPageColumn(graphics, left + RIGHT_X, top, pages.get(leftIndex + 1), leftIndex + 1, mouseX, mouseY);
            }
        }

        super.render(graphics, mouseX, mouseY, partialTick);

        if (this.hoveredStack != null && !this.hoveredStack.isEmpty())
        {
            graphics.renderTooltip(this.font, this.hoveredStack, this.hoveredX, this.hoveredY);
        }
    }

    private void renderPageColumn(GuiGraphics graphics, int x, int top, Page page, int pageNumber,
                                  int mouseX, int mouseY)
    {
        int y = top + PAGE_Y;

        List<FormattedCharSequence> titleLines = this.font.split(Component.translatable(page.titleKey()), PAGE_W);
        int titleDrawn = Math.min(2, titleLines.size());
        for (int i = 0; i < titleDrawn; i++)
        {
            graphics.drawString(this.font, titleLines.get(i), x, y + i * LINE_H, 0x000000, false);
        }
        // Skip one ruled row under the title so body stays on the grid.
        y += titleDrawn * LINE_H + LINE_H;

        int viewTop = y;
        int viewBottom = top + PAGE_BOTTOM;
        int viewH = Math.max(LINE_H, viewBottom - viewTop);

        int contentH = measureContentHeight(page);
        int maxScroll = Math.max(0, contentH - viewH);
        maxScroll = (maxScroll / LINE_H) * LINE_H;
        scrollY[pageNumber] = Mth.clamp(snapScroll(scrollY[pageNumber]), 0, maxScroll);

        graphics.enableScissor(x, viewTop, x + PAGE_W, viewBottom);
        drawPageBody(graphics, x, viewTop - scrollY[pageNumber], page, mouseX, mouseY, viewTop, viewBottom);
        graphics.disableScissor();

        if (maxScroll > 0)
        {
            drawScrollbar(graphics, x + PAGE_W - 3, viewTop, viewBottom, scrollY[pageNumber], maxScroll);
        }

        String num = Integer.toString(pageNumber + 1);
        graphics.drawString(this.font, num, x + (PAGE_W - this.font.width(num)) / 2, top + 156, 0x3A2A18, false);
    }

    private static int snapScroll(int value)
    {
        if (value <= 0)
        {
            return 0;
        }
        return (value / LINE_H) * LINE_H;
    }

    private int measureContentHeight(Page page)
    {
        int h = 0;
        if (!page.iconsBelow())
        {
            h += iconBlockHeight(page.icons());
        }
        if (page.photoSlot())
        {
            h += PHOTO_H + LINE_H;
        }
        else if (page.image() != null)
        {
            h += 54 + LINE_H;
        }
        List<FormattedCharSequence> body = this.font.split(guideBody(page.bodyKey()), PAGE_W);
        h += body.size() * LINE_H;
        if (page.iconsBelow())
        {
            h += LINE_H + iconBlockHeight(page.icons());
        }
        // Extra blank line so the last content row can scroll fully into view.
        h += LINE_H;
        return h;
    }

    private int iconBlockHeight(ItemStack[] icons)
    {
        if (icons == null || icons.length == 0)
        {
            return 0;
        }
        int perRow = Math.max(1, PAGE_W / 20);
        int rows = (icons.length + perRow - 1) / perRow;
        // Keep icon rows on the 9px grid (18 = 2 lines).
        return rows * 18;
    }

    private void drawPageBody(GuiGraphics graphics, int x, int y, Page page, int mouseX, int mouseY,
                              int viewTop, int viewBottom)
    {
        if (!page.iconsBelow())
        {
            y = drawIcons(graphics, x, y, page.icons(), mouseX, mouseY, viewTop, viewBottom);
        }

        if (page.photoSlot() && page.image() != null)
        {
            int pw = PAGE_W - 4;
            int px = x + 2;
            blitGuideImage(graphics, page.image(), page.imageTexW(), page.imageTexH(),
                    px, y, pw, PHOTO_H);
            y += PHOTO_H + LINE_H;
        }
        else if (page.image() != null)
        {
            int size = 54;
            int ix = x + (PAGE_W - size) / 2;
            int tw = page.imageTexW() > 0 ? page.imageTexW() : 256;
            int th = page.imageTexH() > 0 ? page.imageTexH() : 256;
            blitGuideImage(graphics, page.image(), tw, th, ix, y, size, size);
            y += size + LINE_H;
        }

        List<FormattedCharSequence> body = this.font.split(guideBody(page.bodyKey()), PAGE_W);
        for (int i = 0; i < body.size(); i++)
        {
            graphics.drawString(this.font, body.get(i), x, y + i * LINE_H, 0x000000, false);
        }
        y += body.size() * LINE_H;

        if (page.iconsBelow())
        {
            y += LINE_H;
            drawIcons(graphics, x, y, page.icons(), mouseX, mouseY, viewTop, viewBottom);
        }
    }

    /**
     * Draws a guide photo keeping aspect ratio.
     * Prefers filling the full {@code maxH} (4 lines) when the image is wider than tall.
     */
    private static void blitGuideImage(GuiGraphics graphics, ResourceLocation image,
                                       int texW, int texH, int x, int y, int maxW, int maxH)
    {
        if (texW <= 0 || texH <= 0)
        {
            return;
        }
        // Fit inside maxW×maxH, preferring to use the full 4-line height.
        float scale = maxH / (float) texH;
        int dw = Math.max(1, Math.round(texW * scale));
        int dh = maxH;
        if (dw > maxW)
        {
            scale = maxW / (float) texW;
            dw = maxW;
            dh = Math.max(1, Math.round(texH * scale));
        }
        int dx = x + (maxW - dw) / 2;
        int dy = y + (maxH - dh) / 2;
        graphics.blit(image, dx, dy, dw, dh, 0.0F, 0.0F, texW, texH, texW, texH);
    }

    /** Resolves guide body text, honoring § color codes (green O / red X patterns). */
    private static Component guideBody(String key)
    {
        return parseSectionCodes(I18n.get(key));
    }

    private static Component parseSectionCodes(String raw)
    {
        MutableComponent root = Component.empty();
        Style style = Style.EMPTY;
        StringBuilder buf = new StringBuilder();
        for (int i = 0; i < raw.length(); i++)
        {
            char c = raw.charAt(i);
            if (c == '§' && i + 1 < raw.length())
            {
                flushLiteral(root, buf, style);
                ChatFormatting format = ChatFormatting.getByCode(raw.charAt(++i));
                if (format == null)
                {
                    continue;
                }
                if (format == ChatFormatting.RESET)
                {
                    style = Style.EMPTY;
                }
                else if (format.isColor())
                {
                    style = Style.EMPTY.withColor(format);
                }
                else
                {
                    style = style.applyFormat(format);
                }
            }
            else
            {
                buf.append(c);
            }
        }
        flushLiteral(root, buf, style);
        return root;
    }

    private static void flushLiteral(MutableComponent root, StringBuilder buf, Style style)
    {
        if (buf.isEmpty())
        {
            return;
        }
        root.append(Component.literal(buf.toString()).withStyle(style));
        buf.setLength(0);
    }

    private void drawScrollbar(GuiGraphics graphics, int x, int viewTop, int viewBottom, int scroll, int maxScroll)
    {
        int trackH = viewBottom - viewTop;
        graphics.fill(x, viewTop, x + 2, viewBottom, 0x66402A18);
        int thumbH = Math.max(12, trackH * trackH / (trackH + Math.max(LINE_H, maxScroll)));
        int thumbY = viewTop;
        if (maxScroll > 0)
        {
            thumbY = viewTop + (int) ((trackH - thumbH) * (scroll / (float) maxScroll));
        }
        graphics.fill(x, thumbY, x + 2, thumbY + thumbH, 0xAA6B4A28);
    }

    private int drawIcons(GuiGraphics graphics, int x, int y, ItemStack[] icons, int mouseX, int mouseY,
                          int viewTop, int viewBottom)
    {
        if (icons == null || icons.length == 0)
        {
            return y;
        }
        final int slot = 20;
        int perRow = Math.max(1, PAGE_W / slot);
        int rows = (icons.length + perRow - 1) / perRow;
        for (int row = 0; row < rows; row++)
        {
            int start = row * perRow;
            int count = Math.min(perRow, icons.length - start);
            int rowW = count * 16 + (count - 1) * 4;
            int ix = x + Math.max(0, (PAGE_W - rowW) / 2);
            for (int i = 0; i < count; i++)
            {
                ItemStack stack = icons[start + i];
                if (!stack.isEmpty())
                {
                    drawItem(graphics, ix, y, stack, mouseX, mouseY, viewTop, viewBottom);
                }
                ix += slot;
            }
            y += 18;
        }
        return y;
    }

    private void drawItem(GuiGraphics graphics, int x, int y, ItemStack stack, int mouseX, int mouseY,
                          int viewTop, int viewBottom)
    {
        graphics.renderItem(stack, x, y);
        graphics.renderItemDecorations(this.font, stack, x, y);
        if (mouseX >= x && mouseX < x + 16 && mouseY >= y && mouseY < y + 16
                && mouseY >= viewTop && mouseY < viewBottom)
        {
            this.hoveredStack = stack;
            this.hoveredX = mouseX;
            this.hoveredY = mouseY;
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta)
    {
        int left = (this.width - BOOK_W) / 2;
        int top = (this.height - BOOK_H) / 2;
        int page = pageAt(mouseX, mouseY, left, top);
        if (page >= 0 && page < pages.size())
        {
            Page p = pages.get(page);
            int titleRows = Math.min(2, this.font.split(Component.translatable(p.titleKey()), PAGE_W).size());
            int viewTop = top + PAGE_Y + titleRows * LINE_H + LINE_H;
            int viewH = Math.max(LINE_H, top + PAGE_BOTTOM - viewTop);
            int maxScroll = Math.max(0, measureContentHeight(p) - viewH);
            maxScroll = (maxScroll / LINE_H) * LINE_H;
            if (maxScroll > 0)
            {
                // Always ±9px so text stays locked to ruled lines.
                int next = scrollY[page] - (int) Math.signum(delta) * LINE_H;
                scrollY[page] = Mth.clamp(snapScroll(next), 0, maxScroll);
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, delta);
    }

    private int pageAt(double mouseX, double mouseY, int left, int top)
    {
        if (mouseY < top + PAGE_Y || mouseY > top + PAGE_BOTTOM)
        {
            return -1;
        }
        if (mouseX >= left + LEFT_X && mouseX < left + LEFT_X + PAGE_W)
        {
            return leftIndex;
        }
        if (leftIndex + 1 < pages.size()
                && mouseX >= left + RIGHT_X && mouseX < left + RIGHT_X + PAGE_W)
        {
            return leftIndex + 1;
        }
        return -1;
    }

    @Override
    public boolean isPauseScreen()
    {
        return false;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers)
    {
        if (super.keyPressed(keyCode, scanCode, modifiers))
        {
            return true;
        }
        if (keyCode == 266 || keyCode == 263 || keyCode == 65)
        {
            turn(-1);
            return true;
        }
        if (keyCode == 267 || keyCode == 262 || keyCode == 68)
        {
            turn(1);
            return true;
        }
        return false;
    }
}
