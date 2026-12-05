package grgs.primalcraft.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import grgs.primalcraft.block.FlintShardBlock;
import grgs.primalcraft.block.ImprovisedWorkStationBlock;
import grgs.primalcraft.block.StoneStationGrid;
import grgs.primalcraft.block.entity.ImprovisedWorkStationBlockEntity;
import grgs.primalcraft.knapping.PixelGrid;
import grgs.primalcraft.pottery.JarMetal;
import grgs.primalcraft.item.CarveGuide;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import java.util.List;

/**
 * Bottom cobble layer + flat item frame (texture bottom toward FACING / player at place time).
 */
public class ImprovisedWorkStationRenderer implements BlockEntityRenderer<ImprovisedWorkStationBlockEntity>
{
    private static final Material COBBLE = new Material(
            TextureAtlas.LOCATION_BLOCKS,
            new ResourceLocation("minecraft", "block/cobblestone"));

    private final ItemRenderer itemRenderer;

    public ImprovisedWorkStationRenderer(BlockEntityRendererProvider.Context context)
    {
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(ImprovisedWorkStationBlockEntity entity, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight, int packedOverlay)
    {
        renderBottomLayer(poseStack, buffer, packedLight);

        BlockState state = entity.getBlockState();
        Direction facing = state.hasProperty(ImprovisedWorkStationBlock.FACING)
                ? state.getValue(ImprovisedWorkStationBlock.FACING)
                : Direction.NORTH;

        if (entity.hasKnapping() && entity.getKnappingPixels() != null)
        {
            FlintShardRenderer.renderPixels(entity.getKnappingPixels(), facing,
                    ImprovisedWorkStationBlock.PLATFORM_HEIGHT, poseStack, buffer, packedLight, packedOverlay,
                    entity.getKnappingMaterial());
            if (CarveGuideRenderer.holdingChisel())
            {
                CarveGuide.getSelected(CarveGuideRenderer.heldChisel(), CarveGuide.Kind.FLINT).ifPresent(guide -> {
                    if (guide.flintPixels() != null)
                    {
                        CarveGuideRenderer.renderFlintGuide(guide.flintPixels(), facing,
                                ImprovisedWorkStationBlock.PLATFORM_HEIGHT, poseStack, buffer, packedLight);
                    }
                });
            }
            return;
        }

        if (entity.hasMold() && entity.getMoldPixels() != null)
        {
            float y = ImprovisedWorkStationBlock.PLATFORM_HEIGHT;
            ClayMoldRenderer.renderPixels(entity.getMoldPixels(), facing, y, entity.isMoldFired(),
                    poseStack, buffer, packedLight, packedOverlay);
            renderMoldExtras(entity, facing, y, poseStack, buffer, packedLight, packedOverlay);
            return;
        }

        renderFlatStacks(this.itemRenderer, entity.getItems(), facing,
                ImprovisedWorkStationBlock.PLATFORM_HEIGHT, poseStack, buffer, packedLight, packedOverlay);
    }

    /** Mold cast fill + tool-part preview sitting in the cavity. */
    public static void renderMoldExtras(ImprovisedWorkStationBlockEntity entity, Direction facing, float platformY,
                                        PoseStack poseStack, MultiBufferSource buffer,
                                        int packedLight, int packedOverlay)
    {
        if (entity.isCasting() && entity.getCastMetal() != null)
        {
            renderCastFill(entity, facing, platformY, poseStack, buffer, packedLight, packedOverlay);
        }
        if (entity.hasItem())
        {
            renderMoldAlignedItems(entity, facing, platformY, poseStack, buffer, packedLight, packedOverlay);
        }
    }

    /**
     * Flat items as a true 16×16 face quad (same footprint as knapping panes / molds).
     * 3D/block items keep FIXED at half-scale so they don't explode.
     */
    public static void renderFlatStacks(ItemRenderer itemRenderer, List<ItemStack> stacks, Direction facing,
                                        float platformY, PoseStack poseStack, MultiBufferSource buffer,
                                        int packedLight, int packedOverlay)
    {
        if (stacks.isEmpty())
        {
            return;
        }
        for (int i = 0; i < stacks.size(); i++)
        {
            ItemStack stack = stacks.get(i);
            if (stack.isEmpty())
            {
                continue;
            }
            float y = platformY + (1.0f / 32.0f) + i * (1.0f / 32.0f);
            BakedModel model = itemRenderer.getModel(stack, null, null, 0);
            if (model.isGui3d())
            {
                poseStack.pushPose();
                poseStack.translate(0.5D, y, 0.5D);
                applyFlatFacing(poseStack, facing);
                itemRenderer.render(stack, ItemDisplayContext.FIXED, false, poseStack, buffer,
                        packedLight, packedOverlay, model);
                poseStack.popPose();
            }
            else
            {
                renderFlatItemQuad(stack, model, facing, y, poseStack, buffer, packedLight, packedOverlay);
            }
        }
    }

    /** Maps the item sprite onto the full block top, matching pane/shard size. */
    private static void renderFlatItemQuad(ItemStack stack, BakedModel model, Direction facing, float y,
                                           PoseStack poseStack, MultiBufferSource buffer,
                                           int packedLight, int packedOverlay)
    {
        float[] p00 = moldUvToWorld(facing, 0f, 0f);
        float[] p10 = moldUvToWorld(facing, 16f, 0f);
        float[] p11 = moldUvToWorld(facing, 16f, 16f);
        float[] p01 = moldUvToWorld(facing, 0f, 16f);
        TextureAtlasSprite sprite = model.getParticleIcon();
        int color = flatItemTint(stack);
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutout(sprite.atlasLocation()));
        poseStack.pushPose();
        Matrix4f pose = poseStack.last().pose();
        Matrix3f normal = poseStack.last().normal();
        fillVert(consumer, pose, normal, p00[0], y, p00[1], sprite.getU0(), sprite.getV0(),
                color, packedLight, packedOverlay, 0, 1, 0);
        fillVert(consumer, pose, normal, p10[0], y, p10[1], sprite.getU1(), sprite.getV0(),
                color, packedLight, packedOverlay, 0, 1, 0);
        fillVert(consumer, pose, normal, p11[0], y, p11[1], sprite.getU1(), sprite.getV1(),
                color, packedLight, packedOverlay, 0, 1, 0);
        fillVert(consumer, pose, normal, p01[0], y, p01[1], sprite.getU0(), sprite.getV1(),
                color, packedLight, packedOverlay, 0, 1, 0);
        poseStack.popPose();
    }

    /** ItemColors tint index 0 (leather dye / default brown); white if untinted. */
    private static int flatItemTint(ItemStack stack)
    {
        int rgb = Minecraft.getInstance().getItemColors().getColor(stack, 0);
        return rgb == -1 ? 0xFFFFFF : rgb;
    }

    /**
     * Flat item on the mold, 16×16 mapped with the same col/row facing as the cavity.
     */
    private static void renderMoldAlignedItems(ImprovisedWorkStationBlockEntity entity, Direction facing,
                                               float platformY, PoseStack poseStack, MultiBufferSource buffer,
                                               int packedLight, int packedOverlay)
    {
        float y = platformY + (0.5f / 16.0f);
        float[] p00 = moldUvToWorld(facing, 0f, 0f);
        float[] p10 = moldUvToWorld(facing, 16f, 0f);
        float[] p11 = moldUvToWorld(facing, 16f, 16f);
        float[] p01 = moldUvToWorld(facing, 0f, 16f);

        poseStack.pushPose();
        Matrix4f pose = poseStack.last().pose();
        Matrix3f normal = poseStack.last().normal();
        for (ItemStack stack : entity.getItems())
        {
            if (stack.isEmpty())
            {
                continue;
            }
            BakedModel model = Minecraft.getInstance().getItemRenderer()
                    .getModel(stack, entity.getLevel(), null, 0);
            TextureAtlasSprite sprite = model.getParticleIcon();
            VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutout(sprite.atlasLocation()));
            fillVert(consumer, pose, normal, p00[0], y, p00[1], sprite.getU0(), sprite.getV0(),
                    packedLight, packedOverlay, 0, 1, 0);
            fillVert(consumer, pose, normal, p10[0], y, p10[1], sprite.getU1(), sprite.getV0(),
                    packedLight, packedOverlay, 0, 1, 0);
            fillVert(consumer, pose, normal, p11[0], y, p11[1], sprite.getU1(), sprite.getV1(),
                    packedLight, packedOverlay, 0, 1, 0);
            fillVert(consumer, pose, normal, p01[0], y, p01[1], sprite.getU0(), sprite.getV1(),
                    packedLight, packedOverlay, 0, 1, 0);
        }
        poseStack.popPose();
    }

    /** Continuous col/row (0..16) → world XZ, same convention as {@link FlintShardBlock#localCellToWorld}. */
    private static float[] moldUvToWorld(Direction facing, float col, float row)
    {
        float mx = col / 16.0f;
        float mz = (16.0f - row) / 16.0f;
        return switch (facing)
        {
            case SOUTH -> new float[]{1.0f - mx, 1.0f - mz};
            case WEST -> new float[]{mz, 1.0f - mx};
            case EAST -> new float[]{1.0f - mz, mx};
            default -> new float[]{mx, mz};
        };
    }

    private static void renderCastFill(ImprovisedWorkStationBlockEntity entity, Direction facing,
                                       float platformY, PoseStack poseStack, MultiBufferSource buffer,
                                       int packedLight, int packedOverlay)
    {
        JarMetal metal = entity.getCastMetal();
        PixelGrid mold = entity.getMoldPixels();
        if (metal == null || mold == null || entity.getLevel() == null)
        {
            return;
        }
        float height = entity.castFillHeight(entity.getLevel(), Minecraft.getInstance().getFrameTime());
        if (height <= 0.001f)
        {
            return;
        }

        BlockState texState = metal.metalBlock().defaultBlockState();
        TextureAtlasSprite sprite = Minecraft.getInstance().getBlockRenderer()
                .getBlockModelShaper()
                .getBlockModel(texState)
                .getParticleIcon();
        VertexConsumer consumer = buffer.getBuffer(RenderType.entitySolid(TextureAtlas.LOCATION_BLOCKS));

        poseStack.pushPose();
        Matrix4f pose = poseStack.last().pose();
        Matrix3f normal = poseStack.last().normal();
        float y0 = platformY;
        float y1 = y0 + height;

        boolean anyCavity = false;
        for (int row = 0; row < PixelGrid.SIZE && !anyCavity; row++)
        {
            for (int col = 0; col < PixelGrid.SIZE; col++)
            {
                if (!mold.get(col, row))
                {
                    anyCavity = true;
                    break;
                }
            }
        }

        for (int row = 0; row < PixelGrid.SIZE; row++)
        {
            for (int col = 0; col < PixelGrid.SIZE; col++)
            {
                boolean cavity = !mold.get(col, row);
                if (!cavity && anyCavity)
                {
                    continue;
                }
                if (!anyCavity && (col < 3 || col > 12 || row < 3 || row > 12))
                {
                    continue;
                }
                float[] w = FlintShardBlock.localCellToWorld(facing, col, row);
                float x0 = w[0];
                float x1 = w[1];
                float z0 = w[2];
                float z1 = w[3];
                float u0 = sprite.getU(col);
                float u1 = sprite.getU(col + 1);
                float v0 = sprite.getV(row);
                float v1 = sprite.getV(row + 1);
                // Top
                fillVert(consumer, pose, normal, x0, y1, z0, u0, v0, packedLight, packedOverlay, 0, 1, 0);
                fillVert(consumer, pose, normal, x0, y1, z1, u0, v1, packedLight, packedOverlay, 0, 1, 0);
                fillVert(consumer, pose, normal, x1, y1, z1, u1, v1, packedLight, packedOverlay, 0, 1, 0);
                fillVert(consumer, pose, normal, x1, y1, z0, u1, v0, packedLight, packedOverlay, 0, 1, 0);
                // Sides (thin rising slab)
                fillVert(consumer, pose, normal, x0, y0, z0, u0, v1, packedLight, packedOverlay, 0, 0, -1);
                fillVert(consumer, pose, normal, x1, y0, z0, u1, v1, packedLight, packedOverlay, 0, 0, -1);
                fillVert(consumer, pose, normal, x1, y1, z0, u1, v0, packedLight, packedOverlay, 0, 0, -1);
                fillVert(consumer, pose, normal, x0, y1, z0, u0, v0, packedLight, packedOverlay, 0, 0, -1);
            }
        }
        poseStack.popPose();
    }

    private static void fillVert(VertexConsumer consumer, Matrix4f pose, Matrix3f normal,
                                 float x, float y, float z, float u, float v,
                                 int light, int overlay, float nx, float ny, float nz)
    {
        fillVert(consumer, pose, normal, x, y, z, u, v, 0xFFFFFF, light, overlay, nx, ny, nz);
    }

    private static void fillVert(VertexConsumer consumer, Matrix4f pose, Matrix3f normal,
                                 float x, float y, float z, float u, float v, int rgb,
                                 int light, int overlay, float nx, float ny, float nz)
    {
        int r = (rgb >> 16) & 0xFF;
        int g = (rgb >> 8) & 0xFF;
        int b = rgb & 0xFF;
        consumer.vertex(pose, x, y, z).color(r, g, b, 255).uv(u, v)
                .overlayCoords(overlay).uv2(light).normal(normal, nx, ny, nz).endVertex();
    }

    /** Flat on platform; texture bottom toward FACING. Fix E/W so they are not upside-down. */
    private static void applyFlatFacing(PoseStack poseStack, Direction facing)
    {
        float yRot = 180.0f - facing.toYRot();
        poseStack.mulPose(Axis.YP.rotationDegrees(-yRot));
        poseStack.mulPose(Axis.XP.rotationDegrees(90.0f));
        if (facing.getAxis() == Direction.Axis.X)
        {
            poseStack.mulPose(Axis.ZP.rotationDegrees(180.0f));
        }
    }

    private static void renderBottomLayer(PoseStack poseStack, MultiBufferSource buffer, int packedLight)
    {
        TextureAtlasSprite sprite = COBBLE.sprite();
        VertexConsumer consumer = buffer.getBuffer(RenderType.solid());
        poseStack.pushPose();
        Matrix4f pose = poseStack.last().pose();
        Matrix3f normal = poseStack.last().normal();
        float cell = StoneStationGrid.CELL_PX / 16.0f;
        int cy = 0;
        for (int cz = 0; cz < StoneStationGrid.SIZE; cz++)
        {
            for (int cx = 0; cx < StoneStationGrid.SIZE; cx++)
            {
                float x0 = cx * cell;
                float y0 = 0.0f;
                float z0 = cz * cell;
                float x1 = x0 + cell;
                float y1 = cell;
                float z1 = z0 + cell;
                putBox(consumer, pose, normal, cx, cy, cz, x0, y0, z0, x1, y1, z1, sprite, packedLight);
            }
        }
        poseStack.popPose();
    }

    // Same cobble-slice box as StoneStationRenderer (bottom layer only).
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
        vert(consumer, pose, normal, x0, y0, z0, u0, v0, nx, ny, nz, light, overlay);
        vert(consumer, pose, normal, x1, y1, z1, u1, v1, nx, ny, nz, light, overlay);
        vert(consumer, pose, normal, x2, y2, z2, u2, v2, nx, ny, nz, light, overlay);
        vert(consumer, pose, normal, x3, y3, z3, u3, v3, nx, ny, nz, light, overlay);
    }

    private static void vert(VertexConsumer consumer, Matrix4f pose, Matrix3f normal,
                             float x, float y, float z, float u, float v,
                             float nx, float ny, float nz, int light, int overlay)
    {
        consumer.vertex(pose, x, y, z).color(255, 255, 255, 255).uv(u, v)
                .overlayCoords(overlay).uv2(light).normal(normal, nx, ny, nz).endVertex();
    }
}
