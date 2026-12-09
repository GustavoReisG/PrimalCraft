package grgs.primalcraft.item;

import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Replaces vanilla {@link Items#SHEARS} with {@link ModItems#IRON_SHEARS}. */
public final class VanillaShearsReplace
{
    private VanillaShearsReplace()
    {
    }

    public static boolean isVanillaShears(ItemStack stack)
    {
        return !stack.isEmpty() && stack.is(Items.SHEARS);
    }

    /** Same count / damage / NBT, iron shears item. */
    public static ItemStack toIron(ItemStack vanilla)
    {
        ItemStack iron = new ItemStack(ModItems.IRON_SHEARS.get(), vanilla.getCount());
        if (vanilla.hasTag())
        {
            iron.setTag(vanilla.getTag().copy());
        }
        return iron;
    }

    public static void replaceInInventory(Player player)
    {
        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++)
        {
            ItemStack stack = inv.getItem(i);
            if (isVanillaShears(stack))
            {
                inv.setItem(i, toIron(stack));
            }
        }
    }

    public static void replaceItemEntity(ItemEntity entity)
    {
        ItemStack stack = entity.getItem();
        if (isVanillaShears(stack))
        {
            entity.setItem(toIron(stack));
        }
    }
}
