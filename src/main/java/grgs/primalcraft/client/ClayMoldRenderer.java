package grgs.primalcraft.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import grgs.primalcraft.block.FlintShardBlock;
import grgs.primalcraft.block.entity.ClayMoldBlockEntity;
import grgs.primalcraft.knapping.PixelGrid;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * 16×16×1 mold plate: each cell uses RGB from {@link ClayMoldColors} (clay_mold / fired_clay_mold PNG)
 * on a white atlas sprite.
 */
public class ClayMoldRenderer implements BlockEntityRenderer<ClayMoldBlockEntity>
{
    private static final Material WHITE = new Material(
            TextureAtlas.LOCATION_BLOCKS,
            new ResourceLocation("minecraft", "block/white_concrete"));

    private static final float LAYER = 1.0f / 16.0f;
    private static final int LAYERS = ClayMoldBlockEntity.HEIGHT_PX;

    public ClayMoldRenderer(BlockEntityRendererProvider.Context context)
    {
    }

    @Override
    public void render(ClayMoldBlockEntity entity, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight, int packedOverlay)
    {
        renderPixels(entity.getPixels(), Direction.NORTH, 0.0f, entity.isFired(),
                poseStack, buffer, packedLight, packedOverlay);
    }

    public static void renderPixels(PixelGrid pixels, Direction facing, float yOffset, boolean fired,
                                    PoseStack poseStack, MultiBufferSource buffer,
                                    int packedLight, int packedOverlay)
    {
        TextureAtlasSprite sprite = WHITE.sprite();
        float u0 = sprite.getU0();
        float u1 = sprite.getU1();
        float v0 = sprite.getV0();
        float v1 = sprite.getV1();
        VertexConsumer consumer = WHITE.buffer(buffer, RenderType::entitySolid);

        poseStack.pushPose();
        Matrix4f pose = poseStack.last().pose();
        Matrix3f normal = poseStack.last().normal();

        for (int row = 0; row < PixelGrid.SIZE; row++)
        {
            for (int col = 0; col < PixelGrid.SIZE; col++)
            {
                if (!pixels.get(col, row))
                {
                    continue;
                }
                int r = ClayMoldColors.red(fired, col, row);
                int g = ClayMoldColors.green(fired, col, row);
                int b = ClayMoldColors.blue(fired, col, row);

                boolean towardNorth = !pixels.get(col, row + 1);
                boolean towardSouth = !pixels.get(col, row - 1);
                boolean west = !pixels.get(col - 1, row);
                boolean east = !pixels.get(col + 1, row);

                for (int layer = 0; layer < LAYERS; layer++)
                {
                    boolean drawDown = layer == 0;
                    boolean drawUp = layer == LAYERS - 1;
                    renderLayer(consumer, pose, normal, facing, col, row,
                            yOffset + layer * LAYER, u0, v0, u1, v1, r, g, b,
                            towardNorth, towardSouth, west, east,
                            drawDown, drawUp, packedLight, packedOverlay);
                }
            }
        }

        poseStack.popPose();
    }

    private static void renderLayer(VertexConsumer consumer, Matrix4f pose, Matrix3f normal,
                                    Direction facing, int col, int row, float yOffset,
                                    float u0, float v0, float u1, float v1,
                                    int red, int green, int blue,
                                    boolean drawNorth, boolean drawSouth, boolean drawWest, boolean drawEast,
                                    boolean drawDown, boolean drawUp,
                                    int light, int overlay)
    {
        float[] w = FlintShardBlock.localCellToWorld(facing, col, row);
        float x0 = w[0];
        float x1 = w[1];
        float z0 = w[2];
        float z1 = w[3];
        float yDown = yOffset;
        float yUp = yOffset + LAYER;

        boolean wN;
        boolean wS;
        boolean wW;
        boolean wE;
        switch (facing)
        {
            case SOUTH ->
            {
                wN = drawSouth;
                wS = drawNorth;
                wW = drawEast;
                wE = drawWest;
            }
            case WEST ->
            {
                wN = drawEast;
                wS = drawWest;
                wW = drawNorth;
                wE = drawSouth;
            }
            case EAST ->
            {
                wN = drawWest;
                wS = drawEast;
                wW = drawSouth;
                wE = drawNorth;
            }
            default ->
            {
                wN = drawNorth;
                wS = drawSouth;
                wW = drawWest;
                wE = drawEast;
            }
        }

        if (drawUp)
        {
            quad(consumer, pose, normal, x0, yUp, z0, x0, yUp, z1, x1, yUp, z1, x1, yUp, z0,
                    u0, v0, u1, v1, red, green, blue, light, overlay, 0, 1, 0);
        }
        if (drawDown)
        {
            quad(consumer, pose, normal, x0, yDown, z0, x1, yDown, z0, x1, yDown, z1, x0, yDown, z1,
                    u0, v0, u1, v1, red, green, blue, light, overlay, 0, -1, 0);
        }
        if (wN)
        {
            quad(consumer, pose, normal, x1, yDown, z0, x0, yDown, z0, x0, yUp, z0, x1, yUp, z0,
                    u0, v1, u1, v0, red, green, blue, light, overlay, 0, 0, -1);
        }
        if (wS)
        {
            quad(consumer, pose, normal, x0, yDown, z1, x1, yDown, z1, x1, yUp, z1, x0, yUp, z1,
                    u0, v1, u1, v0, red, green, blue, light, overlay, 0, 0, 1);
        }
        if (wW)
        {
            quad(consumer, pose, normal, x0, yDown, z0, x0, yDown, z1, x0, yUp, z1, x0, yUp, z0,
                    u0, v1, u1, v0, red, green, blue, light, overlay, -1, 0, 0);
        }
        if (wE)
        {
            quad(consumer, pose, normal, x1, yDown, z1, x1, yDown, z0, x1, yUp, z0, x1, yUp, z1,
                    u0, v1, u1, v0, red, green, blue, light, overlay, 1, 0, 0);
        }
    }

    private static void quad(VertexConsumer consumer, Matrix4f pose, Matrix3f normal,
                             float x1, float y1, float z1,
                             float x2, float y2, float z2,
                             float x3, float y3, float z3,
                             float x4, float y4, float z4,
                             float u0, float v0, float u1, float v1,
                             int red, int green, int blue,
                             int light, int overlay,
                             float nx, float ny, float nz)
    {
        vert(consumer, pose, normal, x1, y1, z1, u0, v0, red, green, blue, light, overlay, nx, ny, nz);
        vert(consumer, pose, normal, x2, y2, z2, u1, v0, red, green, blue, light, overlay, nx, ny, nz);
        vert(consumer, pose, normal, x3, y3, z3, u1, v1, red, green, blue, light, overlay, nx, ny, nz);
        vert(consumer, pose, normal, x4, y4, z4, u0, v1, red, green, blue, light, overlay, nx, ny, nz);
    }

    private static void vert(VertexConsumer consumer, Matrix4f pose, Matrix3f normal,
                             float x, float y, float z, float u, float v,
                             int red, int green, int blue,
                             int light, int overlay, float nx, float ny, float nz)
    {
        consumer.vertex(pose, x, y, z).color(red, green, blue, 255).uv(u, v)
                .overlayCoords(overlay).uv2(light).normal(normal, nx, ny, nz).endVertex();
    }
}
