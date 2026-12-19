package grgs.primalcraft.compat.jei;

import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * Workstation-style craft shown in JEI: one or more part slots, a finishing tool/binder slot, and a result.
 * Each input slot may cycle through several alternatives.
 */
public record AssemblyRecipe(
        List<List<ItemStack>> inputs,
        List<ItemStack> finishers,
        ItemStack output,
        boolean consumeFinisher)
{
    public AssemblyRecipe
    {
        inputs = inputs.stream().map(List::copyOf).toList();
        finishers = List.copyOf(finishers);
        output = output.copy();
    }

    /** One fixed stack per input slot. */
    public static AssemblyRecipe of(List<ItemStack> inputs, List<ItemStack> finishers, ItemStack output,
                                    boolean consumeFinisher)
    {
        return new AssemblyRecipe(inputs.stream().map(List::of).toList(), finishers, output, consumeFinisher);
    }

    /** Single input slot cycling through {@code alternatives}; the finisher is a tool (not consumed). */
    public static AssemblyRecipe cycling(List<ItemStack> alternatives, List<ItemStack> finishers, ItemStack output)
    {
        return new AssemblyRecipe(List.of(alternatives), finishers, output, false);
    }
}
