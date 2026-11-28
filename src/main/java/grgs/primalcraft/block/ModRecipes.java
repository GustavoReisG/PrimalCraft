package grgs.primalcraft.block;

import grgs.primalcraft.PrimalCraft;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModRecipes
{
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, PrimalCraft.MODID);

    public static final RegistryObject<RecipeSerializer<WorkStationRecipe>> WORK_STATION =
            SERIALIZERS.register("crafting_special_work_station", () -> WorkStationRecipe.SERIALIZER);

    public static void register(IEventBus bus)
    {
        SERIALIZERS.register(bus);
    }

    private ModRecipes()
    {
    }
}
