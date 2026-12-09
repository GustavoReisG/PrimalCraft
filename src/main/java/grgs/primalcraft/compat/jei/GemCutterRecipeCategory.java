package grgs.primalcraft.compat.jei;

import grgs.primalcraft.block.GemCutterRecipes;
import grgs.primalcraft.item.ModItems;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public final class GemCutterRecipeCategory implements IRecipeCategory<GemCutterRecipes.Recipe>
{
    public static final RecipeType<GemCutterRecipes.Recipe> TYPE =
            RecipeType.create("primalcraft", "gem_cutter", GemCutterRecipes.Recipe.class);

    private static final int WIDTH = 82;
    private static final int HEIGHT = 44;

    private final IDrawable icon;
    private final IDrawable slot;

    public GemCutterRecipeCategory(IGuiHelper helper)
    {
        this.icon = helper.createDrawableItemStack(new ItemStack(ModItems.GEM_CUTTER.get()));
        this.slot = helper.getSlotDrawable();
    }

    @Override
    public RecipeType<GemCutterRecipes.Recipe> getRecipeType()
    {
        return TYPE;
    }

    @Override
    public Component getTitle()
    {
        return Component.translatable("jei.primalcraft.gem_cutter");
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
    public void setRecipe(IRecipeLayoutBuilder builder, GemCutterRecipes.Recipe recipe, IFocusGroup focuses)
    {
        builder.addSlot(RecipeIngredientRole.INPUT, 10, 13)
                .addItemStack(new ItemStack(recipe.gem()))
                .setBackground(slot, -1, -1);
        builder.addSlot(RecipeIngredientRole.OUTPUT, 54, 13)
                .addItemStack(recipe.resultStack())
                .setBackground(slot, -1, -1);
    }
}
