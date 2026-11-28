package grgs.primalcraft.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import grgs.primalcraft.PrimalCraft;
import grgs.primalcraft.block.ClayBlock;
import grgs.primalcraft.block.ModBlocks;
import grgs.primalcraft.block.entity.ClayBlockEntity;
import grgs.primalcraft.item.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderHighlightEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Tight dark-gray outline of the clay layer under the stick cursor.
 * Stand: outer disk. Sneak: centered hole that will be carved.
 */
@Mod.EventBusSubscriber(modid = PrimalCraft.MODID, value = Dist.CLIENT)
public final class ClayLayerOverlay
{
    private ClayLayerOverlay()
    {
    }

    @SubscribeEvent
    public static void onHighlight(RenderHighlightEvent.Block event)
    {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        Level level = mc.level;
        if (player == null || level == null)
        {
            return;
        }
        ItemStack held = player.getMainHandItem();
        if (!held.is(ModItems.SMALL_STICK.get()))
        {
            return;
        }
        HitResult hit = event.getTarget();
        if (!(hit instanceof BlockHitResult blockHit) || blockHit.getType() != HitResult.Type.BLOCK)
        {
            return;
        }
        BlockPos pos = blockHit.getBlockPos();
        if (!level.getBlockState(pos).is(ModBlocks.CLAY_BLOCK.get()))
        {
            return;
        }
        if (!ClayBlock.isOnPottersBench(level, pos))
        {
            return;
        }
        if (!(level.getBlockEntity(pos) instanceof ClayBlockEntity clay))
        {
            return;
        }
        Integer layer = ClayBlock.hitToLayer(pos, blockHit.getLocation(), clay);
        if (layer == null || !clay.hasClay(layer))
        {
            return;
        }

        event.setCanceled(true);
        PoseStack poseStack = event.getPoseStack();
        MultiBufferSource buffer = event.getMultiBufferSource();
        Vec3 cam = event.getCamera().getPosition();
        VertexConsumer lines = buffer.getBuffer(RenderType.lines());
        PoseStack.Pose pose = poseStack.last();

        // Dark gray, only +0.1 px past the disk edge.
        final float r = 0.22f;
        final float g = 0.22f;
        final float b = 0.22f;
        final float a = 0.95f;
        final double expand = 0.1D / 16.0D;

        if (player.isShiftKeyDown())
        {
            int nextHole = Math.min(clay.getSize(layer), clay.getHole(layer) + 2);
            if (nextHole <= 0)
            {
                nextHole = 2;
            }
            if (nextHole >= clay.getSize(layer))
            {
                nextHole = clay.getSize(layer);
            }
            int holeInset = (ClayBlockEntity.MAX_SIZE - nextHole) / 2;
            drawLayerBox(pose, lines, pos, cam, holeInset, nextHole, layer, expand, r, g, b, a);
        }
        else
        {
            int size = clay.getSize(layer);
            int inset = (ClayBlockEntity.MAX_SIZE - size) / 2;
            drawLayerBox(pose, lines, pos, cam, inset, size, layer, expand, r, g, b, a);
        }
    }

    private static void drawLayerBox(PoseStack.Pose pose, VertexConsumer consumer,
                                     BlockPos pos, Vec3 cam, int inset, int size, int layer,
                                     double expand, float r, float g, float b, float a)
    {
        double x0 = pos.getX() + inset / 16.0D - expand - cam.x;
        double y0 = pos.getY() + layer / 16.0D - expand - cam.y;
        double z0 = pos.getZ() + inset / 16.0D - expand - cam.z;
        double x1 = pos.getX() + (inset + size) / 16.0D + expand - cam.x;
        double y1 = pos.getY() + (layer + 1) / 16.0D + expand - cam.y;
        double z1 = pos.getZ() + (inset + size) / 16.0D + expand - cam.z;
        drawBox(pose, consumer, x0, y0, z0, x1, y1, z1, r, g, b, a);
    }

    private static void drawBox(PoseStack.Pose pose, VertexConsumer consumer,
                                double x0, double y0, double z0, double x1, double y1, double z1,
                                float r, float g, float b, float a)
    {
        line(pose, consumer, x0, y0, z0, x1, y0, z0, r, g, b, a);
        line(pose, consumer, x1, y0, z0, x1, y0, z1, r, g, b, a);
        line(pose, consumer, x1, y0, z1, x0, y0, z1, r, g, b, a);
        line(pose, consumer, x0, y0, z1, x0, y0, z0, r, g, b, a);

        line(pose, consumer, x0, y1, z0, x1, y1, z0, r, g, b, a);
        line(pose, consumer, x1, y1, z0, x1, y1, z1, r, g, b, a);
        line(pose, consumer, x1, y1, z1, x0, y1, z1, r, g, b, a);
        line(pose, consumer, x0, y1, z1, x0, y1, z0, r, g, b, a);

        line(pose, consumer, x0, y0, z0, x0, y1, z0, r, g, b, a);
        line(pose, consumer, x1, y0, z0, x1, y1, z0, r, g, b, a);
        line(pose, consumer, x1, y0, z1, x1, y1, z1, r, g, b, a);
        line(pose, consumer, x0, y0, z1, x0, y1, z1, r, g, b, a);
    }

    private static void line(PoseStack.Pose pose, VertexConsumer consumer,
                             double x0, double y0, double z0, double x1, double y1, double z1,
                             float r, float g, float b, float a)
    {
        consumer.vertex(pose.pose(), (float) x0, (float) y0, (float) z0)
                .color(r, g, b, a).normal(pose.normal(), 0, 1, 0).endVertex();
        consumer.vertex(pose.pose(), (float) x1, (float) y1, (float) z1)
                .color(r, g, b, a).normal(pose.normal(), 0, 1, 0).endVertex();
    }
}
