package grgs.primalcraft.item;

import grgs.primalcraft.PrimalCraft;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraftforge.event.entity.EntityAttributeModificationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Player attributes for shield scaling.
 * CraftLevel (or any RPG mod) can add modifiers to these — no hard dependency.
 */
@Mod.EventBusSubscriber(modid = PrimalCraft.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ModAttributes
{
    public static final DeferredRegister<Attribute> ATTRIBUTES =
            DeferredRegister.create(ForgeRegistries.ATTRIBUTES, PrimalCraft.MODID);

    /** Flat bonus added to shield integrity max HP (on top of % of player max health). */
    public static final RegistryObject<Attribute> SHIELD_INTEGRITY = ATTRIBUTES.register(
            "shield_integrity",
            () -> new RangedAttribute("attribute.primalcraft.shield_integrity", 0.0D, 0.0D, 2048.0D)
                    .setSyncable(true));

    /** Bonus to integrity health fraction (0.05 = +5% of player max health). */
    public static final RegistryObject<Attribute> SHIELD_ABSORB = ATTRIBUTES.register(
            "shield_absorb",
            () -> new RangedAttribute("attribute.primalcraft.shield_absorb", 0.0D, -1.0D, 1.0D)
                    .setSyncable(true));

    private ModAttributes()
    {
    }

    public static void register(IEventBus bus)
    {
        ATTRIBUTES.register(bus);
    }

    @SubscribeEvent
    public static void onEntityAttributeModification(EntityAttributeModificationEvent event)
    {
        event.add(EntityType.PLAYER, SHIELD_INTEGRITY.get());
        event.add(EntityType.PLAYER, SHIELD_ABSORB.get());
    }
}
