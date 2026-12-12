package grgs.primalcraft.compat.jei;

import grgs.primalcraft.block.GemCutterRecipes;
import grgs.primalcraft.block.WorkStationCrafting;
import grgs.primalcraft.item.ArmorPlating;
import grgs.primalcraft.item.ModItems;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

/** Builds JEI display recipes from in-code assembly / gem-cutter rules. */
public final class JeiRecipeGenerator
{
    private JeiRecipeGenerator()
    {
    }

    public static List<GemCutterRecipes.Recipe> gemCutterRecipes()
    {
        return GemCutterRecipes.all();
    }

    /** Flint / copper assemblies finished on the Improvised Work Station (or Work Station). */
    public static List<AssemblyRecipe> improvisedWorkStationRecipes()
    {
        List<AssemblyRecipe> out = new ArrayList<>();

        out.add(new AssemblyRecipe(
                List.of(new ItemStack(Items.STICK)),
                stoneOrAnyHammer(),
                new ItemStack(ModItems.SMALL_STICK.get()),
                false));

        // Flint tools
        addCordTool(out, Items.STICK, ModItems.FLINT_PICKAXE_HEAD.get(), ModItems.FLINT_PICKAXE.get());
        addCordTool(out, Items.STICK, ModItems.FLINT_AXE_HEAD.get(), ModItems.FLINT_AXE.get());
        addCordTool(out, Items.STICK, ModItems.FLINT_SHOVEL_HEAD.get(), ModItems.FLINT_SHOVEL.get());
        addCordTool(out, Items.STICK, ModItems.FLINT_HOE_HEAD.get(), ModItems.FLINT_HOE.get());
        addStoneTool(out, ModItems.SMALL_STICK.get(), ModItems.FLINT_BLADE.get(), ModItems.FLINT_KNIFE.get());
        addStoneTool(out, ModItems.SMALL_STICK.get(), Items.FLINT, ModItems.FLINT_CHISEL.get());
        addCordSword(out, ModItems.FLINT_LONGBLADE.get(), ModItems.FLINT_SWORD_SUPPORT.get(), ModItems.FLINT_SWORD.get());
        addCordTool(out, Items.STICK, ModItems.FLINT_HAMMER_HEAD.get(), ModItems.FLINT_HAMMER.get());

        // Copper tools
        addCordTool(out, Items.STICK, ModItems.COPPER_PICKAXE_HEAD.get(), ModItems.COPPER_PICKAXE.get());
        addCordTool(out, Items.STICK, ModItems.COPPER_AXE_HEAD.get(), ModItems.COPPER_AXE.get());
        addCordTool(out, Items.STICK, ModItems.COPPER_SHOVEL_HEAD.get(), ModItems.COPPER_SHOVEL.get());
        addCordTool(out, Items.STICK, ModItems.COPPER_HOE_HEAD.get(), ModItems.COPPER_HOE.get());
        addStoneTool(out, ModItems.SMALL_STICK.get(), ModItems.COPPER_BLADE.get(), ModItems.COPPER_KNIFE.get());
        addStoneTool(out, ModItems.SMALL_STICK.get(), ModItems.COPPER_CHISEL_HEAD.get(), ModItems.COPPER_CHISEL.get());
        addCordSword(out, ModItems.COPPER_LONGBLADE.get(), ModItems.COPPER_SWORD_SUPPORT.get(), ModItems.COPPER_SWORD.get());
        addCordTool(out, Items.STICK, ModItems.COPPER_HAMMER_HEAD.get(), ModItems.COPPER_HAMMER.get());
        addCordTool(out, Items.STICK, ModItems.GOLDEN_HAMMER_HEAD.get(), ModItems.GOLDEN_HAMMER.get());
        out.add(new AssemblyRecipe(
                List.of(new ItemStack(ModItems.COPPER_BLADE.get()), new ItemStack(ModItems.COPPER_BLADE.get())),
                cordOrAnyHammer(),
                new ItemStack(ModItems.COPPER_SHEARS.get()),
                true));

        return out;
    }

    /** Iron+ tool assembly and armor plating on the Work Station (finished with a hammer). */
    public static List<AssemblyRecipe> workStationRecipes()
    {
        List<AssemblyRecipe> out = new ArrayList<>();

        addHammerTool(out, Items.STICK, ModItems.IRON_PICKAXE_HEAD.get(), Items.IRON_PICKAXE, WorkStationCrafting.HammerTier.COPPER);
        addHammerTool(out, Items.STICK, ModItems.IRON_AXE_HEAD.get(), Items.IRON_AXE, WorkStationCrafting.HammerTier.COPPER);
        addHammerTool(out, Items.STICK, ModItems.IRON_SHOVEL_HEAD.get(), Items.IRON_SHOVEL, WorkStationCrafting.HammerTier.COPPER);
        addHammerTool(out, Items.STICK, ModItems.IRON_HOE_HEAD.get(), Items.IRON_HOE, WorkStationCrafting.HammerTier.COPPER);
        addHammerTool(out, ModItems.SMALL_STICK.get(), ModItems.IRON_BLADE.get(), ModItems.IRON_KNIFE.get(), WorkStationCrafting.HammerTier.COPPER);
        addHammerTool(out, ModItems.SMALL_STICK.get(), ModItems.IRON_CHISEL_HEAD.get(), ModItems.IRON_CHISEL.get(), WorkStationCrafting.HammerTier.COPPER);
        addHammerSword(out, ModItems.IRON_LONGBLADE.get(), ModItems.IRON_SWORD_SUPPORT.get(), Items.IRON_SWORD, WorkStationCrafting.HammerTier.COPPER);
        addHammerTool(out, Items.STICK, ModItems.IRON_HAMMER_HEAD.get(), ModItems.IRON_HAMMER.get(), WorkStationCrafting.HammerTier.COPPER);

        addHammerTool(out, Items.STICK, ModItems.AMETHYST_PICKAXE_HEAD.get(), ModItems.AMETHYST_PICKAXE.get(), WorkStationCrafting.HammerTier.IRON);
        addHammerTool(out, Items.STICK, ModItems.AMETHYST_AXE_HEAD.get(), ModItems.AMETHYST_AXE.get(), WorkStationCrafting.HammerTier.IRON);
        addHammerTool(out, Items.STICK, ModItems.AMETHYST_SHOVEL_HEAD.get(), ModItems.AMETHYST_SHOVEL.get(), WorkStationCrafting.HammerTier.IRON);
        addHammerTool(out, Items.STICK, ModItems.AMETHYST_HOE_HEAD.get(), ModItems.AMETHYST_HOE.get(), WorkStationCrafting.HammerTier.IRON);
        addHammerTool(out, ModItems.SMALL_STICK.get(), ModItems.AMETHYST_BLADE.get(), ModItems.AMETHYST_KNIFE.get(), WorkStationCrafting.HammerTier.IRON);
        addHammerTool(out, ModItems.SMALL_STICK.get(), ModItems.AMETHYST_CHISEL_HEAD.get(), ModItems.AMETHYST_CHISEL.get(), WorkStationCrafting.HammerTier.IRON);
        addHammerSword(out, ModItems.AMETHYST_LONGBLADE.get(), ModItems.AMETHYST_SWORD_SUPPORT.get(), ModItems.AMETHYST_SWORD.get(), WorkStationCrafting.HammerTier.IRON);
        addHammerTool(out, Items.STICK, ModItems.AMETHYST_HAMMER_HEAD.get(), ModItems.AMETHYST_HAMMER.get(), WorkStationCrafting.HammerTier.IRON);

        addHammerTool(out, Items.STICK, ModItems.OBSIDIAN_PICKAXE_HEAD.get(), ModItems.OBSIDIAN_PICKAXE.get(), WorkStationCrafting.HammerTier.AMETHYST);
        addHammerTool(out, Items.STICK, ModItems.OBSIDIAN_AXE_HEAD.get(), ModItems.OBSIDIAN_AXE.get(), WorkStationCrafting.HammerTier.AMETHYST);
        addHammerTool(out, Items.STICK, ModItems.OBSIDIAN_SHOVEL_HEAD.get(), ModItems.OBSIDIAN_SHOVEL.get(), WorkStationCrafting.HammerTier.AMETHYST);
        addHammerTool(out, Items.STICK, ModItems.OBSIDIAN_HOE_HEAD.get(), ModItems.OBSIDIAN_HOE.get(), WorkStationCrafting.HammerTier.AMETHYST);
        addHammerTool(out, ModItems.SMALL_STICK.get(), ModItems.OBSIDIAN_BLADE.get(), ModItems.OBSIDIAN_KNIFE.get(), WorkStationCrafting.HammerTier.AMETHYST);
        addHammerTool(out, ModItems.SMALL_STICK.get(), ModItems.OBSIDIAN_CHISEL_HEAD.get(), ModItems.OBSIDIAN_CHISEL.get(), WorkStationCrafting.HammerTier.AMETHYST);
        addHammerSword(out, ModItems.OBSIDIAN_LONGBLADE.get(), ModItems.OBSIDIAN_SWORD_SUPPORT.get(), ModItems.OBSIDIAN_SWORD.get(), WorkStationCrafting.HammerTier.AMETHYST);
        addHammerTool(out, Items.STICK, ModItems.OBSIDIAN_HAMMER_HEAD.get(), ModItems.OBSIDIAN_HAMMER.get(), WorkStationCrafting.HammerTier.AMETHYST);

        addHammerTool(out, Items.STICK, ModItems.DIAMOND_PICKAXE_HEAD.get(), Items.DIAMOND_PICKAXE, WorkStationCrafting.HammerTier.OBSIDIAN);
        addHammerTool(out, Items.STICK, ModItems.DIAMOND_AXE_HEAD.get(), Items.DIAMOND_AXE, WorkStationCrafting.HammerTier.OBSIDIAN);
        addHammerTool(out, Items.STICK, ModItems.DIAMOND_SHOVEL_HEAD.get(), Items.DIAMOND_SHOVEL, WorkStationCrafting.HammerTier.OBSIDIAN);
        addHammerTool(out, Items.STICK, ModItems.DIAMOND_HOE_HEAD.get(), Items.DIAMOND_HOE, WorkStationCrafting.HammerTier.OBSIDIAN);
        addHammerTool(out, ModItems.SMALL_STICK.get(), ModItems.DIAMOND_BLADE.get(), ModItems.DIAMOND_KNIFE.get(), WorkStationCrafting.HammerTier.OBSIDIAN);
        addHammerTool(out, ModItems.SMALL_STICK.get(), ModItems.DIAMOND_CHISEL_HEAD.get(), ModItems.DIAMOND_CHISEL.get(), WorkStationCrafting.HammerTier.OBSIDIAN);
        addHammerSword(out, ModItems.DIAMOND_LONGBLADE.get(), ModItems.DIAMOND_SWORD_SUPPORT.get(), Items.DIAMOND_SWORD, WorkStationCrafting.HammerTier.OBSIDIAN);
        addHammerTool(out, Items.STICK, ModItems.DIAMOND_HAMMER_HEAD.get(), ModItems.DIAMOND_HAMMER.get(), WorkStationCrafting.HammerTier.OBSIDIAN);

        addHammerTool(out, Items.STICK, ModItems.NETHERITE_PICKAXE_HEAD.get(), Items.NETHERITE_PICKAXE, WorkStationCrafting.HammerTier.DIAMOND);
        addHammerTool(out, Items.STICK, ModItems.NETHERITE_AXE_HEAD.get(), Items.NETHERITE_AXE, WorkStationCrafting.HammerTier.DIAMOND);
        addHammerTool(out, Items.STICK, ModItems.NETHERITE_SHOVEL_HEAD.get(), Items.NETHERITE_SHOVEL, WorkStationCrafting.HammerTier.DIAMOND);
        addHammerTool(out, Items.STICK, ModItems.NETHERITE_HOE_HEAD.get(), Items.NETHERITE_HOE, WorkStationCrafting.HammerTier.DIAMOND);
        addHammerTool(out, ModItems.SMALL_STICK.get(), ModItems.NETHERITE_BLADE.get(), ModItems.NETHERITE_KNIFE.get(), WorkStationCrafting.HammerTier.DIAMOND);
        addHammerTool(out, ModItems.SMALL_STICK.get(), ModItems.NETHERITE_CHISEL_HEAD.get(), ModItems.NETHERITE_CHISEL.get(), WorkStationCrafting.HammerTier.DIAMOND);
        addHammerSword(out, ModItems.NETHERITE_LONGBLADE.get(), ModItems.NETHERITE_SWORD_SUPPORT.get(), Items.NETHERITE_SWORD, WorkStationCrafting.HammerTier.DIAMOND);
        addHammerTool(out, Items.STICK, ModItems.NETHERITE_HAMMER_HEAD.get(), ModItems.NETHERITE_HAMMER.get(), WorkStationCrafting.HammerTier.DIAMOND);

        addHammerShears(out, ModItems.GOLDEN_BLADE.get(), ModItems.GOLDEN_SHEARS.get(), WorkStationCrafting.HammerTier.COPPER);
        // Iron shears replace vanilla shears and are not craftable.
        addHammerShears(out, ModItems.AMETHYST_BLADE.get(), ModItems.AMETHYST_SHEARS.get(), WorkStationCrafting.HammerTier.IRON);
        addHammerShears(out, ModItems.OBSIDIAN_BLADE.get(), ModItems.OBSIDIAN_SHEARS.get(), WorkStationCrafting.HammerTier.AMETHYST);
        addHammerShears(out, ModItems.DIAMOND_BLADE.get(), ModItems.DIAMOND_SHEARS.get(), WorkStationCrafting.HammerTier.OBSIDIAN);
        addHammerShears(out, ModItems.NETHERITE_BLADE.get(), ModItems.NETHERITE_SHEARS.get(), WorkStationCrafting.HammerTier.DIAMOND);

        addArmorSet(out, ArmorPlating.PlateMaterial.COPPER, ModItems.COPPER_ARMOR_PLATE.get(),
                ModItems.COPPER_HELMET.get(), ModItems.COPPER_CHESTPLATE.get(),
                ModItems.COPPER_LEGGINGS.get(), ModItems.COPPER_BOOTS.get());
        addArmorSet(out, ArmorPlating.PlateMaterial.IRON, ModItems.IRON_ARMOR_PLATE.get(),
                Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS);
        addArmorSet(out, ArmorPlating.PlateMaterial.GOLD, ModItems.GOLDEN_ARMOR_PLATE.get(),
                Items.GOLDEN_HELMET, Items.GOLDEN_CHESTPLATE, Items.GOLDEN_LEGGINGS, Items.GOLDEN_BOOTS);
        addArmorSet(out, ArmorPlating.PlateMaterial.AMETHYST, ModItems.AMETHYST_ARMOR_PLATE.get(),
                ModItems.AMETHYST_HELMET.get(), ModItems.AMETHYST_CHESTPLATE.get(),
                ModItems.AMETHYST_LEGGINGS.get(), ModItems.AMETHYST_BOOTS.get());
        addArmorSet(out, ArmorPlating.PlateMaterial.OBSIDIAN, ModItems.OBSIDIAN_ARMOR_PLATE.get(),
                ModItems.OBSIDIAN_HELMET.get(), ModItems.OBSIDIAN_CHESTPLATE.get(),
                ModItems.OBSIDIAN_LEGGINGS.get(), ModItems.OBSIDIAN_BOOTS.get());
        addArmorSet(out, ArmorPlating.PlateMaterial.DIAMOND, ModItems.DIAMOND_ARMOR_PLATE.get(),
                Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS);
        addArmorSet(out, ArmorPlating.PlateMaterial.NETHERITE, ModItems.NETHERITE_ARMOR_PLATE.get(),
                Items.NETHERITE_HELMET, Items.NETHERITE_CHESTPLATE, Items.NETHERITE_LEGGINGS, Items.NETHERITE_BOOTS);

        addRangedLimb(out, ModItems.COPPER_BOW_LIMB.get(), Items.BOW, ModItems.COPPER_BOW.get(), WorkStationCrafting.HammerTier.COPPER);
        addRangedLimb(out, ModItems.GOLDEN_BOW_LIMB.get(), Items.BOW, ModItems.GOLDEN_BOW.get(), WorkStationCrafting.HammerTier.COPPER);
        addRangedLimb(out, ModItems.IRON_BOW_LIMB.get(), Items.BOW, ModItems.IRON_BOW.get(), WorkStationCrafting.HammerTier.COPPER);
        addRangedLimb(out, ModItems.AMETHYST_BOW_LIMB.get(), Items.BOW, ModItems.AMETHYST_BOW.get(), WorkStationCrafting.HammerTier.IRON);
        addRangedLimb(out, ModItems.DIAMOND_BOW_LIMB.get(), Items.BOW, ModItems.DIAMOND_BOW.get(), WorkStationCrafting.HammerTier.OBSIDIAN);
        addRangedLimb(out, ModItems.OBSIDIAN_BOW_LIMB.get(), Items.BOW, ModItems.OBSIDIAN_BOW.get(), WorkStationCrafting.HammerTier.AMETHYST);
        addRangedLimb(out, ModItems.NETHERITE_BOW_LIMB.get(), Items.BOW, ModItems.NETHERITE_BOW.get(), WorkStationCrafting.HammerTier.DIAMOND);

        addRangedLimb(out, ModItems.COPPER_BOW_LIMB.get(), Items.CROSSBOW, ModItems.COPPER_CROSSBOW.get(), WorkStationCrafting.HammerTier.COPPER);
        addRangedLimb(out, ModItems.GOLDEN_BOW_LIMB.get(), Items.CROSSBOW, ModItems.GOLDEN_CROSSBOW.get(), WorkStationCrafting.HammerTier.COPPER);
        addRangedLimb(out, ModItems.IRON_BOW_LIMB.get(), Items.CROSSBOW, ModItems.IRON_CROSSBOW.get(), WorkStationCrafting.HammerTier.COPPER);
        addRangedLimb(out, ModItems.AMETHYST_BOW_LIMB.get(), Items.CROSSBOW, ModItems.AMETHYST_CROSSBOW.get(), WorkStationCrafting.HammerTier.IRON);
        addRangedLimb(out, ModItems.DIAMOND_BOW_LIMB.get(), Items.CROSSBOW, ModItems.DIAMOND_CROSSBOW.get(), WorkStationCrafting.HammerTier.OBSIDIAN);
        addRangedLimb(out, ModItems.OBSIDIAN_BOW_LIMB.get(), Items.CROSSBOW, ModItems.OBSIDIAN_CROSSBOW.get(), WorkStationCrafting.HammerTier.AMETHYST);
        addRangedLimb(out, ModItems.NETHERITE_BOW_LIMB.get(), Items.CROSSBOW, ModItems.NETHERITE_CROSSBOW.get(), WorkStationCrafting.HammerTier.DIAMOND);

        addTridentUpgrade(out, ModItems.COPPER_BLADE.get(), ModItems.COPPER_TRIDENT.get(), WorkStationCrafting.HammerTier.COPPER);
        addTridentUpgrade(out, ModItems.GOLDEN_BLADE.get(), ModItems.GOLDEN_TRIDENT.get(), WorkStationCrafting.HammerTier.COPPER);
        addTridentUpgrade(out, ModItems.IRON_BLADE.get(), ModItems.IRON_TRIDENT.get(), WorkStationCrafting.HammerTier.COPPER);
        addTridentUpgrade(out, ModItems.AMETHYST_BLADE.get(), ModItems.AMETHYST_TRIDENT.get(), WorkStationCrafting.HammerTier.IRON);
        addTridentUpgrade(out, ModItems.DIAMOND_BLADE.get(), ModItems.DIAMOND_TRIDENT.get(), WorkStationCrafting.HammerTier.OBSIDIAN);
        addTridentUpgrade(out, ModItems.OBSIDIAN_BLADE.get(), ModItems.OBSIDIAN_TRIDENT.get(), WorkStationCrafting.HammerTier.AMETHYST);
        addTridentUpgrade(out, ModItems.NETHERITE_BLADE.get(), ModItems.NETHERITE_TRIDENT.get(), WorkStationCrafting.HammerTier.DIAMOND);

        return out;
    }

    private static void addRangedLimb(List<AssemblyRecipe> out, Item limb, Item base, Item result,
                                      WorkStationCrafting.HammerTier min)
    {
        out.add(new AssemblyRecipe(
                List.of(new ItemStack(base), new ItemStack(limb)),
                hammersAtLeast(min),
                new ItemStack(result),
                false));
    }

    private static void addTridentUpgrade(List<AssemblyRecipe> out, Item blade, Item result,
                                          WorkStationCrafting.HammerTier min)
    {
        out.add(new AssemblyRecipe(
                List.of(new ItemStack(Items.TRIDENT), new ItemStack(blade, 3)),
                hammersAtLeast(min),
                new ItemStack(result),
                false));
    }

    private static void addCordTool(List<AssemblyRecipe> out, Item handle, Item head, Item result)
    {
        out.add(new AssemblyRecipe(
                List.of(new ItemStack(handle), new ItemStack(head)),
                cordOrAnyHammer(),
                new ItemStack(result),
                true));
    }

    private static void addStoneTool(List<AssemblyRecipe> out, Item handle, Item head, Item result)
    {
        out.add(new AssemblyRecipe(
                List.of(new ItemStack(handle), new ItemStack(head)),
                stoneOrAnyHammer(),
                new ItemStack(result),
                true));
    }

    private static void addCordSword(List<AssemblyRecipe> out, Item longblade, Item support, Item result)
    {
        out.add(new AssemblyRecipe(
                List.of(new ItemStack(ModItems.SMALL_STICK.get()), new ItemStack(longblade), new ItemStack(support)),
                cordOrAnyHammer(),
                new ItemStack(result),
                true));
    }

    private static void addHammerTool(List<AssemblyRecipe> out, Item handle, Item head, Item result,
                                      WorkStationCrafting.HammerTier min)
    {
        out.add(new AssemblyRecipe(
                List.of(new ItemStack(handle), new ItemStack(head)),
                hammersAtLeast(min),
                new ItemStack(result),
                false));
    }

    private static void addHammerShears(List<AssemblyRecipe> out, Item blade, Item result,
                                        WorkStationCrafting.HammerTier min)
    {
        out.add(new AssemblyRecipe(
                List.of(new ItemStack(blade), new ItemStack(blade)),
                hammersAtLeast(min),
                new ItemStack(result),
                false));
    }

    private static void addHammerSword(List<AssemblyRecipe> out, Item longblade, Item support, Item result,
                                       WorkStationCrafting.HammerTier min)
    {
        out.add(new AssemblyRecipe(
                List.of(new ItemStack(ModItems.SMALL_STICK.get()), new ItemStack(longblade), new ItemStack(support)),
                hammersAtLeast(min),
                new ItemStack(result),
                false));
    }

    private static void addArmorSet(List<AssemblyRecipe> out, ArmorPlating.PlateMaterial material, Item plate,
                                    Item helmet, Item chest, Item legs, Item boots)
    {
        addArmor(out, Items.LEATHER_HELMET, ArmorItem.Type.HELMET, plate, helmet, material);
        addArmor(out, Items.LEATHER_CHESTPLATE, ArmorItem.Type.CHESTPLATE, plate, chest, material);
        addArmor(out, Items.LEATHER_LEGGINGS, ArmorItem.Type.LEGGINGS, plate, legs, material);
        addArmor(out, Items.LEATHER_BOOTS, ArmorItem.Type.BOOTS, plate, boots, material);
    }

    private static void addArmor(List<AssemblyRecipe> out, Item leather, ArmorItem.Type type, Item plate,
                                 Item result, ArmorPlating.PlateMaterial material)
    {
        int count = ArmorPlating.platesRequired(type);
        out.add(new AssemblyRecipe(
                List.of(new ItemStack(leather), new ItemStack(plate, count)),
                hammersAtLeast(material.minHammer()),
                new ItemStack(result),
                false));
    }

    private static List<ItemStack> cordOrAnyHammer()
    {
        List<ItemStack> list = new ArrayList<>();
        list.add(new ItemStack(ModItems.NATURAL_FIBER.get()));
        list.add(new ItemStack(Items.STRING));
        list.addAll(allHammers());
        return list;
    }

    private static List<ItemStack> stoneOrAnyHammer()
    {
        List<ItemStack> list = new ArrayList<>();
        list.add(new ItemStack(ModItems.SMALL_STONE.get()));
        list.addAll(allHammers());
        return list;
    }

    private static List<ItemStack> allHammers()
    {
        return List.of(
                new ItemStack(ModItems.COPPER_HAMMER.get()),
                new ItemStack(ModItems.GOLDEN_HAMMER.get()),
                new ItemStack(ModItems.IRON_HAMMER.get()),
                new ItemStack(ModItems.AMETHYST_HAMMER.get()),
                new ItemStack(ModItems.OBSIDIAN_HAMMER.get()),
                new ItemStack(ModItems.DIAMOND_HAMMER.get()),
                new ItemStack(ModItems.NETHERITE_HAMMER.get()));
    }

    private static List<ItemStack> hammersAtLeast(WorkStationCrafting.HammerTier min)
    {
        List<ItemStack> list = new ArrayList<>();
        for (ItemStack hammer : allHammers())
        {
            WorkStationCrafting.hammerTierOf(hammer).ifPresent(tier -> {
                if (tier.meets(min))
                {
                    list.add(hammer);
                }
            });
        }
        return list;
    }
}
