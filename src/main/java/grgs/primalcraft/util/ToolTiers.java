package grgs.primalcraft.util;

import grgs.primalcraft.item.ModToolTiers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Tier;
import net.minecraftforge.common.TierSortingRegistry;

/** Tool checks shared by stone pile / improvised work station. */
public final class ToolTiers
{
    private ToolTiers()
    {
    }

    /** True for a pickaxe at flint tier or better. */
    public static boolean isFlintOrBetterPickaxe(ItemStack stack)
    {
        if (stack.isEmpty() || !(stack.getItem() instanceof PickaxeItem pickaxe))
        {
            return false;
        }
        Tier tier = pickaxe.getTier();
        return !TierSortingRegistry.getTiersLowerThan(ModToolTiers.FLINT).contains(tier);
    }
}
