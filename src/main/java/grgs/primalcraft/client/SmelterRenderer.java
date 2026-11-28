package grgs.primalcraft.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import grgs.primalcraft.PrimalCraft;
import grgs.primalcraft.block.ClayJarBlock;
import grgs.primalcraft.block.FiredClayJarBlock;
import grgs.primalcraft.block.SmelterBlock;
import grgs.primalcraft.block.entity.FiredClayJarBlockEntity;
import grgs.primalcraft.block.entity.SmelterBlockEntity;
import grgs.primalcraft.pottery.ClayJarSize;
import grgs.primalcraft.pottery.JarMetal;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;

/**
 * Coal pile and the ore jar sitting in the smelter.
 * The pile model is authored with its front at 13/16 south of the north face;
 * it is shifted 1/16 north so that face lands on 12/16.
 */
public class SmelterRenderer implements BlockEntityRenderer<SmelterBlockEntity>
{
    public static final ResourceLocation COAL_PILE_MODEL =
            new ResourceLocation(PrimalCraft.MODID, "block/coal_pile");
    public static final ResourceLocation FIRED_COAL_PILE_MODEL =
            new ResourceLocation(PrimalCraft.MODID, "block/fired_coal_pile");

    /** Authored front is z=13; north-facing smelter wants z=12. */
    private static final float COAL_Z_NUDGE = -1.0F / 16.0F;
    private static final float JAR_SCALE = 0.75F;
    private static final float JAR_Y = 15.0F / 16.0F;
    private static final float JAR_Z = 12.0F / 16.0F;

    private static BakedModel coalPile;
    private static BakedModel firedCoalPile;

    private final ModelBlockRenderer modelRenderer;
    private final BlockRenderDispatcher blockRenderer;

    public SmelterRenderer(BlockEntityRendererProvider.Context context)
    {
        this.blockRenderer = context.getBlockRenderDispatcher();
        this.modelRenderer = this.blockRenderer.getModelRenderer();
    }

    public static void setCoalPile(BakedModel model)
    {
        coalPile = model;
    }

    public static void setFiredCoalPile(BakedModel model)
    {
        firedCoalPile = model;
    }

    @Override
    public void render(SmelterBlockEntity entity, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight, int packedOverlay)
    {
        boolean lit = entity.getBlockState().getValue(SmelterBlock.LIT);
        if (entity.hasCoal() || lit)
        {
            BakedModel model = lit ? firedCoalPile : coalPile;
            if (model != null)
            {
                int light = lit ? LightTexture.FULL_BRIGHT : packedLight;
                poseStack.pushPose();
                faceNorth(poseStack, entity.getBlockState().getValue(SmelterBlock.FACING));
                poseStack.translate(0.0D, 0.0D, COAL_Z_NUDGE);
                this.modelRenderer.renderModel(
                        poseStack.last(),
                        buffer.getBuffer(RenderType.cutout()),
                        entity.getBlockState(),
                        model,
                        1.0F, 1.0F, 1.0F,
                        light,
                        packedOverlay,
                        ModelData.EMPTY,
                        RenderType.cutout());
                poseStack.popPose();
            }
        }
        renderJar(entity, poseStack, buffer, packedLight, packedOverlay);
    }

    private void renderJar(SmelterBlockEntity entity, PoseStack poseStack, MultiBufferSource buffer,
                           int packedLight, int packedOverlay)
    {
        ItemStack jar = entity.getJar();
        if (jar.isEmpty() || !(jar.getItem() instanceof BlockItem blockItem))
        {
            return;
        }
        Block jarBlock = blockItem.getBlock();
        BlockState jarState;
        ClayJarSize size;
        if (jarBlock instanceof FiredClayJarBlock fired)
        {
            jarState = fired.defaultBlockState();
            size = fired.getJarSize();
        }
        else if (jarBlock instanceof ClayJarBlock clay && clay.getFiredBlock() instanceof FiredClayJarBlock fired)
        {
            jarState = clay.defaultBlockState();
            size = fired.getJarSize();
        }
        else
        {
            return;
        }
        float inset = (1.0F - JAR_SCALE) / 2.0F;

        poseStack.pushPose();
        faceNorth(poseStack, entity.getBlockState().getValue(SmelterBlock.FACING));
        poseStack.translate(inset, JAR_Y, JAR_Z);
        poseStack.scale(JAR_SCALE, JAR_SCALE, JAR_SCALE);
        this.blockRenderer.renderSingleBlock(jarState, poseStack, buffer, packedLight, OverlayTexture.NO_OVERLAY);

        JarMetal metal = FiredClayJarBlockEntity.metalOf(jar).orElse(null);
        int ore = FiredClayJarBlockEntity.oreOf(jar);
        int molten = FiredClayJarBlockEntity.moltenOf(jar);
        int total = ore + molten;
        if (metal != null && total > 0 && size.capacityMb() > 0)
        {
            FiredClayJarRenderer.renderContents(poseStack, buffer, packedLight, size, metal,
                    total / (float) size.capacityMb(), molten > 0 && ore <= 0,
                    entity.getLevel(), entity.getBlockPos());
        }
        poseStack.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(SmelterBlockEntity entity)
    {
        return true;
    }

    private static void faceNorth(PoseStack poseStack, Direction facing)
    {
        poseStack.translate(0.5D, 0.0D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(yaw(facing)));
        poseStack.translate(-0.5D, 0.0D, -0.5D);
    }

    /** Clockwise yaw matching the smelter blockstate, for a model authored facing north. */
    private static float yaw(Direction facing)
    {
        return switch (facing)
        {
            case EAST -> -90.0F;
            case SOUTH -> 180.0F;
            case WEST -> 90.0F;
            default -> 0.0F;
        };
    }
}
