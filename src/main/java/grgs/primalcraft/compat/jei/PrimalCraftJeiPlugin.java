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
import mezz.jei.api.registration.IVanillaCategoryExtensionRegistration;
import grgs.primalcraft.block.WorkStationRecipe;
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
    public static final RecipeType<AssemblyRecipe> KNAPPING =
            RecipeType.create(PrimalCraft.MODID, "knapping", AssemblyRecipe.class);
    public static final RecipeType<AssemblyRecipe> CRUSHING =
            RecipeType.create(PrimalCraft.MODID, "hammer_crushing", AssemblyRecipe.class);
    public static final RecipeType<AssemblyRecipe> POTTERY =
            RecipeType.create(PrimalCraft.MODID, "pottery", AssemblyRecipe.class);
    public static final RecipeType<AssemblyRecipe> FIRING =
            RecipeType.create(PrimalCraft.MODID, "firing", AssemblyRecipe.class);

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
                        new ItemStack(ModItems.WORK_STATION.get())),
                new AssemblyRecipeCategory(
                        helper,
                        KNAPPING,
                        Component.translatable("jei.primalcraft.knapping"),
                        new ItemStack(ModItems.FLINT_PLATE.get())),
                new CastingRecipeCategory(helper),
                new AssemblyRecipeCategory(
                        helper,
                        CRUSHING,
                        Component.translatable("jei.primalcraft.hammer_crushing"),
                        new ItemStack(ModItems.COPPER_HAMMER.get())),
                new AssemblyRecipeCategory(
                        helper,
                        POTTERY,
                        Component.translatable("jei.primalcraft.pottery"),
                        new ItemStack(ModItems.CLAY_LARGE_JAR.get())),
                new AssemblyRecipeCategory(
                        helper,
                        FIRING,
                        Component.translatable("jei.primalcraft.firing"),
                        new ItemStack(ModItems.FIRED_CLAY_LARGE_JAR.get())));
    }

    @Override
    public void registerVanillaCategoryExtensions(IVanillaCategoryExtensionRegistration registration)
    {
        registration.getCraftingCategory().addCategoryExtension(WorkStationRecipe.class,
                recipe -> new WorkStationCraftingExtension(recipe.getId()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration)
    {
        registration.addRecipes(GemCutterRecipeCategory.TYPE, JeiRecipeGenerator.gemCutterRecipes());
        registration.addRecipes(IMPROVISED_WORK_STATION, JeiRecipeGenerator.improvisedWorkStationRecipes());
        registration.addRecipes(WORK_STATION, JeiRecipeGenerator.workStationRecipes());
        registration.addRecipes(KNAPPING, JeiRecipeGenerator.knappingRecipes());
        registration.addRecipes(CastingRecipeCategory.TYPE, JeiRecipeGenerator.castingRecipes());
        registration.addRecipes(CRUSHING, JeiRecipeGenerator.crushingRecipes());
        registration.addRecipes(POTTERY, JeiRecipeGenerator.potteryRecipes());
        registration.addRecipes(FIRING, JeiRecipeGenerator.firingRecipes());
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
        registration.addRecipeCatalyst(iws, KNAPPING);
        registration.addRecipeCatalyst(workStation, KNAPPING);
        registration.addRecipeCatalyst(iws, CastingRecipeCategory.TYPE);
        registration.addRecipeCatalyst(workStation, CastingRecipeCategory.TYPE);
        registration.addRecipeCatalyst(new ItemStack(ModItems.SMELTER.get()), CastingRecipeCategory.TYPE);

        ItemStack pottersBench = catalystStack(ModBlocks.IMPROVISED_POTTERS_BENCH.get(),
                ModItems.SMALL_STONE.get().getDefaultInstance());
        registration.addRecipeCatalyst(pottersBench, POTTERY);
        registration.addRecipeCatalyst(workStation, POTTERY);
        registration.addRecipeCatalyst(iws, POTTERY);

        registration.addRecipeCatalyst(catalystStack(ModBlocks.PRIMAL_OVEN.get(),
                ModItems.SMALL_STONE.get().getDefaultInstance()), FIRING);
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
