package grgs.primalcraft.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Maps a chisel head part to the finished chisel (IWS: small stick + head + stone). */
public final class ChiselCrafting
{
    private static final Map<Item, Item> HEAD_TO_CHISEL = new HashMap<>();

    private ChiselCrafting()
    {
    }

    public static void bootstrap()
    {
        HEAD_TO_CHISEL.clear();
        put(ModItems.FLINT_CHISEL_HEAD.get(), ModItems.FLINT_CHISEL.get());
        put(ModItems.COPPER_CHISEL_HEAD.get(), ModItems.COPPER_CHISEL.get());
        put(ModItems.IRON_CHISEL_HEAD.get(), ModItems.IRON_CHISEL.get());
        put(ModItems.GOLDEN_CHISEL_HEAD.get(), ModItems.GOLDEN_CHISEL.get());
        put(ModItems.AMETHYST_CHISEL_HEAD.get(), ModItems.AMETHYST_CHISEL.get());
        put(ModItems.DIAMOND_CHISEL_HEAD.get(), ModItems.DIAMOND_CHISEL.get());
        put(ModItems.OBSIDIAN_CHISEL_HEAD.get(), ModItems.OBSIDIAN_CHISEL.get());
        put(ModItems.NETHERITE_CHISEL_HEAD.get(), ModItems.NETHERITE_CHISEL.get());
    }

    private static void put(Item head, Item chisel)
    {
        HEAD_TO_CHISEL.put(head, chisel);
    }

    public static boolean isChiselHead(ItemStack stack)
    {
        return !stack.isEmpty() && HEAD_TO_CHISEL.containsKey(stack.getItem());
    }

    public static Optional<ItemStack> chiselFor(ItemStack head)
    {
        Item chisel = HEAD_TO_CHISEL.get(head.getItem());
        return chisel == null ? Optional.empty() : Optional.of(new ItemStack(chisel));
    }
}
