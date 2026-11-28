package grgs.primalcraft.inventory;

import grgs.primalcraft.PrimalCraft;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModMenus
{
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, PrimalCraft.MODID);

    public static final RegistryObject<MenuType<SmelterMenu>> SMELTER =
            MENUS.register("smelter", () -> IForgeMenuType.create(SmelterMenu::fromNetwork));

    public static final RegistryObject<MenuType<GemCutterMenu>> GEM_CUTTER =
            MENUS.register("gem_cutter", () -> IForgeMenuType.create(GemCutterMenu::fromNetwork));

    public static void register(IEventBus eventBus)
    {
        MENUS.register(eventBus);
    }

    private ModMenus()
    {
    }
}
