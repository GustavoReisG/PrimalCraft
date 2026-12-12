package grgs.primalcraft.block;

import grgs.primalcraft.item.ModItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

/** Gem → tool part. Templates listed in the Gem Cutter GUI (stonecutter-style). */
public final class GemCutterRecipes
{
    public record Recipe(Item gem, Item result)
    {
        public ItemStack resultStack()
        {
            return new ItemStack(result);
        }
    }

    private static final List<Recipe> ALL = new ArrayList<>();

    static
    {
        addGem(Items.AMETHYST_SHARD,
                ModItems.AMETHYST_PICKAXE_HEAD.get(),
                ModItems.AMETHYST_AXE_HEAD.get(),
                ModItems.AMETHYST_SHOVEL_HEAD.get(),
                ModItems.AMETHYST_HOE_HEAD.get(),
                ModItems.AMETHYST_BLADE.get(),
                ModItems.AMETHYST_LONGBLADE.get(),
                ModItems.AMETHYST_SWORD_SUPPORT.get(),
                ModItems.AMETHYST_CHISEL_HEAD.get(),
                ModItems.AMETHYST_HAMMER_HEAD.get(),
                ModItems.AMETHYST_ARMOR_PLATE.get(),
                ModItems.AMETHYST_BOW_LIMB.get());
        addGem(Items.DIAMOND,
                ModItems.DIAMOND_PICKAXE_HEAD.get(),
                ModItems.DIAMOND_AXE_HEAD.get(),
                ModItems.DIAMOND_SHOVEL_HEAD.get(),
                ModItems.DIAMOND_HOE_HEAD.get(),
                ModItems.DIAMOND_BLADE.get(),
                ModItems.DIAMOND_LONGBLADE.get(),
                ModItems.DIAMOND_SWORD_SUPPORT.get(),
                ModItems.DIAMOND_CHISEL_HEAD.get(),
                ModItems.DIAMOND_HAMMER_HEAD.get(),
                ModItems.DIAMOND_ARMOR_PLATE.get(),
                ModItems.DIAMOND_BOW_LIMB.get());
    }

    private GemCutterRecipes()
    {
    }

    private static void addGem(Item gem, Item... parts)
    {
        for (Item part : parts)
        {
            ALL.add(new Recipe(gem, part));
        }
    }

    public static List<Recipe> all()
    {
        return List.copyOf(ALL);
    }

    public static List<Recipe> forGem(ItemStack gem)
    {
        if (gem.isEmpty())
        {
            return List.of();
        }
        List<Recipe> out = new ArrayList<>();
        for (Recipe recipe : ALL)
        {
            if (gem.is(recipe.gem()))
            {
                out.add(recipe);
            }
        }
        return out;
    }

    public static boolean isGem(ItemStack stack)
    {
        return !stack.isEmpty() && (stack.is(Items.AMETHYST_SHARD) || stack.is(Items.DIAMOND));
    }
}
