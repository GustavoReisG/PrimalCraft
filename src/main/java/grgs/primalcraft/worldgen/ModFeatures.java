package grgs.primalcraft.worldgen;

import grgs.primalcraft.PrimalCraft;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModFeatures
{
    public static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(ForgeRegistries.FEATURES, PrimalCraft.MODID);

    public static final RegistryObject<Feature<NoneFeatureConfiguration>> GROUND_SCAVENGE =
            FEATURES.register("ground_scavenge", GroundScavengeFeature::new);

    public static void register(IEventBus eventBus)
    {
        FEATURES.register(eventBus);
    }

    private ModFeatures()
    {
    }
}
