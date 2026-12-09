package grgs.primalcraft.compat.jei;

import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * Workstation-style craft shown in JEI: one or more part slots, a finishing tool/binder slot, and a result.
 */
public record AssemblyRecipe(
        List<ItemStack> inputs,
        List<ItemStack> finishers,
        ItemStack output,
        boolean consumeFinisher)
{
    public AssemblyRecipe
    {
        inputs = List.copyOf(inputs);
        finishers = List.copyOf(finishers);
        output = output.copy();
    }
}
