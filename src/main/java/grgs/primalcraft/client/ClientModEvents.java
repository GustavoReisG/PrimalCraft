package grgs.primalcraft.client;

import grgs.primalcraft.PrimalCraft;
import grgs.primalcraft.block.entity.ModBlockEntities;
import grgs.primalcraft.inventory.ModMenus;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SwordItem;
import grgs.primalcraft.item.KnifeItem;
import grgs.primalcraft.item.ModBowItem;
import grgs.primalcraft.item.ModCrossbowItem;
import grgs.primalcraft.item.ModItems;
import grgs.primalcraft.item.ModShieldItem;
import grgs.primalcraft.item.ModTridentItem;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.CrossbowItem;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.event.RegisterItemDecorationsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.registries.ForgeRegistries;

/** Ensures client BER classes are loaded and registered. */
@Mod.EventBusSubscriber(modid = PrimalCraft.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientModEvents
{
    private ClientModEvents()
    {
    }

    @SubscribeEvent
    public static void registerReloadListeners(RegisterClientReloadListenersEvent event)
    {
        event.registerReloadListener(ClayMoldColors.listener());
        event.registerReloadListener(ObsidianPlateColors.listener());
        event.registerReloadListener(ModTridentItemRenderer.INSTANCE);
    }

    @SubscribeEvent
    public static void registerItemDecorations(RegisterItemDecorationsEvent event)
    {
        ArmorPlatingBarDecorator bar = new ArmorPlatingBarDecorator();
        event.register(Items.LEATHER_HELMET, bar);
        event.register(Items.LEATHER_CHESTPLATE, bar);
        event.register(Items.LEATHER_LEGGINGS, bar);
        event.register(Items.LEATHER_BOOTS, bar);

        ShieldPlatingBarDecorator shieldPlateBar = new ShieldPlatingBarDecorator();
        event.register(Items.SHIELD, shieldPlateBar);
        event.register(ModItems.SMALL_SHIELD.get(), shieldPlateBar);

        AreaMiningDecorator areaMining = new AreaMiningDecorator();
        for (Item item : ForgeRegistries.ITEMS)
        {
            if (item instanceof KnifeItem)
            {
                continue;
            }
            if (item instanceof PickaxeItem || item instanceof ShovelItem || item instanceof AxeItem
                    || item instanceof HoeItem || item instanceof ShearsItem || item instanceof SwordItem)
            {
                event.register(item, areaMining);
            }
        }
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event)
    {
        event.registerEntityRenderer(EntityType.ITEM, FlatItemEntityRenderer::new);
        event.registerEntityRenderer(EntityType.TRIDENT, ModThrownTridentRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.FLINT_PLATE.get(), FlintShardRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.STONE_PILE.get(), StoneStationRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.IMPROVISED_WORK_STATION.get(),
                ImprovisedWorkStationRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.WORK_STATION.get(), WorkStationRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.PRIMAL_OVEN.get(), PrimalOvenRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.IMPROVISED_POTTERS_BENCH.get(),
                ImprovisedPottersBenchRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.CLAY_BLOCK.get(), ClayBlockRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.FIRED_CLAY_JAR.get(), FiredClayJarRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.CLAY_MOLD.get(), ClayMoldRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.FIRED_CLAY_MOLD.get(), ClayMoldRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.SMELTER.get(), SmelterRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.GEM_CUTTER.get(), GemCutterRenderer::new);
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event)
    {
        event.enqueueWork(() -> {
            MenuScreens.register(ModMenus.SMELTER.get(), SmelterScreen::new);
            MenuScreens.register(ModMenus.GEM_CUTTER.get(), GemCutterScreen::new);
            for (Item item : ForgeRegistries.ITEMS)
            {
                if (item instanceof ModShieldItem)
                {
                    registerShieldBlocking(item);
                }
                if (item instanceof ModBowItem)
                {
                    registerBowPull(item);
                }
                if (item instanceof ModCrossbowItem)
                {
                    registerCrossbowPredicates(item);
                }
                if (item instanceof ModTridentItem)
                {
                    registerTridentThrowing(item);
                }
            }
        });
    }

    private static void registerTridentThrowing(Item item)
    {
        ItemProperties.register(item, new ResourceLocation("throwing"),
                (stack, level, entity, seed) ->
                        entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F);
    }

    private static void registerShieldBlocking(Item item)
    {
        ItemProperties.register(item, new ResourceLocation(PrimalCraft.MODID, "blocking"),
                (stack, level, entity, seed) ->
                        entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F);
    }

    private static void registerBowPull(Item item)
    {
        ItemProperties.register(item, new ResourceLocation("pulling"),
                (stack, level, entity, seed) ->
                        entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F);
        ItemProperties.register(item, new ResourceLocation("pull"), (stack, level, entity, seed) -> {
            if (entity == null || !entity.isUsingItem() || entity.getUseItem() != stack)
            {
                return 0.0F;
            }
            return (stack.getUseDuration() - entity.getUseItemRemainingTicks()) / 20.0F;
        });
    }

    private static void registerCrossbowPredicates(Item item)
    {
        ItemProperties.register(item, new ResourceLocation("pulling"),
                (stack, level, entity, seed) ->
                        entity != null && entity.isUsingItem() && entity.getUseItem() == stack
                                && !CrossbowItem.isCharged(stack) ? 1.0F : 0.0F);
        ItemProperties.register(item, new ResourceLocation("pull"), (stack, level, entity, seed) -> {
            if (entity == null || !entity.isUsingItem() || entity.getUseItem() != stack
                    || CrossbowItem.isCharged(stack))
            {
                return 0.0F;
            }
            int charge = CrossbowItem.getChargeDuration(stack);
            return charge == 0 ? 0.0F
                    : (float) (stack.getUseDuration() - entity.getUseItemRemainingTicks()) / (float) charge;
        });
        ItemProperties.register(item, new ResourceLocation("charged"),
                (stack, level, entity, seed) -> CrossbowItem.isCharged(stack) ? 1.0F : 0.0F);
        ItemProperties.register(item, new ResourceLocation("firework"),
                (stack, level, entity, seed) -> CrossbowItem.containsChargedProjectile(stack, Items.FIREWORK_ROCKET)
                        ? 1.0F : 0.0F);
    }

    @SubscribeEvent
    public static void registerAdditionalModels(ModelEvent.RegisterAdditional event)
    {
        event.register(PrimalOvenRenderer.COAL_MODEL_ID);
        event.register(SmelterRenderer.COAL_PILE_MODEL);
        event.register(SmelterRenderer.FIRED_COAL_PILE_MODEL);
        event.register(GemCutterRenderer.SPIN_MODEL_ID);
        event.register(CrucibleTongsRenderer.WOODEN_HELD);
        event.register(CrucibleTongsRenderer.IRON_HELD);
        event.register(CrucibleTongsRenderer.WOODEN_GUI);
        event.register(CrucibleTongsRenderer.IRON_GUI);
        for (String prefix : new String[]{
                "copper", "golden", "iron", "amethyst", "obsidian", "diamond", "netherite"})
        {
            event.register(new ResourceLocation(PrimalCraft.MODID, "item/" + prefix + "_trident_gui"));
        }
    }

    @SubscribeEvent
    public static void onModelBake(ModelEvent.BakingCompleted event)
    {
        BakedModel coal = event.getModels().get(PrimalOvenRenderer.COAL_MODEL_ID);
        if (coal != null)
        {
            PrimalOvenRenderer.setCoalModel(coal);
        }
        BakedModel coalPile = event.getModels().get(SmelterRenderer.COAL_PILE_MODEL);
        if (coalPile != null)
        {
            SmelterRenderer.setCoalPile(coalPile);
        }
        BakedModel firedCoalPile = event.getModels().get(SmelterRenderer.FIRED_COAL_PILE_MODEL);
        if (firedCoalPile != null)
        {
            SmelterRenderer.setFiredCoalPile(firedCoalPile);
        }
        BakedModel gemSpin = event.getModels().get(GemCutterRenderer.SPIN_MODEL_ID);
        if (gemSpin != null)
        {
            GemCutterRenderer.setSpinModel(gemSpin);
        }
    }

    @SubscribeEvent
    public static void onModifyBaking(ModelEvent.ModifyBakingResult event)
    {
        for (String facing : new String[]{"north", "south", "east", "west"})
        {
            ModelResourceLocation loc = new ModelResourceLocation(
                    new ResourceLocation(PrimalCraft.MODID, "work_station"), "facing=" + facing);
            BakedModel old = event.getModels().get(loc);
            if (old != null)
            {
                event.getModels().put(loc, new WorkStationDynamicModel(old));
            }
        }
        ModelResourceLocation inventory = new ModelResourceLocation(
                new ResourceLocation(PrimalCraft.MODID, "work_station"), "inventory");
        BakedModel inv = event.getModels().get(inventory);
        if (inv != null)
        {
            event.getModels().put(inventory, new WorkStationDynamicModel(inv));
        }
    }
}
