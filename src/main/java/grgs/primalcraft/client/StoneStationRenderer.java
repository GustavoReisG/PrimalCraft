package grgs.primalcraft.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import grgs.primalcraft.block.StoneStationGrid;
import grgs.primalcraft.block.entity.StoneStationBlockEntity;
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
 * Filled 4×4×4 cells textured with the matching 4×4 slice of cobblestone.
 */
public class StoneStationRenderer implements BlockEntityRenderer<StoneStationBlockEntity>
{
    private static final Material COBBLE = new Material(
            TextureAtlas.LOCATION_BLOCKS,
            new ResourceLocation("minecraft", "block/cobblestone"));

    public StoneStationRenderer(BlockEntityRendererProvider.Context context)
    {
    }

    @Override
    public void render(StoneStationBlockEntity entity, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight, int packedOverlay)
    {
        TextureAtlasSprite sprite = COBBLE.sprite();
        VertexConsumer consumer = buffer.getBuffer(RenderType.solid());
        poseStack.pushPose();
        Matrix4f pose = poseStack.last().pose();
        Matrix3f normal = poseStack.last().normal();

        float cell = StoneStationGrid.CELL_PX / 16.0f;
        for (int cy = 0; cy < StoneStationGrid.SIZE; cy++)
        {
            for (int cz = 0; cz < StoneStationGrid.SIZE; cz++)
            {
                for (int cx = 0; cx < StoneStationGrid.SIZE; cx++)
                {
                    if (!entity.isFilled(cx, cy, cz))
                    {
                        continue;
                    }
                    float x0 = cx * cell;
                    float y0 = cy * cell;
                    float z0 = cz * cell;
                    float x1 = x0 + cell;
                    float y1 = y0 + cell;
                    float z1 = z0 + cell;
                    putBox(consumer, pose, normal, cx, cy, cz, x0, y0, z0, x1, y1, z1, sprite, packedLight);
                }
            }
        }
        poseStack.popPose();
    }

    private static void putBox(VertexConsumer consumer, Matrix4f pose, Matrix3f normal,
                               int cx, int cy, int cz,
                               float x0, float y0, float z0, float x1, float y1, float z1,
                               TextureAtlasSprite sprite, int light)
    {
        int overlay = OverlayTexture.NO_OVERLAY;
        int px = StoneStationGrid.CELL_PX; // 4

        // UP (+Y): X→U, Z→V — column cx, row cz of the 4×4 atlas grid.
        float uUp0 = sprite.getU(cx * px);
        float uUp1 = sprite.getU((cx + 1) * px);
        float vUp0 = sprite.getV(cz * px);
        float vUp1 = sprite.getV((cz + 1) * px);
        // CCW from above (same winding as flint shard).
        quad(consumer, pose, normal,
                x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0,
                uUp0, vUp0, uUp1, vUp1, 0, 1, 0, light, overlay);

        // DOWN (-Y): same atlas cell; CCW from below.
        float uDn0 = sprite.getU(cx * px);
        float uDn1 = sprite.getU((cx + 1) * px);
        float vDn0 = sprite.getV(cz * px);
        float vDn1 = sprite.getV((cz + 1) * px);
        quad(consumer, pose, normal,
                x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1,
                uDn0, vDn0, uDn1, vDn1, 0, -1, 0, light, overlay);

        // North (-Z): X→U, Y→V with top-of-block at low V (vanilla-style).
        float uN0 = sprite.getU(cx * px);
        float uN1 = sprite.getU((cx + 1) * px);
        float vNTop = sprite.getV((StoneStationGrid.SIZE - 1 - cy) * px);
        float vNBot = sprite.getV((StoneStationGrid.SIZE - cy) * px);
        quad(consumer, pose, normal,
                x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0,
                uN1, vNBot, uN0, vNBot, uN0, vNTop, uN1, vNTop, 0, 0, -1, light, overlay);

        // South (+Z): U mirrored.
        float uS0 = sprite.getU((StoneStationGrid.SIZE - cx) * px);
        float uS1 = sprite.getU((StoneStationGrid.SIZE - 1 - cx) * px);
        float vSTop = sprite.getV((StoneStationGrid.SIZE - 1 - cy) * px);
        float vSBot = sprite.getV((StoneStationGrid.SIZE - cy) * px);
        quad(consumer, pose, normal,
                x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1,
                uS0, vSBot, uS1, vSBot, uS1, vSTop, uS0, vSTop, 0, 0, 1, light, overlay);

        // West (-X): Z→U, Y→V.
        float uW0 = sprite.getU(cz * px);
        float uW1 = sprite.getU((cz + 1) * px);
        float vWTop = sprite.getV((StoneStationGrid.SIZE - 1 - cy) * px);
        float vWBot = sprite.getV((StoneStationGrid.SIZE - cy) * px);
        quad(consumer, pose, normal,
                x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0,
                uW0, vWBot, uW1, vWBot, uW1, vWTop, uW0, vWTop, -1, 0, 0, light, overlay);

        // East (+X): U mirrored on Z.
        float uE0 = sprite.getU((StoneStationGrid.SIZE - cz) * px);
        float uE1 = sprite.getU((StoneStationGrid.SIZE - 1 - cz) * px);
        float vETop = sprite.getV((StoneStationGrid.SIZE - 1 - cy) * px);
        float vEBot = sprite.getV((StoneStationGrid.SIZE - cy) * px);
        quad(consumer, pose, normal,
                x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1,
                uE0, vEBot, uE1, vEBot, uE1, vETop, uE0, vETop, 1, 0, 0, light, overlay);
    }

    /** Quad with per-vertex UVs (u0/v0 at vert0 …). */
    private static void quad(VertexConsumer consumer, Matrix4f pose, Matrix3f normal,
                             float x0, float y0, float z0, float x1, float y1, float z1,
                             float x2, float y2, float z2, float x3, float y3, float z3,
                             float u0, float v0, float u1, float v1, float u2, float v2, float u3, float v3,
                             float nx, float ny, float nz, int light, int overlay)
    {
        vert(consumer, pose, normal, x0, y0, z0, u0, v0, nx, ny, nz, light, overlay);
        vert(consumer, pose, normal, x1, y1, z1, u1, v1, nx, ny, nz, light, overlay);
        vert(consumer, pose, normal, x2, y2, z2, u2, v2, nx, ny, nz, light, overlay);
        vert(consumer, pose, normal, x3, y3, z3, u3, v3, nx, ny, nz, light, overlay);
    }

    /** Axis-aligned UV quad: vert0=(u0,v0), vert1=(u1,v0), vert2=(u1,v1), vert3=(u0,v1). */
    private static void quad(VertexConsumer consumer, Matrix4f pose, Matrix3f normal,
                             float x0, float y0, float z0, float x1, float y1, float z1,
                             float x2, float y2, float z2, float x3, float y3, float z3,
                             float u0, float v0, float u1, float v1,
                             float nx, float ny, float nz, int light, int overlay)
    {
        quad(consumer, pose, normal,
                x0, y0, z0, x1, y1, z1, x2, y2, z2, x3, y3, z3,
                u0, v0, u1, v0, u1, v1, u0, v1,
                nx, ny, nz, light, overlay);
    }

    private static void vert(VertexConsumer consumer, Matrix4f pose, Matrix3f normal,
                             float x, float y, float z, float u, float v,
                             float nx, float ny, float nz, int light, int overlay)
    {
        consumer.vertex(pose, x, y, z).color(255, 255, 255, 255).uv(u, v)
                .overlayCoords(overlay).uv2(light).normal(normal, nx, ny, nz).endVertex();
    }
}
