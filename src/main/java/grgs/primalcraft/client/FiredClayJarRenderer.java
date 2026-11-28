package grgs.primalcraft.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import grgs.primalcraft.block.entity.ClayBlockEntity;
import grgs.primalcraft.block.entity.FiredClayJarBlockEntity;
import grgs.primalcraft.pottery.ClayJarSize;
import grgs.primalcraft.pottery.JarMetal;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * Single top face of jar contents: ore texture until fully molten, then metal block.
 */
public class FiredClayJarRenderer implements BlockEntityRenderer<FiredClayJarBlockEntity>
{
    public FiredClayJarRenderer(BlockEntityRendererProvider.Context context)
    {
    }

    @Override
    public void render(FiredClayJarBlockEntity entity, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight, int packedOverlay)
    {
        if (entity.isEmpty() || entity.getMetal() == null)
        {
            return;
        }
        renderContents(poseStack, buffer, packedLight, entity.getJarSize(), entity.getMetal(),
                entity.fillFraction(), entity.isFullyMolten(), entity.getLevel(), entity.getBlockPos());
    }

    /** Ore or molten surface, in the jar's own block space. Caller supplies the pose. */
    public static void renderContents(PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                                      ClayJarSize size, JarMetal metal, float fraction, boolean fullyMolten,
                                      net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos)
    {
        if (metal == null || fraction <= 0f || level == null || pos == null)
        {
            return;
        }

        float fillY = size.fillSurfaceY(fraction);
        int hole = size.holeAtFillY(fillY);
        int inset = (ClayBlockEntity.MAX_SIZE - hole) / 2;

        TextureAtlasSprite sprite = resolveSprite(metal, fullyMolten, level, pos);

        float y = fillY / 16.0f;
        float x0 = inset / 16.0f;
        float z0 = inset / 16.0f;
        float x1 = (inset + hole) / 16.0f;
        float z1 = (inset + hole) / 16.0f;

        VertexConsumer consumer = buffer.getBuffer(RenderType.entitySolid(InventoryMenu.BLOCK_ATLAS));
        poseStack.pushPose();
        Matrix4f pose = poseStack.last().pose();
        Matrix3f normal = poseStack.last().normal();

        float u0 = sprite.getU(inset);
        float v0 = sprite.getV(inset);
        float u1 = sprite.getU(inset + hole);
        float v1 = sprite.getV(inset + hole);
        int overlay = OverlayTexture.NO_OVERLAY;

        // Up-facing quad only (looking into the jar).
        vert(consumer, pose, normal, x0, y, z0, u0, v0, packedLight, overlay, 0, 1, 0);
        vert(consumer, pose, normal, x0, y, z1, u0, v1, packedLight, overlay, 0, 1, 0);
        vert(consumer, pose, normal, x1, y, z1, u1, v1, packedLight, overlay, 0, 1, 0);
        vert(consumer, pose, normal, x1, y, z0, u1, v0, packedLight, overlay, 0, 1, 0);

        poseStack.popPose();
    }

    private static TextureAtlasSprite resolveSprite(JarMetal metal, boolean fullyMolten,
                                                    net.minecraft.world.level.Level level,
                                                    net.minecraft.core.BlockPos pos)
    {
        var custom = fullyMolten ? metal.moltenTexture() : metal.oreTexture();
        if (custom.isPresent())
        {
            return Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(custom.get());
        }
        BlockState texState = fullyMolten
                ? metal.metalBlock().defaultBlockState()
                : metal.oreBlock().defaultBlockState();
        return Minecraft.getInstance().getBlockRenderer()
                .getBlockModelShaper()
                .getTexture(texState, level, pos);
    }

    private static void vert(VertexConsumer consumer, Matrix4f pose, Matrix3f normal,
                             float x, float y, float z, float u, float v,
                             int light, int overlay, float nx, float ny, float nz)
    {
        consumer.vertex(pose, x, y, z)
                .color(255, 255, 255, 255)
                .uv(u, v)
                .overlayCoords(overlay)
                .uv2(light)
                .normal(normal, nx, ny, nz)
                .endVertex();
    }
}
