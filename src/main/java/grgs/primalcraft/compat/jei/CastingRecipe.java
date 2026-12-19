package grgs.primalcraft.compat.jei;

import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * Mold casting shown in JEI: raw ore melted in a fired jar, carried by tongs and poured into a fired mold.
 */
public record CastingRecipe(
        ItemStack rawOre,
        List<ItemStack> jars,
        List<ItemStack> tongs,
        ItemStack mold,
        ItemStack output,
        int moltenMb)
{
    public CastingRecipe
    {
        rawOre = rawOre.copy();
        jars = List.copyOf(jars);
        tongs = List.copyOf(tongs);
        mold = mold.copy();
        output = output.copy();
    }
}
