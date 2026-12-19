package grgs.primalcraft.compat.jei;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public final class AssemblyRecipeCategory implements IRecipeCategory<AssemblyRecipe>
{
    private static final int WIDTH = 144;
    private static final int HEIGHT = 44;
    private static final int SLOT = 18;
    private static final int INPUT_Y = 13;
    private static final int OUTPUT_X = 122;

    private final RecipeType<AssemblyRecipe> type;
    private final Component title;
    private final IDrawable icon;
    private final IDrawable slot;

    public AssemblyRecipeCategory(IGuiHelper helper, RecipeType<AssemblyRecipe> type, Component title, ItemStack iconStack)
    {
        this.type = type;
        this.title = title;
        this.icon = helper.createDrawableItemStack(iconStack);
        this.slot = helper.getSlotDrawable();
    }

    @Override
    public RecipeType<AssemblyRecipe> getRecipeType()
    {
        return type;
    }

    @Override
    public Component getTitle()
    {
        return title;
    }

    @Override
    public int getWidth()
    {
        return WIDTH;
    }

    @Override
    public int getHeight()
    {
        return HEIGHT;
    }

    @Override
    public IDrawable getIcon()
    {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, AssemblyRecipe recipe, IFocusGroup focuses)
    {
        int inputs = recipe.inputs().size();
        int startX = 6;
        for (int i = 0; i < inputs; i++)
        {
            builder.addSlot(RecipeIngredientRole.INPUT, startX + i * SLOT, INPUT_Y)
                    .addItemStacks(recipe.inputs().get(i))
                    .setBackground(slot, -1, -1);
        }

        int finisherX = startX + inputs * SLOT + 4;
        RecipeIngredientRole finisherRole = recipe.consumeFinisher()
                ? RecipeIngredientRole.INPUT
                : RecipeIngredientRole.CATALYST;
        builder.addSlot(finisherRole, finisherX, INPUT_Y)
                .addItemStacks(recipe.finishers())
                .setBackground(slot, -1, -1);

        builder.addSlot(RecipeIngredientRole.OUTPUT, OUTPUT_X, INPUT_Y)
                .addItemStack(recipe.output())
                .setBackground(slot, -1, -1);
    }
}
