package grgs.primalcraft.item;

import grgs.primalcraft.PrimalCraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModCreativeTabs
{
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, PrimalCraft.MODID);

    public static final RegistryObject<CreativeModeTab> PRIMALCRAFT_TAB = CREATIVE_MODE_TABS.register("primalcraft_tab",
            () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(ModItems.FLINT_SHARD.get()))
                    .title(Component.translatable("itemGroup.primalcraft"))
                    .displayItems((parameters, output) -> {
                        for (RegistryObject<Item> entry : ModItems.ITEMS.getEntries())
                        {
                            output.accept(entry.get());
                        }
                    })
                    .build());

    public static void register(IEventBus eventBus)
    {
        CREATIVE_MODE_TABS.register(eventBus);
    }

    private ModCreativeTabs()
    {
    }
}
