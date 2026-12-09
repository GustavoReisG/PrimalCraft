package grgs.primalcraft.compat.jei;

import grgs.primalcraft.PrimalCraft;
import grgs.primalcraft.block.GemCutterRecipes;
import grgs.primalcraft.block.ModBlocks;
import grgs.primalcraft.client.GemCutterScreen;
import grgs.primalcraft.item.ModItems;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

@JeiPlugin
public final class PrimalCraftJeiPlugin implements IModPlugin
{
    public static final RecipeType<AssemblyRecipe> IMPROVISED_WORK_STATION =
            RecipeType.create(PrimalCraft.MODID, "improvised_work_station", AssemblyRecipe.class);
    public static final RecipeType<AssemblyRecipe> WORK_STATION =
            RecipeType.create(PrimalCraft.MODID, "work_station", AssemblyRecipe.class);

    private static final ResourceLocation UID = new ResourceLocation(PrimalCraft.MODID, "jei_plugin");

    @Override
    public ResourceLocation getPluginUid()
    {
        return UID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration)
    {
        IGuiHelper helper = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(
                new GemCutterRecipeCategory(helper),
                new AssemblyRecipeCategory(
                        helper,
                        IMPROVISED_WORK_STATION,
                        Component.translatable("jei.primalcraft.improvised_work_station"),
                        catalystStack(ModBlocks.IMPROVISED_WORK_STATION.get(), ModItems.SMALL_STONE.get().getDefaultInstance())),
                new AssemblyRecipeCategory(
                        helper,
                        WORK_STATION,
                        Component.translatable("jei.primalcraft.work_station"),
                        new ItemStack(ModItems.WORK_STATION.get())));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration)
    {
        registration.addRecipes(GemCutterRecipeCategory.TYPE, JeiRecipeGenerator.gemCutterRecipes());
        registration.addRecipes(IMPROVISED_WORK_STATION, JeiRecipeGenerator.improvisedWorkStationRecipes());
        registration.addRecipes(WORK_STATION, JeiRecipeGenerator.workStationRecipes());
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration)
    {
        ItemStack iws = catalystStack(ModBlocks.IMPROVISED_WORK_STATION.get(),
                ModItems.SMALL_STONE.get().getDefaultInstance());
        ItemStack workStation = new ItemStack(ModItems.WORK_STATION.get());
        ItemStack gemCutter = new ItemStack(ModItems.GEM_CUTTER.get());

        registration.addRecipeCatalyst(iws, IMPROVISED_WORK_STATION);
        // Work Station can also finish early (IWS-tier) crafts.
        registration.addRecipeCatalyst(workStation, IMPROVISED_WORK_STATION);
        registration.addRecipeCatalyst(workStation, WORK_STATION);
        registration.addRecipeCatalyst(gemCutter, GemCutterRecipeCategory.TYPE);
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration)
    {
        registration.addRecipeClickArea(GemCutterScreen.class, 95, 32, 22, 15, GemCutterRecipeCategory.TYPE);
    }

    /** Prefer the block's item when registered; otherwise fall back (IWS has no BlockItem). */
    private static ItemStack catalystStack(Block block, ItemStack fallback)
    {
        ItemStack stack = new ItemStack(block);
        return stack.isEmpty() ? fallback : stack;
    }
}
