package grgs.primalcraft.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import grgs.primalcraft.PrimalCraft;
import grgs.primalcraft.block.SmelterBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderHighlightEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * One selection line for the whole smelter, drawn from the model contour.
 * The vanilla line is per block and cuts the shape into cell boxes.
 */
@Mod.EventBusSubscriber(modid = PrimalCraft.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class SmelterHighlight
{
    private SmelterHighlight()
    {
    }

    @SubscribeEvent
    public static void onBlockHighlight(RenderHighlightEvent.Block event)
    {
        Level level = Minecraft.getInstance().level;
        if (level == null)
        {
            return;
        }

        BlockHitResult hit = event.getTarget();
        BlockPos pos = hit.getBlockPos();
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof SmelterBlock))
        {
            return;
        }

        event.setCanceled(true);
        BlockPos master = SmelterBlock.getMasterPos(pos, state);
        BlockState masterState = level.getBlockState(master);
        if (!masterState.is(state.getBlock()))
        {
            return;
        }

        Vec3 camera = event.getCamera().getPosition();
        renderShape(
                event.getPoseStack(),
                event.getMultiBufferSource().getBuffer(RenderType.lines()),
                SmelterBlock.outlineShape(masterState.getValue(SmelterBlock.FACING)),
                master.getX() - camera.x,
                master.getY() - camera.y,
                master.getZ() - camera.z);
    }

    /** Same line draw as the vanilla block outline. That method is private in 1.20.1. */
    private static void renderShape(PoseStack pose, VertexConsumer consumer, VoxelShape shape,
                                    double offsetX, double offsetY, double offsetZ)
    {
        PoseStack.Pose last = pose.last();
        shape.forAllEdges((x1, y1, z1, x2, y2, z2) -> {
            float dx = (float) (x2 - x1);
            float dy = (float) (y2 - y1);
            float dz = (float) (z2 - z1);
            float length = Mth.sqrt(dx * dx + dy * dy + dz * dz);
            dx /= length;
            dy /= length;
            dz /= length;
            consumer.vertex(last.pose(), (float) (x1 + offsetX), (float) (y1 + offsetY), (float) (z1 + offsetZ))
                    .color(0.0F, 0.0F, 0.0F, 0.4F)
                    .normal(last.normal(), dx, dy, dz)
                    .endVertex();
            consumer.vertex(last.pose(), (float) (x2 + offsetX), (float) (y2 + offsetY), (float) (z2 + offsetZ))
                    .color(0.0F, 0.0F, 0.0F, 0.4F)
                    .normal(last.normal(), dx, dy, dz)
                    .endVertex();
        });
    }
}
