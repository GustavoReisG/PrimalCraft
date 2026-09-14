package grgs.primalcraft.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import grgs.primalcraft.PrimalCraft;
import grgs.primalcraft.block.StoneStationBlock;
import grgs.primalcraft.block.entity.StoneStationBlockEntity;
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
 * Ghost outline of the 4×4×4 cell that will be filled while holding a small stone (not sneaking).
 */
@Mod.EventBusSubscriber(modid = PrimalCraft.MODID, value = Dist.CLIENT)
public final class StoneStationOverlay
{
    private StoneStationOverlay()
    {
    }

    @SubscribeEvent
    public static void onHighlight(RenderHighlightEvent.Block event)
    {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        Level level = mc.level;
        if (player == null || level == null || player.isShiftKeyDown())
        {
            return;
        }
        ItemStack held = player.getMainHandItem();
        if (!held.is(ModItems.SMALL_STONE.get()))
        {
            return;
        }
        HitResult hit = event.getTarget();
        if (!(hit instanceof BlockHitResult blockHit) || blockHit.getType() != HitResult.Type.BLOCK)
        {
            return;
        }

        StoneStationBlock.Placement placement = StoneStationBlock.resolvePlacement(
                level, blockHit.getBlockPos(), blockHit.getDirection(), blockHit.getLocation());
        if (placement == null)
        {
            return;
        }
        if (level.getBlockEntity(placement.pos()) instanceof StoneStationBlockEntity station
                && station.isFilled(placement.cx(), placement.cy(), placement.cz()))
        {
            return;
        }

        event.setCanceled(true);
        PoseStack poseStack = event.getPoseStack();
        MultiBufferSource buffer = event.getMultiBufferSource();
        Vec3 cam = event.getCamera().getPosition();
        BlockPos targetPos = placement.pos();
        int[] cell = {placement.cx(), placement.cy(), placement.cz()};

        final double inset = 0.04D;
        double x0 = targetPos.getX() + cell[0] * 0.25D + inset - cam.x;
        double y0 = targetPos.getY() + cell[1] * 0.25D + inset - cam.y;
        double z0 = targetPos.getZ() + cell[2] * 0.25D + inset - cam.z;
        double x1 = targetPos.getX() + (cell[0] + 1) * 0.25D - inset - cam.x;
        double y1 = targetPos.getY() + (cell[1] + 1) * 0.25D - inset - cam.y;
        double z1 = targetPos.getZ() + (cell[2] + 1) * 0.25D - inset - cam.z;

        VertexConsumer lines = buffer.getBuffer(RenderType.lines());
        PoseStack.Pose pose = poseStack.last();
        drawBox(pose, lines, x0, y0, z0, x1, y1, z1, 0.55f, 0.55f, 0.55f, 0.7f);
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
        float nx = (float) (x1 - x0);
        float ny = (float) (y1 - y0);
        float nz = (float) (z1 - z0);
        consumer.vertex(pose.pose(), (float) x0, (float) y0, (float) z0)
                .color(r, g, b, a).normal(pose.normal(), nx, ny, nz).endVertex();
        consumer.vertex(pose.pose(), (float) x1, (float) y1, (float) z1)
                .color(r, g, b, a).normal(pose.normal(), nx, ny, nz).endVertex();
    }
}
