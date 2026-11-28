package grgs.primalcraft.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import grgs.primalcraft.PrimalCraft;
import grgs.primalcraft.block.PrimalOvenBlock;
import grgs.primalcraft.block.StoneStationGrid;
import grgs.primalcraft.block.entity.PrimalOvenBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * Oven pebbles + optional charcoal pile model + half-size vanilla floor fire (raised 4 px).
 */
public class PrimalOvenRenderer implements BlockEntityRenderer<PrimalOvenBlockEntity>
{
    private static final Material COBBLE = new Material(
            TextureAtlas.LOCATION_BLOCKS,
            new ResourceLocation("minecraft", "block/cobblestone"));

    public static final ResourceLocation COAL_MODEL_ID =
            new ResourceLocation(PrimalCraft.MODID, "block/primal_oven_coal");

    private static BakedModel coalModel;
    private final ModelBlockRenderer modelRenderer;
    private final BlockRenderDispatcher blockRenderer;

    public PrimalOvenRenderer(BlockEntityRendererProvider.Context context)
    {
        this.blockRenderer = context.getBlockRenderDispatcher();
        this.modelRenderer = this.blockRenderer.getModelRenderer();
    }

    public static void setCoalModel(BakedModel model)
    {
        coalModel = model;
    }

    @Override
    public void render(PrimalOvenBlockEntity entity, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight, int packedOverlay)
    {
        BlockState state = entity.getBlockState();
        if (!(state.getBlock() instanceof PrimalOvenBlock))
        {
            return;
        }
        Direction facing = state.getValue(PrimalOvenBlock.FACING);
        long mask = PrimalOvenBlock.cellsFor(facing);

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
                    if ((mask & (1L << StoneStationGrid.index(cx, cy, cz))) == 0)
                    {
                        continue;
                    }
                    float x0 = cx * cell;
                    float y0 = cy * cell;
                    float z0 = cz * cell;
                    putBox(consumer, pose, normal, cx, cy, cz,
                            x0, y0, z0, x0 + cell, y0 + cell, z0 + cell, sprite, packedLight);
                }
            }
        }
        poseStack.popPose();

        if (entity.hasFuel() && coalModel != null)
        {
            poseStack.pushPose();
            modelRenderer.renderModel(poseStack.last(), buffer.getBuffer(RenderType.solid()),
                    state, coalModel, 1.0f, 1.0f, 1.0f, packedLight, packedOverlay, ModelData.EMPTY,
                    RenderType.solid());
            poseStack.popPose();
        }

        if (entity.isLit())
        {
            renderInnerFire(poseStack, buffer, packedLight);
        }
    }

    /**
     * Half-size vanilla floor fire (square planes leaning ±22.5°), raised 4 px —
     * same geometry as {@code template_fire_floor}, not an X.
     */
    private void renderInnerFire(PoseStack poseStack, MultiBufferSource buffer, int packedLight)
    {
        poseStack.pushPose();
        poseStack.translate(0.5D, 4.0D / 16.0D, 0.5D);
        poseStack.scale(0.5f, 0.5f, 0.5f);
        poseStack.translate(-0.5D, 0.0D, -0.5D);
        blockRenderer.renderSingleBlock(Blocks.FIRE.defaultBlockState(), poseStack, buffer,
                packedLight, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
    }

    private static void vert(VertexConsumer consumer, Matrix4f pose, Matrix3f normal,
                             float x, float y, float z, float u, float v,
                             int light, int overlay, float nx, float ny, float nz)
    {
        consumer.vertex(pose, x, y, z).color(255, 255, 255, 255).uv(u, v)
                .overlayCoords(overlay).uv2(light).normal(normal, nx, ny, nz).endVertex();
    }

    private static void putBox(VertexConsumer consumer, Matrix4f pose, Matrix3f normal,
                               int cx, int cy, int cz,
                               float x0, float y0, float z0, float x1, float y1, float z1,
                               TextureAtlasSprite sprite, int light)
    {
        int overlay = OverlayTexture.NO_OVERLAY;
        int px = StoneStationGrid.CELL_PX;

        float uUp0 = sprite.getU(cx * px);
        float uUp1 = sprite.getU((cx + 1) * px);
        float vUp0 = sprite.getV(cz * px);
        float vUp1 = sprite.getV((cz + 1) * px);
        quad(consumer, pose, normal,
                x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0,
                uUp0, vUp0, uUp1, vUp0, uUp1, vUp1, uUp0, vUp1, 0, 1, 0, light, overlay);

        float uDn0 = sprite.getU(cx * px);
        float uDn1 = sprite.getU((cx + 1) * px);
        float vDn0 = sprite.getV(cz * px);
        float vDn1 = sprite.getV((cz + 1) * px);
        quad(consumer, pose, normal,
                x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1,
                uDn0, vDn0, uDn1, vDn0, uDn1, vDn1, uDn0, vDn1, 0, -1, 0, light, overlay);

        float uN0 = sprite.getU(cx * px);
        float uN1 = sprite.getU((cx + 1) * px);
        float vNTop = sprite.getV((StoneStationGrid.SIZE - 1 - cy) * px);
        float vNBot = sprite.getV((StoneStationGrid.SIZE - cy) * px);
        quad(consumer, pose, normal,
                x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0,
                uN1, vNBot, uN0, vNBot, uN0, vNTop, uN1, vNTop, 0, 0, -1, light, overlay);

        float uS0 = sprite.getU((StoneStationGrid.SIZE - cx) * px);
        float uS1 = sprite.getU((StoneStationGrid.SIZE - 1 - cx) * px);
        float vSTop = sprite.getV((StoneStationGrid.SIZE - 1 - cy) * px);
        float vSBot = sprite.getV((StoneStationGrid.SIZE - cy) * px);
        quad(consumer, pose, normal,
                x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1,
                uS0, vSBot, uS1, vSBot, uS1, vSTop, uS0, vSTop, 0, 0, 1, light, overlay);

        float uW0 = sprite.getU(cz * px);
        float uW1 = sprite.getU((cz + 1) * px);
        float vWTop = sprite.getV((StoneStationGrid.SIZE - 1 - cy) * px);
        float vWBot = sprite.getV((StoneStationGrid.SIZE - cy) * px);
        quad(consumer, pose, normal,
                x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0,
                uW0, vWBot, uW1, vWBot, uW1, vWTop, uW0, vWTop, -1, 0, 0, light, overlay);

        float uE0 = sprite.getU((StoneStationGrid.SIZE - cz) * px);
        float uE1 = sprite.getU((StoneStationGrid.SIZE - 1 - cz) * px);
        float vETop = sprite.getV((StoneStationGrid.SIZE - 1 - cy) * px);
        float vEBot = sprite.getV((StoneStationGrid.SIZE - cy) * px);
        quad(consumer, pose, normal,
                x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1,
                uE0, vEBot, uE1, vEBot, uE1, vETop, uE0, vETop, 1, 0, 0, light, overlay);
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
}
