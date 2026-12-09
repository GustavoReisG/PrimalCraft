package grgs.primalcraft.item;

import grgs.primalcraft.PrimalCraft;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

/** Mod-bus item hooks (creative tabs, etc.). */
@Mod.EventBusSubscriber(modid = PrimalCraft.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ModItemEvents
{
    private ModItemEvents()
    {
    }

    /** Hide replaced vanilla items from creative tabs. */
    @SubscribeEvent
    public static void onBuildCreativeTabs(BuildCreativeModeTabContentsEvent event)
    {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES)
        {
            removeMatching(event, Items.SHEARS);
        }
    }

    private static void removeMatching(BuildCreativeModeTabContentsEvent event, net.minecraft.world.item.Item item)
    {
        List<ItemStack> remove = new ArrayList<>();
        for (var entry : event.getEntries())
        {
            if (entry.getKey().is(item))
            {
                remove.add(entry.getKey());
            }
        }
        for (ItemStack stack : remove)
        {
            event.getEntries().remove(stack);
        }
    }
}
