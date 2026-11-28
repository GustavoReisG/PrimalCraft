package grgs.primalcraft.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** Ground drops: no spin/bob; items lie flat (90° on X). */
public class FlatItemEntityRenderer extends EntityRenderer<ItemEntity>
{
    private final ItemRenderer itemRenderer;
    private final RandomSource random = RandomSource.create();

    public FlatItemEntityRenderer(EntityRendererProvider.Context context)
    {
        super(context);
        this.itemRenderer = context.getItemRenderer();
        this.shadowRadius = 0.15f;
        this.shadowStrength = 0.75f;
    }

    @Override
    public void render(ItemEntity entity, float entityYaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight)
    {
        poseStack.pushPose();
        ItemStack stack = entity.getItem();
        int seed = stack.isEmpty() ? 187 : Item.getId(stack.getItem()) + stack.getDamageValue();
        this.random.setSeed(seed);
        BakedModel model = this.itemRenderer.getModel(stack, entity.level(), null, entity.getId());
        boolean gui3d = model.isGui3d();
        int count = getRenderedAmount(stack);

        // Sit just above the ground; no bob / no continuous spin.
        poseStack.translate(0.0f, gui3d ? 0.0f : 0.02f, 0.0f);
        poseStack.mulPose(Axis.XP.rotationDegrees(90.0f));
        poseStack.mulPose(Axis.ZP.rotationDegrees(entity.getYRot()));
        // FIXED default scale is 0.5; 0.65 keeps drops readable without looking huge.
        poseStack.scale(0.65f, 0.65f, 0.65f);

        for (int i = 0; i < count; i++)
        {
            poseStack.pushPose();
            if (i > 0)
            {
                float ox = (this.random.nextFloat() * 2.0f - 1.0f) * (gui3d ? 0.15f : 0.08f);
                float oy = (this.random.nextFloat() * 2.0f - 1.0f) * (gui3d ? 0.15f : 0.08f);
                float oz = gui3d ? (this.random.nextFloat() * 2.0f - 1.0f) * 0.15f : 0.0f;
                poseStack.translate(ox, oy, oz);
            }
            this.itemRenderer.render(stack, ItemDisplayContext.FIXED, false, poseStack, buffer,
                    packedLight, OverlayTexture.NO_OVERLAY, model);
            poseStack.popPose();
        }
        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    private static int getRenderedAmount(ItemStack stack)
    {
        int n = stack.getCount();
        if (n <= 1) return 1;
        if (n <= 16) return 2;
        if (n <= 32) return 3;
        if (n <= 48) return 4;
        return 5;
    }

    @Override
    public ResourceLocation getTextureLocation(ItemEntity entity)
    {
        return null;
    }
}
