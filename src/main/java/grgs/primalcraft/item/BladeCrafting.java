package grgs.primalcraft.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Maps a knapped blade item to the finished knife crafted on a tiny stick.
 */
public final class BladeCrafting
{
    private static final Map<Item, Item> BLADE_TO_KNIFE = new HashMap<>();

    private BladeCrafting()
    {
    }

    public static void bootstrap()
    {
        BLADE_TO_KNIFE.clear();
        put(ModItems.FLINT_BLADE.get(), ModItems.FLINT_KNIFE.get());
        put(ModItems.OBSIDIAN_BLADE.get(), ModItems.OBSIDIAN_KNIFE.get());
        put(ModItems.COPPER_BLADE.get(), ModItems.COPPER_KNIFE.get());
        put(ModItems.AMETHYST_BLADE.get(), ModItems.AMETHYST_KNIFE.get());
        put(ModItems.IRON_BLADE.get(), ModItems.IRON_KNIFE.get());
        put(ModItems.GOLDEN_BLADE.get(), ModItems.GOLDEN_KNIFE.get());
        put(ModItems.DIAMOND_BLADE.get(), ModItems.DIAMOND_KNIFE.get());
        put(ModItems.NETHERITE_BLADE.get(), ModItems.NETHERITE_KNIFE.get());
    }

    private static void put(Item blade, Item knife)
    {
        BLADE_TO_KNIFE.put(blade, knife);
    }

    public static boolean isBlade(ItemStack stack)
    {
        return !stack.isEmpty() && BLADE_TO_KNIFE.containsKey(stack.getItem());
    }

    public static Optional<ItemStack> knifeFor(ItemStack blade)
    {
        Item knife = BLADE_TO_KNIFE.get(blade.getItem());
        return knife == null ? Optional.empty() : Optional.of(new ItemStack(knife));
    }
}
