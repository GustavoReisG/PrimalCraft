package grgs.primalcraft.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import grgs.primalcraft.block.entity.ClayBlockEntity;
import grgs.primalcraft.item.CarveGuide;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.Material;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * Renders each clay disk/ring with the matching clay texture slice.
 */
public class ClayBlockRenderer implements BlockEntityRenderer<ClayBlockEntity>
{
    private static final Material CLAY = new Material(
            TextureAtlas.LOCATION_BLOCKS,
            new ResourceLocation("minecraft", "block/clay"));

    public ClayBlockRenderer(BlockEntityRendererProvider.Context context)
    {
    }

    @Override
    public void render(ClayBlockEntity entity, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight, int packedOverlay)
    {
        TextureAtlasSprite sprite = CLAY.sprite();
        VertexConsumer consumer = buffer.getBuffer(RenderType.solid());
        poseStack.pushPose();
        Matrix4f pose = poseStack.last().pose();
        Matrix3f normal = poseStack.last().normal();

        for (int layer = 0; layer < ClayBlockEntity.LAYERS; layer++)
        {
            if (!entity.hasClay(layer))
            {
                continue;
            }
            int size = entity.getSize(layer);
            int hole = entity.getHole(layer);
            int inset = (ClayBlockEntity.MAX_SIZE - size) / 2;
            float y0 = layer / 16.0f;
            float y1 = (layer + 1) / 16.0f;
            putRing(consumer, pose, normal, inset, layer, size, hole, y0, y1, sprite, packedLight);
        }

        if (CarveGuideRenderer.holdingChisel())
        {
            CarveGuide.getSelected(CarveGuideRenderer.heldChisel(), CarveGuide.Kind.CLAY).ifPresent(guide -> {
                if (guide.clayOuterTopToBottom() != null)
                {
                    CarveGuideRenderer.renderClayGuide(guide.clayOuterTopToBottom(), poseStack, buffer, packedLight);
                }
            });
        }
        poseStack.popPose();
    }

    private static void putRing(VertexConsumer consumer, Matrix4f pose, Matrix3f normal,
                                int inset, int layer, int size, int hole,
                                float y0, float y1, TextureAtlasSprite sprite, int light)
    {
        int overlay = OverlayTexture.NO_OVERLAY;
        float x0 = inset / 16.0f;
        float z0 = inset / 16.0f;
        float x1 = (inset + size) / 16.0f;
        float z1 = (inset + size) / 16.0f;

        putOuterWalls(consumer, pose, normal, inset, layer, size, x0, y0, z0, x1, y1, z1, sprite, light, overlay);

        if (hole <= 0)
        {
            putHorizontalQuad(consumer, pose, normal,
                    x0, z0, x1, z1, y1, true,
                    inset, inset, inset + size, inset + size, sprite, light, overlay);
            putHorizontalQuad(consumer, pose, normal,
                    x0, z0, x1, z1, y0, false,
                    inset, inset, inset + size, inset + size, sprite, light, overlay);
            return;
        }

        int holeInset = (ClayBlockEntity.MAX_SIZE - hole) / 2;
        float hx0 = holeInset / 16.0f;
        float hz0 = holeInset / 16.0f;
        float hx1 = (holeInset + hole) / 16.0f;
        float hz1 = (holeInset + hole) / 16.0f;

        // Top / bottom: four strips, UVs match world XZ 1:1 (no stretch).
        putHorizontalFrame(consumer, pose, normal, inset, size, holeInset, hole, y1, true, sprite, light, overlay);
        putHorizontalFrame(consumer, pose, normal, inset, size, holeInset, hole, y0, false, sprite, light, overlay);

        // Inner walls — winding faces the cavity so they are visible from inside.
        float vTop = sprite.getV(ClayBlockEntity.LAYERS - 1 - layer);
        float vBot = sprite.getV(ClayBlockEntity.LAYERS - layer);
        float u0 = sprite.getU(holeInset);
        float u1 = sprite.getU(holeInset + hole);

        // North rim (z = hz0), normal +Z into hole
        quad(consumer, pose, normal,
                hx0, y0, hz0, hx1, y0, hz0, hx1, y1, hz0, hx0, y1, hz0,
                u0, vBot, u1, vBot, u1, vTop, u0, vTop, 0, 0, 1, light, overlay);
        // South rim (z = hz1), normal -Z into hole
        quad(consumer, pose, normal,
                hx1, y0, hz1, hx0, y0, hz1, hx0, y1, hz1, hx1, y1, hz1,
                u0, vBot, u1, vBot, u1, vTop, u0, vTop, 0, 0, -1, light, overlay);
        // West rim (x = hx0), normal +X into hole
        quad(consumer, pose, normal,
                hx0, y0, hz1, hx0, y0, hz0, hx0, y1, hz0, hx0, y1, hz1,
                u0, vBot, u1, vBot, u1, vTop, u0, vTop, 1, 0, 0, light, overlay);
        // East rim (x = hx1), normal -X into hole
        quad(consumer, pose, normal,
                hx1, y0, hz0, hx1, y0, hz1, hx1, y1, hz1, hx1, y1, hz0,
                u0, vBot, u1, vBot, u1, vTop, u0, vTop, -1, 0, 0, light, overlay);
    }

    private static void putOuterWalls(VertexConsumer consumer, Matrix4f pose, Matrix3f normal,
                                      int inset, int layer, int size,
                                      float x0, float y0, float z0, float x1, float y1, float z1,
                                      TextureAtlasSprite sprite, int light, int overlay)
    {
        int x1px = inset + size;
        float vTop = sprite.getV(ClayBlockEntity.LAYERS - 1 - layer);
        float vBot = sprite.getV(ClayBlockEntity.LAYERS - layer);

        float uN0 = sprite.getU(inset);
        float uN1 = sprite.getU(x1px);
        quad(consumer, pose, normal,
                x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0,
                uN1, vBot, uN0, vBot, uN0, vTop, uN1, vTop, 0, 0, -1, light, overlay);

        float uS0 = sprite.getU(ClayBlockEntity.MAX_SIZE - x1px);
        float uS1 = sprite.getU(ClayBlockEntity.MAX_SIZE - inset);
        quad(consumer, pose, normal,
                x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1,
                uS0, vBot, uS1, vBot, uS1, vTop, uS0, vTop, 0, 0, 1, light, overlay);

        float uW0 = sprite.getU(inset);
        float uW1 = sprite.getU(x1px);
        quad(consumer, pose, normal,
                x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0,
                uW0, vBot, uW1, vBot, uW1, vTop, uW0, vTop, -1, 0, 0, light, overlay);

        float uE0 = sprite.getU(ClayBlockEntity.MAX_SIZE - x1px);
        float uE1 = sprite.getU(ClayBlockEntity.MAX_SIZE - inset);
        quad(consumer, pose, normal,
                x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1,
                uE0, vBot, uE1, vBot, uE1, vTop, uE0, vTop, 1, 0, 0, light, overlay);
    }

    private static void putHorizontalFrame(VertexConsumer consumer, Matrix4f pose, Matrix3f normal,
                                           int inset, int size, int holeInset, int hole,
                                           float y, boolean up, TextureAtlasSprite sprite,
                                           int light, int overlay)
    {
        float x0 = inset / 16.0f;
        float z0 = inset / 16.0f;
        float x1 = (inset + size) / 16.0f;
        float z1 = (inset + size) / 16.0f;
        float hx0 = holeInset / 16.0f;
        float hz0 = holeInset / 16.0f;
        float hx1 = (holeInset + hole) / 16.0f;
        float hz1 = (holeInset + hole) / 16.0f;

        // North strip (full X, z0..hz0)
        putHorizontalQuad(consumer, pose, normal, x0, z0, x1, hz0, y, up,
                inset, inset, inset + size, holeInset, sprite, light, overlay);
        // South strip (full X, hz1..z1)
        putHorizontalQuad(consumer, pose, normal, x0, hz1, x1, z1, y, up,
                inset, holeInset + hole, inset + size, inset + size, sprite, light, overlay);
        // West strip (x0..hx0, hole Z only)
        putHorizontalQuad(consumer, pose, normal, x0, hz0, hx0, hz1, y, up,
                inset, holeInset, holeInset, holeInset + hole, sprite, light, overlay);
        // East strip (hx1..x1, hole Z only)
        putHorizontalQuad(consumer, pose, normal, hx1, hz0, x1, hz1, y, up,
                holeInset + hole, holeInset, inset + size, holeInset + hole, sprite, light, overlay);
    }

    /**
     * Horizontal face with X→U and Z→V mapped 1:1 to texture pixels (no stretch).
     */
    private static void putHorizontalQuad(VertexConsumer consumer, Matrix4f pose, Matrix3f normal,
                                          float x0, float z0, float x1, float z1, float y, boolean up,
                                          int u0px, int v0px, int u1px, int v1px,
                                          TextureAtlasSprite sprite, int light, int overlay)
    {
        if (x1 <= x0 || z1 <= z0)
        {
            return;
        }
        float u0 = sprite.getU(u0px);
        float u1 = sprite.getU(u1px);
        float v0 = sprite.getV(v0px);
        float v1 = sprite.getV(v1px);
        float ny = up ? 1 : -1;
        if (up)
        {
            // (x0,z0)->(u0,v0), (x0,z1)->(u0,v1), (x1,z1)->(u1,v1), (x1,z0)->(u1,v0)
            quad(consumer, pose, normal,
                    x0, y, z0, x0, y, z1, x1, y, z1, x1, y, z0,
                    u0, v0, u0, v1, u1, v1, u1, v0, 0, ny, 0, light, overlay);
        }
        else
        {
            // (x0,z0)->(u0,v0), (x1,z0)->(u1,v0), (x1,z1)->(u1,v1), (x0,z1)->(u0,v1)
            quad(consumer, pose, normal,
                    x0, y, z0, x1, y, z0, x1, y, z1, x0, y, z1,
                    u0, v0, u1, v0, u1, v1, u0, v1, 0, ny, 0, light, overlay);
        }
    }

    private static void quad(VertexConsumer consumer, Matrix4f pose, Matrix3f normal,
                             float x0, float y0, float z0, float x1, float y1, float z1,
                             float x2, float y2, float z2, float x3, float y3, float z3,
                             float u0, float v0, float u1, float v1, float u2, float v2, float u3, float v3,
                             float nx, float ny, float nz, int light, int overlay)
    {
        vert(consumer, pose, normal, x0, y0, z0, u0, v0, light, overlay, nx, ny, nz);
        vert(consumer, pose, normal, x1, y1, z1, u1, v1, light, overlay, nx, ny, nz);
        vert(consumer, pose, normal, x2, y2, z2, u2, v2, light, overlay, nx, ny, nz);
        vert(consumer, pose, normal, x3, y3, z3, u3, v3, light, overlay, nx, ny, nz);
    }

    private static void vert(VertexConsumer consumer, Matrix4f pose, Matrix3f normal,
                             float x, float y, float z, float u, float v,
                             int light, int overlay, float nx, float ny, float nz)
    {
        consumer.vertex(pose, x, y, z).color(255, 255, 255, 255).uv(u, v)
                .overlayCoords(overlay).uv2(light).normal(normal, nx, ny, nz).endVertex();
    }
}
