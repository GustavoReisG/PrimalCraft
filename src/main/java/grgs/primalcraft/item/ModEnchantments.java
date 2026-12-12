package grgs.primalcraft.item;

import grgs.primalcraft.PrimalCraft;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEnchantments
{
    public static final DeferredRegister<Enchantment> ENCHANTMENTS =
            DeferredRegister.create(ForgeRegistries.ENCHANTMENTS, PrimalCraft.MODID);

    /** Trident thrust without rain/water (Riptide-like). */
    public static final RegistryObject<Enchantment> SURGE =
            ENCHANTMENTS.register("surge", TridentSurgeEnchantment::new);

    private ModEnchantments()
    {
    }

    public static void register(IEventBus bus)
    {
        ENCHANTMENTS.register(bus);
    }
}
