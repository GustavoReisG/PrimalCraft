package grgs.primalcraft;

import com.mojang.logging.LogUtils;
import grgs.primalcraft.block.ModBlocks;
import grgs.primalcraft.block.ModRecipes;
import grgs.primalcraft.block.entity.ModBlockEntities;
import grgs.primalcraft.fire.CharredLogBurning;
import grgs.primalcraft.item.BladeCrafting;
import grgs.primalcraft.item.ChiselCrafting;
import grgs.primalcraft.inventory.ModMenus;
import grgs.primalcraft.item.ModAttributes;
import grgs.primalcraft.item.ModCreativeTabs;
import grgs.primalcraft.item.ModEnchantments;
import grgs.primalcraft.item.ModItems;
import grgs.primalcraft.knapping.KnappingPatternReloadListener;
import grgs.primalcraft.knapping.KnappingPatternsBootstrap;
import grgs.primalcraft.network.ModNetwork;
import grgs.primalcraft.worldgen.ModFeatures;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(PrimalCraft.MODID)
public class PrimalCraft
{
    public static final String MODID = "primalcraft";
    private static final Logger LOGGER = LogUtils.getLogger();

    public PrimalCraft(FMLJavaModLoadingContext context)
    {
        IEventBus modEventBus = context.getModEventBus();

        ModBlocks.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModRecipes.register(modEventBus);
        ModItems.register(modEventBus);
        ModEnchantments.register(modEventBus);
        ModAttributes.register(modEventBus);
        ModCreativeTabs.register(modEventBus);
        ModFeatures.register(modEventBus);
        ModMenus.register(modEventBus);

        modEventBus.addListener(this::commonSetup);
        MinecraftForge.EVENT_BUS.register(this);

        context.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    private void commonSetup(final FMLCommonSetupEvent event)
    {
        event.enqueueWork(() -> {
            KnappingPatternsBootstrap.registerAll();
            ChiselCrafting.bootstrap();
            BladeCrafting.bootstrap();
            ModNetwork.register();
        });
        LOGGER.info("PrimalCraft loaded");
    }

    @SubscribeEvent
    public void onAddReloadListeners(AddReloadListenerEvent event)
    {
        event.addListener(new KnappingPatternReloadListener());
    }

    @SubscribeEvent
    public void onServerAboutToStart(ServerAboutToStartEvent event)
    {
        // Tags are bound; stop vanilla FireBlock from deleting logs.
        CharredLogBurning.disableVanillaLogBurnout();
    }
}
