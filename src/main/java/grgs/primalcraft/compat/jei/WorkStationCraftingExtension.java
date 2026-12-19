package grgs.primalcraft.compat.jei;

import grgs.primalcraft.block.WorkStationLogs;
import grgs.primalcraft.item.WorkStationBlockItem;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.ingredient.ICraftingGridHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.extensions.vanilla.crafting.ICraftingCategoryExtension;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

import java.util.ArrayList;
import java.util.List;

/**
 * Shows the special work-station recipe in the crafting category, cycling every log type
 * with the matching work station as output.
 */
public final class WorkStationCraftingExtension implements ICraftingCategoryExtension
{
    private final ResourceLocation id;

    public WorkStationCraftingExtension(ResourceLocation id)
    {
        this.id = id;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, ICraftingGridHelper craftingGridHelper, IFocusGroup focuses)
    {
        List<ItemStack> logs = new ArrayList<>();
        List<ItemStack> stations = new ArrayList<>();
        for (Block log : WorkStationLogs.allLogs())
        {
            ItemStack logStack = new ItemStack(log);
            if (logStack.isEmpty())
            {
                continue;
            }
            logs.add(logStack);
            stations.add(WorkStationBlockItem.create(log));
        }

        List<ItemStack> slab = List.of(new ItemStack(Items.SMOOTH_STONE_SLAB));
        List<List<ItemStack>> grid = List.of(
                slab, slab, slab,
                logs, List.of(), logs,
                logs, List.of(), logs);

        List<IRecipeSlotBuilder> inputs = craftingGridHelper.createAndSetInputs(builder, grid, 3, 3);
        IRecipeSlotBuilder output = craftingGridHelper.createAndSetOutputs(builder, stations);

        builder.createFocusLink(inputs.get(3), inputs.get(5), inputs.get(6), inputs.get(8), output);
    }

    @Override
    public ResourceLocation getRegistryName()
    {
        return id;
    }

    @Override
    public int getWidth()
    {
        return 3;
    }

    @Override
    public int getHeight()
    {
        return 3;
    }
}
