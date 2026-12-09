package grgs.primalcraft.client;

import grgs.primalcraft.PrimalCraft;
import grgs.primalcraft.item.ShieldGuard;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Replaces the XP bar with a blue integrity bar (same icons texture / layout) while relevant.
 */
@Mod.EventBusSubscriber(modid = PrimalCraft.MODID, value = Dist.CLIENT)
public final class ShieldIntegrityHud
{
    private static final ResourceLocation GUI_ICONS = new ResourceLocation("textures/gui/icons.png");

    private ShieldIntegrityHud()
    {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onRenderXp(RenderGuiOverlayEvent.Pre event)
    {
        if (event.getOverlay() != VanillaGuiOverlay.EXPERIENCE_BAR.type())
        {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.options.hideGui || !ShieldGuard.shouldShowHud(player))
        {
            return;
        }
        if (player.isSpectator() || player.isCreative())
        {
            // Creative has no XP bar normally; still show integrity when using a shield.
            if (!player.isUsingItem() || !ShieldGuard.isGuardedShield(player.getUseItem()))
            {
                return;
            }
        }

        event.setCanceled(true);
        renderBlueBar(event.getGuiGraphics(), event.getWindow().getGuiScaledWidth(),
                event.getWindow().getGuiScaledHeight(), ShieldGuard.hudRatio(player));
    }

    private static void renderBlueBar(GuiGraphics graphics, int screenWidth, int screenHeight, float ratio)
    {
        int x = screenWidth / 2 - 91;
        int y = screenHeight - 32 + 3;
        int fill = Math.round(182.0f * Math.max(0.0f, Math.min(1.0f, ratio)));

        // Background empty bar (same UVs as vanilla XP)
        graphics.blit(GUI_ICONS, x, y, 0, 64, 182, 5);
        if (fill <= 0)
        {
            return;
        }
        // Tint the fill blue while drawing the XP fill strip
        float r = ((ShieldGuard.HUD_COLOR >> 16) & 0xFF) / 255.0f;
        float g = ((ShieldGuard.HUD_COLOR >> 8) & 0xFF) / 255.0f;
        float b = (ShieldGuard.HUD_COLOR & 0xFF) / 255.0f;
        graphics.setColor(r, g, b, 1.0f);
        graphics.blit(GUI_ICONS, x, y, 0, 69, fill, 5);
        graphics.setColor(1.0f, 1.0f, 1.0f, 1.0f);
    }
}
