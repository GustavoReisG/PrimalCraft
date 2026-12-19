package grgs.primalcraft.compat.jei;

import grgs.primalcraft.PrimalCraft;
import grgs.primalcraft.item.ModItems;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public final class CastingRecipeCategory implements IRecipeCategory<CastingRecipe>
{
    public static final RecipeType<CastingRecipe> TYPE =
            RecipeType.create(PrimalCraft.MODID, "casting", CastingRecipe.class);

    private static final int WIDTH = 144;
    private static final int HEIGHT = 44;
    private static final int SLOT = 18;
    private static final int INPUT_Y = 8;
    private static final int OUTPUT_X = 122;

    private final IDrawable icon;
    private final IDrawable slot;

    public CastingRecipeCategory(IGuiHelper helper)
    {
        this.icon = helper.createDrawableItemStack(new ItemStack(ModItems.IRON_CRUCIBLE_TONGS.get()));
        this.slot = helper.getSlotDrawable();
    }

    @Override
    public RecipeType<CastingRecipe> getRecipeType()
    {
        return TYPE;
    }

    @Override
    public Component getTitle()
    {
        return Component.translatable("jei.primalcraft.casting");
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
    public void setRecipe(IRecipeLayoutBuilder builder, CastingRecipe recipe, IFocusGroup focuses)
    {
        int x = 6;
        builder.addSlot(RecipeIngredientRole.INPUT, x, INPUT_Y)
                .addItemStack(recipe.rawOre())
                .setBackground(slot, -1, -1);
        x += SLOT + 4;
        builder.addSlot(RecipeIngredientRole.CATALYST, x, INPUT_Y)
                .addItemStacks(recipe.jars())
                .setBackground(slot, -1, -1);
        x += SLOT;
        builder.addSlot(RecipeIngredientRole.CATALYST, x, INPUT_Y)
                .addItemStacks(recipe.tongs())
                .setBackground(slot, -1, -1);
        x += SLOT;
        builder.addSlot(RecipeIngredientRole.CATALYST, x, INPUT_Y)
                .addItemStack(recipe.mold())
                .setBackground(slot, -1, -1);

        builder.addSlot(RecipeIngredientRole.OUTPUT, OUTPUT_X, INPUT_Y)
                .addItemStack(recipe.output())
                .setBackground(slot, -1, -1);
    }

    @Override
    public void draw(CastingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics,
                     double mouseX, double mouseY)
    {
        Component text = Component.translatable("jei.primalcraft.casting.molten", recipe.moltenMb());
        guiGraphics.drawString(Minecraft.getInstance().font, text, 6, INPUT_Y + SLOT + 6, 0xFF808080, false);
    }
}
