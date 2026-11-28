package grgs.primalcraft.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import grgs.primalcraft.PrimalCraft;
import grgs.primalcraft.block.GemCutterBlock;
import grgs.primalcraft.block.entity.GemCutterBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;

/** Sand/gem on the cut base; disc spins; gem slides into the disc while cutting. */
public class GemCutterRenderer implements BlockEntityRenderer<GemCutterBlockEntity>
{
    public static final ResourceLocation SPIN_MODEL_ID =
            new ResourceLocation(PrimalCraft.MODID, "block/gem_cutter_spin");

    /** Idle degrees per tick — continuous spin. */
    private static final float IDLE_SPIN_DEG_PER_TICK = 3.5f;

    private static BakedModel spinModel;

    private final ItemRenderer itemRenderer;
    private final ModelBlockRenderer modelRenderer;

    public GemCutterRenderer(BlockEntityRendererProvider.Context context)
    {
        this.itemRenderer = context.getItemRenderer();
        BlockRenderDispatcher dispatcher = context.getBlockRenderDispatcher();
        this.modelRenderer = dispatcher.getModelRenderer();
    }

    public static void setSpinModel(BakedModel model)
    {
        spinModel = model;
    }

    @Override
    public void render(GemCutterBlockEntity entity, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight, int packedOverlay)
    {
        BlockState state = entity.getBlockState();
        Direction facing = state.hasProperty(GemCutterBlock.FACING)
                ? state.getValue(GemCutterBlock.FACING)
                : Direction.NORTH;

        poseStack.pushPose();
        // Match blockstates/gem_cutter.json y rotation (clockwise from above).
        // Axis.YP is CCW, so negate to keep disc/axle aligned on east/west.
        poseStack.translate(0.5D, 0.0D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(-facingY(facing)));
        poseStack.translate(-0.5D, 0.0D, -0.5D);

        renderSpinAssembly(entity, partialTick, poseStack, buffer, state, packedLight, packedOverlay);
        renderGem(entity, partialTick, poseStack, buffer, packedLight, packedOverlay);

        poseStack.popPose();
    }

    private void renderSpinAssembly(GemCutterBlockEntity entity, float partialTick, PoseStack poseStack,
                                    MultiBufferSource buffer, BlockState state,
                                    int packedLight, int packedOverlay)
    {
        if (spinModel == null)
        {
            return;
        }
        float time = entity.getLevel() != null
                ? entity.getLevel().getGameTime() + partialTick
                : partialTick;
        float spin = time * IDLE_SPIN_DEG_PER_TICK + entity.getSpinDegrees();
        if (entity.isCutting())
        {
            // Extra speed while an automatic cut is running.
            spin += partialTick * 12.0f;
        }

        // Spin around disc hub (8, 15, 9.5); axle points +Z through rear guard.
        poseStack.pushPose();
        poseStack.translate(8.0 / 16.0, 15.0 / 16.0, GemCutterBlock.DISC_HUB_Z);
        poseStack.mulPose(Axis.ZP.rotationDegrees(spin));
        poseStack.translate(-8.0 / 16.0, -15.0 / 16.0, -GemCutterBlock.DISC_HUB_Z);

        this.modelRenderer.renderModel(
                poseStack.last(),
                buffer.getBuffer(RenderType.solid()),
                state,
                spinModel,
                1.0f, 1.0f, 1.0f,
                packedLight,
                packedOverlay,
                ModelData.EMPTY,
                RenderType.solid());
        poseStack.popPose();
    }

    private static float facingY(Direction facing)
    {
        return switch (facing)
        {
            case EAST -> 90.0f;
            case SOUTH -> 180.0f;
            case WEST -> 270.0f;
            default -> 0.0f;
        };
    }

    private void renderGem(GemCutterBlockEntity entity, float partialTick, PoseStack poseStack,
                           MultiBufferSource buffer, int packedLight, int packedOverlay)
    {
        ItemStack gem = entity.getGem();
        if (!gem.isEmpty() && entity.getSelectedRecipe() >= 0)
        {
            float push = cutPush(entity, partialTick);
            float gemZ = Mth.lerp(push, GemCutterBlock.GEM_REST_Z, GemCutterBlock.GEM_CUT_Z);

            poseStack.pushPose();
            // Cut base (north of disc) — pressed south into the blade.
            poseStack.translate(0.5D, 11.0 / 16.0, gemZ);
            poseStack.mulPose(Axis.XP.rotationDegrees(90.0f));
            poseStack.scale(0.5f, 0.5f, 0.5f);
            BakedModel model = this.itemRenderer.getModel(gem, entity.getLevel(), null, 0);
            this.itemRenderer.render(gem, ItemDisplayContext.FIXED, false, poseStack, buffer,
                    packedLight, packedOverlay, model);
            poseStack.popPose();
        }

        ItemStack result = entity.getResult();
        if (!result.isEmpty() && gem.isEmpty())
        {
            poseStack.pushPose();
            poseStack.translate(0.5D, 11.0 / 16.0, GemCutterBlock.GEM_REST_Z);
            poseStack.mulPose(Axis.XP.rotationDegrees(90.0f));
            poseStack.scale(0.55f, 0.55f, 0.55f);
            BakedModel model = this.itemRenderer.getModel(result, entity.getLevel(), null, 0);
            this.itemRenderer.render(result, ItemDisplayContext.FIXED, false, poseStack, buffer,
                    packedLight, packedOverlay, model);
            poseStack.popPose();
        }
    }

    /** 0 at rest → 1 fully pressed against the disc. */
    private static float cutPush(GemCutterBlockEntity entity, float partialTick)
    {
        if (!entity.canCut() && entity.getCutProgress() <= 0)
        {
            return 0.0f;
        }
        float progress = entity.getCutProgress() + (entity.isCutting() ? partialTick : 0.0f);
        return Mth.clamp(progress / GemCutterBlockEntity.CUT_TICKS, 0.0f, 1.0f);
    }
}
