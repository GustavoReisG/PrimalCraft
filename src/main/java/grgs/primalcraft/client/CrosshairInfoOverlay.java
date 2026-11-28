package grgs.primalcraft.client;

import grgs.primalcraft.PrimalCraft;
import grgs.primalcraft.block.ClayBlock;
import grgs.primalcraft.block.ModBlocks;
import grgs.primalcraft.block.entity.ClayBlockEntity;
import grgs.primalcraft.block.entity.FiredClayJarBlockEntity;
import grgs.primalcraft.item.CarveGuide;
import grgs.primalcraft.pottery.JarMetal;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Top-center HUD (below Jade): fired-jar ore/molten, and hovered pottery LVL/HOLE.
 */
@Mod.EventBusSubscriber(modid = PrimalCraft.MODID, value = Dist.CLIENT)
public final class CrosshairInfoOverlay
{
    private static final int GREEN = 0xFF55FF55;
    private static final int WHITE = 0xFFFFFFFF;
    /** ~20% smaller than default item/text size. */
    private static final float SCALE = 0.8f;
    private static final int LINE_GAP = 16;
    /** Flush with the top of the screen (centered). */
    private static final int TOP_OFFSET = 4;

    private CrosshairInfoOverlay()
    {
    }

    @SubscribeEvent
    public static void onRenderOverlay(RenderGuiOverlayEvent.Post event)
    {
        if (event.getOverlay() != VanillaGuiOverlay.CROSSHAIR.type())
        {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        Level level = mc.level;
        if (player == null || level == null || mc.options.hideGui)
        {
            return;
        }
        HitResult hit = mc.hitResult;
        if (!(hit instanceof BlockHitResult blockHit) || blockHit.getType() != HitResult.Type.BLOCK)
        {
            return;
        }
        BlockPos pos = blockHit.getBlockPos();
        BlockEntity be = level.getBlockEntity(pos);
        GuiGraphics graphics = event.getGuiGraphics();
        int cx = event.getWindow().getGuiScaledWidth() / 2;
        int topY = TOP_OFFSET;

        if (be instanceof FiredClayJarBlockEntity jar && !jar.isEmpty() && jar.getMetal() != null)
        {
            renderScaled(graphics, cx, topY, () -> renderJarContents(graphics, jar));
            return;
        }

        if (level.getBlockState(pos).is(ModBlocks.CLAY_BLOCK.get())
                && ClayBlock.isOnPottersBench(level, pos)
                && CarveGuide.isChisel(player.getMainHandItem())
                && be instanceof ClayBlockEntity clay)
        {
            Integer layer = ClayBlock.hitToLayer(pos, blockHit.getLocation(), clay);
            if (layer != null)
            {
                int layerIndex = layer;
                ItemStack chisel = player.getMainHandItem();
                renderScaled(graphics, cx, topY, () -> {
                    CarveGuide.getSelected(chisel, CarveGuide.Kind.CLAY).ifPresent(guide -> {
                        var font = Minecraft.getInstance().font;
                        String name = guide.name().getString();
                        graphics.drawString(font, name, -font.width(name) / 2, -14, WHITE, true);
                    });
                    renderPotteryLayer(graphics, clay, layerIndex);
                });
            }
        }
    }

    private static void renderScaled(GuiGraphics graphics, int cx, int topY, Runnable draw)
    {
        var pose = graphics.pose();
        pose.pushPose();
        pose.translate(cx, topY, 0);
        pose.scale(SCALE, SCALE, 1f);
        draw.run();
        pose.popPose();
    }

    private static void renderJarContents(GuiGraphics graphics, FiredClayJarBlockEntity jar)
    {
        JarMetal metal = jar.getMetal();
        if (metal == null)
        {
            return;
        }
        int cap = jar.getCapacityMb();
        drawIconLine(graphics, 0, 0, new ItemStack(metal.oreBlock().asItem()), jar.getOreMb() + "/" + cap);
        drawIconLine(graphics, 0, LINE_GAP, new ItemStack(metal.metalBlock().asItem()),
                jar.getMoltenMb() + "/" + cap);
    }

    private static void drawIconLine(GuiGraphics graphics, int cx, int y, ItemStack icon, String text)
    {
        int textWidth = Minecraft.getInstance().font.width(text);
        int totalWidth = 16 + 4 + textWidth;
        int x0 = cx - totalWidth / 2;
        graphics.renderItem(icon, x0, y);
        graphics.drawString(Minecraft.getInstance().font, text, x0 + 20, y + 4, WHITE, true);
    }

    private static void renderPotteryLayer(GuiGraphics graphics, ClayBlockEntity clay, int layerIndex)
    {
        int display = layerIndex + 1;
        String lvlLine = "LVL" + display + " = " + clay.getSize(layerIndex);
        String holeLine = "HOLE" + display + " = " + clay.getHole(layerIndex);
        var font = Minecraft.getInstance().font;
        graphics.drawString(font, lvlLine, -font.width(lvlLine) / 2, 0, GREEN, true);
        graphics.drawString(font, holeLine, -font.width(holeLine) / 2, 12, GREEN, true);
    }
}
