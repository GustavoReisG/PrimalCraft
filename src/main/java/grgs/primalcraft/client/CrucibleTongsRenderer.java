package grgs.primalcraft.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import grgs.primalcraft.PrimalCraft;
import grgs.primalcraft.item.CrucibleTongsItem;
import grgs.primalcraft.item.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Flat sprite in the hotbar and inventory. The voxel model is used in the hand,
 * on the ground, and in item frames, with the held jar drawn at the tip.
 */
public class CrucibleTongsRenderer extends BlockEntityWithoutLevelRenderer
{
    public static final ResourceLocation WOODEN_HELD =
            new ResourceLocation(PrimalCraft.MODID, "item/wooden_crucible_tongs_3d");
    public static final ResourceLocation IRON_HELD =
            new ResourceLocation(PrimalCraft.MODID, "item/iron_crucible_tongs_3d");
    public static final ResourceLocation WOODEN_GUI =
            new ResourceLocation(PrimalCraft.MODID, "item/wooden_crucible_tongs_gui");
    public static final ResourceLocation IRON_GUI =
            new ResourceLocation(PrimalCraft.MODID, "item/iron_crucible_tongs_gui");

    private static CrucibleTongsRenderer instance;

    public static CrucibleTongsRenderer getInstance()
    {
        if (instance == null)
        {
            Minecraft mc = Minecraft.getInstance();
            instance = new CrucibleTongsRenderer(mc);
        }
        return instance;
    }

    private CrucibleTongsRenderer(Minecraft mc)
    {
        super(mc.getBlockEntityRenderDispatcher(), mc.getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose,
                             MultiBufferSource buffer, int packedLight, int packedOverlay)
    {
        Minecraft mc = Minecraft.getInstance();
        ItemRenderer itemRenderer = mc.getItemRenderer();
        boolean gui = context == ItemDisplayContext.GUI;
        if (!gui)
        {
            pose.pushPose();
            holdByHandle(context, pose);
        }
        renderModel(itemRenderer, tongsModel(mc, stack, gui), stack, pose, buffer, packedLight, packedOverlay);

        ItemStack jar = CrucibleTongsItem.getHeldJar(stack);
        if (!jar.isEmpty())
        {
            pose.pushPose();
            if (gui)
            {
                pose.translate(0.55f, 0.12f, 0.0f);
                pose.scale(0.45f, 0.45f, 0.45f);
            }
            else
            {
                // Gap between the claw prongs, in the flat voxel model (x, thickness, z).
                // Z is toward the claw tip; pull the jar 1/16 back toward the handle.
                pose.translate(11.5f / 16.0f, 0.5f / 16.0f, 11.5f / 16.0f);
                pose.scale(0.28f, 0.28f, 0.28f);
                pose.translate(-0.5f, 0.0f, -0.5f);
            }
            renderModel(itemRenderer, inventoryModel(mc, jar), jar, pose, buffer, packedLight, packedOverlay);
            pose.popPose();
        }
        if (!gui)
        {
            pose.popPose();
        }
    }

    /**
     * The voxel sheet lies on XZ, handle at low Z and claw at high Z.
     * Stand it up and shift so the handle, not the middle, sits in the grip.
     */
    private static void holdByHandle(ItemDisplayContext context, PoseStack pose)
    {
        float roll = switch (context)
        {
            case FIRST_PERSON_LEFT_HAND, THIRD_PERSON_LEFT_HAND -> -50.0f;
            case GROUND -> 0.0f;
            case FIXED -> 0.0f;
            default -> 50.0f;
        };
        float pitch = switch (context)
        {
            case GROUND, FIXED -> -90.0f;
            case THIRD_PERSON_LEFT_HAND, THIRD_PERSON_RIGHT_HAND -> -75.0f;
            default -> -100.0f;
        };
        float scale = switch (context)
        {
            case GROUND -> 0.4f;
            case FIXED -> 0.55f;
            case THIRD_PERSON_LEFT_HAND, THIRD_PERSON_RIGHT_HAND -> 0.65f;
            default -> 0.9f;
        };
        // After Rx(-90) the handle sits below and behind the model center.
        float shiftX = context == ItemDisplayContext.FIRST_PERSON_LEFT_HAND ? -0.05f : 0.12f;
        float shiftY = context == ItemDisplayContext.GROUND ? 0.2f : 0.05f;
        pose.translate(0.5f + shiftX, 0.5f + shiftY, 0.5f - 0.35f);
        pose.mulPose(Axis.ZP.rotationDegrees(roll));
        pose.mulPose(Axis.XP.rotationDegrees(pitch));
        pose.scale(scale, scale, scale);
        pose.translate(-0.5f, -0.5f, -0.5f);
    }

    private static BakedModel tongsModel(Minecraft mc, ItemStack stack, boolean gui)
    {
        boolean iron = stack.is(ModItems.IRON_CRUCIBLE_TONGS.get());
        ResourceLocation id = gui
                ? (iron ? IRON_GUI : WOODEN_GUI)
                : (iron ? IRON_HELD : WOODEN_HELD);
        return mc.getModelManager().getModel(id);
    }

    private static BakedModel inventoryModel(Minecraft mc, ItemStack stack)
    {
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (id == null)
        {
            return mc.getModelManager().getMissingModel();
        }
        return mc.getModelManager().getModel(new ModelResourceLocation(id, "inventory"));
    }

    private static void renderModel(ItemRenderer itemRenderer, BakedModel model, ItemStack stack,
                                    PoseStack pose, MultiBufferSource buffer, int light, int overlay)
    {
        for (net.minecraft.client.renderer.RenderType renderType : model.getRenderTypes(stack, true))
        {
            VertexConsumer consumer = ItemRenderer.getFoilBufferDirect(buffer, renderType, true, stack.hasFoil());
            itemRenderer.renderModelLists(model, stack, light, overlay, pose, consumer);
        }
    }
}
