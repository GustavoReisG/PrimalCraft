package grgs.primalcraft.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import grgs.primalcraft.PrimalCraft;
import grgs.primalcraft.item.ModTridentItem;
import grgs.primalcraft.item.ModTridentTextures;
import grgs.primalcraft.item.RangedWeaponTier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.TridentModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * In-hand / charge / ground / frame: 3D trident. Inventory GUI only: flat 2D icon.
 * Trident layer is baked lazily — entity model layers are not ready during FMLClientSetup.
 */
public final class ModTridentItemRenderer extends BlockEntityWithoutLevelRenderer
{
    public static final ModTridentItemRenderer INSTANCE = new ModTridentItemRenderer();

    private TridentModel model;

    private ModTridentItemRenderer()
    {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(),
                Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void onResourceManagerReload(ResourceManager resourceManager)
    {
        // Entity layers may still be unavailable on the first reload during early setup.
        tryBakeModel();
    }

    private void tryBakeModel()
    {
        try
        {
            this.model = new TridentModel(
                    Minecraft.getInstance().getEntityModels().bakeLayer(ModelLayers.TRIDENT));
        }
        catch (IllegalArgumentException ignored)
        {
            this.model = null;
        }
    }

    private TridentModel modelOrBake()
    {
        if (this.model == null)
        {
            tryBakeModel();
        }
        return this.model;
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poseStack,
                             MultiBufferSource buffer, int packedLight, int packedOverlay)
    {
        if (context == ItemDisplayContext.GUI)
        {
            renderFlat(stack, poseStack, buffer, packedLight, packedOverlay);
            return;
        }

        TridentModel tridentModel = modelOrBake();
        if (tridentModel == null)
        {
            renderFlat(stack, poseStack, buffer, packedLight, packedOverlay);
            return;
        }

        ResourceLocation texture = entityTexture(stack);
        poseStack.pushPose();
        poseStack.scale(1.0F, -1.0F, -1.0F);
        VertexConsumer consumer = ItemRenderer.getFoilBufferDirect(
                buffer, tridentModel.renderType(texture), false, stack.hasFoil());
        tridentModel.renderToBuffer(poseStack, consumer, packedLight, packedOverlay, 1.0F, 1.0F, 1.0F, 1.0F);
        poseStack.popPose();
    }

    private void renderFlat(ItemStack stack, PoseStack poseStack, MultiBufferSource buffer,
                            int packedLight, int packedOverlay)
    {
        Minecraft mc = Minecraft.getInstance();
        ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (itemId == null)
        {
            return;
        }
        ResourceLocation guiModelId = new ResourceLocation(
                itemId.getNamespace(), "item/" + itemId.getPath() + "_gui");
        BakedModel flat = mc.getModelManager().getModel(guiModelId);
        ItemRenderer itemRenderer = mc.getItemRenderer();
        for (net.minecraft.client.renderer.RenderType renderType : flat.getRenderTypes(stack, true))
        {
            VertexConsumer consumer = ItemRenderer.getFoilBufferDirect(
                    buffer, renderType, true, stack.hasFoil());
            itemRenderer.renderModelLists(flat, stack, packedLight, packedOverlay, poseStack, consumer);
        }
    }

    public static ResourceLocation entityTexture(ItemStack stack)
    {
        if (stack.getItem() instanceof ModTridentItem trident)
        {
            return ModTridentTextures.entityTexture(trident.tier());
        }
        return new ResourceLocation("textures/entity/trident.png");
    }

    public static ResourceLocation entityTexture(RangedWeaponTier tier)
    {
        return ModTridentTextures.entityTexture(tier);
    }

    public static ResourceLocation guiModel(String itemPath)
    {
        return new ResourceLocation(PrimalCraft.MODID, "item/" + itemPath + "_gui");
    }
}
