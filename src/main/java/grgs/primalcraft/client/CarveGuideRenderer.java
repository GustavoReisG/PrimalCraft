package grgs.primalcraft.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import grgs.primalcraft.block.FlintShardBlock;
import grgs.primalcraft.block.entity.ClayBlockEntity;
import grgs.primalcraft.item.CarveGuide;
import grgs.primalcraft.knapping.PixelGrid;
import grgs.primalcraft.pottery.ClayPatterns;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * Translucent gray ghost of the selected chisel carving guide (gabarito).
 */
public final class CarveGuideRenderer
{
    private static final Material WHITE = new Material(
            TextureAtlas.LOCATION_BLOCKS,
            new ResourceLocation("minecraft", "block/white_concrete"));

    private static final int GRAY_R = 160;
    private static final int GRAY_G = 160;
    private static final int GRAY_B = 170;
    private static final int GRAY_A = 120;

    private CarveGuideRenderer()
    {
    }

    public static boolean holdingChisel()
    {
        Player player = Minecraft.getInstance().player;
        return player != null && CarveGuide.isChisel(player.getMainHandItem());
    }

    public static ItemStack heldChisel()
    {
        Player player = Minecraft.getInstance().player;
        return player == null ? ItemStack.EMPTY : player.getMainHandItem();
    }

    public static void renderFlintGuide(PixelGrid guide, Direction facing, float yOffset,
                                        PoseStack poseStack, MultiBufferSource buffer, int packedLight)
    {
        if (guide == null)
        {
            return;
        }
        TextureAtlasSprite sprite = WHITE.sprite();
        float u0 = sprite.getU0();
        float u1 = sprite.getU1();
        float v0 = sprite.getV0();
        float v1 = sprite.getV1();
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucentCull(TextureAtlas.LOCATION_BLOCKS));
        poseStack.pushPose();
        Matrix4f pose = poseStack.last().pose();
        Matrix3f normal = poseStack.last().normal();
        float height = 1.0f / 16.0f;
        // Slight lift so the ghost sits on top of existing pixels.
        float lift = 0.002f;

        for (int row = 0; row < PixelGrid.SIZE; row++)
        {
            for (int col = 0; col < PixelGrid.SIZE; col++)
            {
                if (!guide.get(col, row))
                {
                    continue;
                }
                float[] w = FlintShardBlock.localCellToWorld(facing, col, row);
                float x0 = w[0];
                float x1 = w[1];
                float z0 = w[2];
                float z1 = w[3];
                float y0 = yOffset + lift;
                float y1 = yOffset + height + lift;
                quad(consumer, pose, normal, x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0,
                        u0, v0, u1, v1, packedLight, 0, 1, 0);
                quad(consumer, pose, normal, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1,
                        u0, v0, u1, v1, packedLight, 0, -1, 0);
            }
        }
        poseStack.popPose();
    }

    public static void renderClayGuide(int[] outerTopToBottom, PoseStack poseStack,
                                       MultiBufferSource buffer, int packedLight)
    {
        if (outerTopToBottom == null)
        {
            return;
        }
        TextureAtlasSprite sprite = WHITE.sprite();
        float u0 = sprite.getU0();
        float u1 = sprite.getU1();
        float v0 = sprite.getV0();
        float v1 = sprite.getV1();
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucentCull(TextureAtlas.LOCATION_BLOCKS));
        poseStack.pushPose();
        Matrix4f pose = poseStack.last().pose();
        Matrix3f normal = poseStack.last().normal();
        float lift = 0.002f;

        for (int layer = 0; layer < ClayBlockEntity.LAYERS; layer++)
        {
            int size = ClayPatterns.outerForLayer(outerTopToBottom, layer);
            int hole = ClayPatterns.holeForLayer(outerTopToBottom, layer);
            if (size <= 0 || hole >= size)
            {
                continue;
            }
            int inset = (ClayBlockEntity.MAX_SIZE - size) / 2;
            float y0 = layer / 16.0f + lift;
            float y1 = (layer + 1) / 16.0f + lift;
            float x0 = inset / 16.0f;
            float z0 = inset / 16.0f;
            float x1 = (inset + size) / 16.0f;
            float z1 = (inset + size) / 16.0f;

            if (hole <= 0)
            {
                quad(consumer, pose, normal, x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0,
                        u0, v0, u1, v1, packedLight, 0, 1, 0);
                continue;
            }
            int holeInset = (ClayBlockEntity.MAX_SIZE - hole) / 2;
            float hx0 = holeInset / 16.0f;
            float hz0 = holeInset / 16.0f;
            float hx1 = (holeInset + hole) / 16.0f;
            float hz1 = (holeInset + hole) / 16.0f;
            // Top frame strips.
            quad(consumer, pose, normal, x0, y1, z0, x0, y1, hz0, x1, y1, hz0, x1, y1, z0,
                    u0, v0, u1, v1, packedLight, 0, 1, 0);
            quad(consumer, pose, normal, x0, y1, hz1, x0, y1, z1, x1, y1, z1, x1, y1, hz1,
                    u0, v0, u1, v1, packedLight, 0, 1, 0);
            quad(consumer, pose, normal, x0, y1, hz0, x0, y1, hz1, hx0, y1, hz1, hx0, y1, hz0,
                    u0, v0, u1, v1, packedLight, 0, 1, 0);
            quad(consumer, pose, normal, hx1, y1, hz0, hx1, y1, hz1, x1, y1, hz1, x1, y1, hz0,
                    u0, v0, u1, v1, packedLight, 0, 1, 0);
        }
        poseStack.popPose();
    }

    private static void quad(VertexConsumer consumer, Matrix4f pose, Matrix3f normal,
                             float x0, float y0, float z0, float x1, float y1, float z1,
                             float x2, float y2, float z2, float x3, float y3, float z3,
                             float u0, float v0, float u1, float v1, int light,
                             float nx, float ny, float nz)
    {
        int overlay = OverlayTexture.NO_OVERLAY;
        vert(consumer, pose, normal, x0, y0, z0, u0, v0, light, overlay, nx, ny, nz);
        vert(consumer, pose, normal, x1, y1, z1, u1, v0, light, overlay, nx, ny, nz);
        vert(consumer, pose, normal, x2, y2, z2, u1, v1, light, overlay, nx, ny, nz);
        vert(consumer, pose, normal, x3, y3, z3, u0, v1, light, overlay, nx, ny, nz);
    }

    private static void vert(VertexConsumer consumer, Matrix4f pose, Matrix3f normal,
                             float x, float y, float z, float u, float v,
                             int light, int overlay, float nx, float ny, float nz)
    {
        consumer.vertex(pose, x, y, z)
                .color(GRAY_R, GRAY_G, GRAY_B, GRAY_A)
                .uv(u, v)
                .overlayCoords(overlay)
                .uv2(light)
                .normal(normal, nx, ny, nz)
                .endVertex();
    }
}
