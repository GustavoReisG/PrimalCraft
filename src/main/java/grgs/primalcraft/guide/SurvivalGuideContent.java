package grgs.primalcraft.guide;

import grgs.primalcraft.PrimalCraft;
import grgs.primalcraft.item.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

import java.util.ArrayList;
import java.util.List;

/** Ordered survival-guide pages. */
public final class SurvivalGuideContent
{
    public record Page(
            String titleKey,
            String bodyKey,
            ItemStack[] icons,
            boolean photoSlot,
            boolean iconsBelow,
            ResourceLocation image,
            int imageTexW,
            int imageTexH)
    {
        public Page(String titleKey, String bodyKey, ItemStack[] icons)
        {
            this(titleKey, bodyKey, icons, false, false, null, 0, 0);
        }

        public static Page withIconsBelow(String titleKey, String bodyKey, ItemStack[] icons)
        {
            return new Page(titleKey, bodyKey, icons, false, true, null, 0, 0);
        }

        public static Page withPhoto(String titleKey, String bodyKey, ItemStack[] icons,
                                     ResourceLocation image, int imageTexW, int imageTexH)
        {
            return new Page(titleKey, bodyKey, icons, true, false, image, imageTexW, imageTexH);
        }
    }

    private SurvivalGuideContent()
    {
    }

    public static List<Page> pages()
    {
        List<Page> out = new ArrayList<>();

        // 1–9 early flint
        out.add(new Page("primalcraft.guide.t.p1", "primalcraft.guide.p.p1", icons()));
        out.add(new Page("primalcraft.guide.t.p2", "primalcraft.guide.p.p2",
                icons(ModItems.SMALL_STONE.get(), Items.FLINT, Items.STICK)));
        out.add(Page.withPhoto("primalcraft.guide.t.p3", "primalcraft.guide.p.p3", icons(),
                tex("textures/gui/book/iws.png"), 256, 186));
        out.add(new Page("primalcraft.guide.t.p4", "primalcraft.guide.p.p4",
                icons(ModItems.SMALL_STICK.get(), ModItems.FLINT_CHISEL.get())));
        out.add(new Page("primalcraft.guide.t.p5", "primalcraft.guide.p.p5",
                icons(ModItems.FLINT_PLATE.get())));
        out.add(new Page("primalcraft.guide.t.p6", "primalcraft.guide.p.p6",
                icons(ModItems.FLINT_BLADE.get(), ModItems.FLINT_KNIFE.get())));
        out.add(new Page("primalcraft.guide.t.p7", "primalcraft.guide.p.p7",
                icons(ModItems.NATURAL_FIBER.get())));
        out.add(new Page("primalcraft.guide.t.p8", "primalcraft.guide.p.p8",
                icons(Items.STICK, ModItems.FLINT_PICKAXE.get(), ModItems.FLINT_SHOVEL.get(),
                        ModItems.FLINT_AXE.get(), ModItems.FLINT_HOE.get())));
        out.add(Page.withIconsBelow("primalcraft.guide.t.p9", "primalcraft.guide.p.p9",
                icons(ModItems.FLINT_PICKAXE_HEAD.get(), ModItems.FLINT_SHOVEL_HEAD.get(),
                        ModItems.FLINT_AXE_HEAD.get(), ModItems.FLINT_HOE_HEAD.get(),
                        ModItems.FLINT_SWORD_SUPPORT.get(), ModItems.FLINT_LONGBLADE.get())));

        // Pottery / casting setup
        out.add(Page.withPhoto("primalcraft.guide.t.p10", "primalcraft.guide.p.p10",
                icons(ModItems.SMALL_STONE.get(), Items.CLAY, ModItems.FLINT_CHISEL.get()),
                tex("textures/gui/book/potters_bench.png"), 256, 227));
        out.add(Page.withIconsBelow("primalcraft.guide.t.p11", "primalcraft.guide.p.p11",
                icons(ModItems.CLAY_TINY_JAR.get(), ModItems.CLAY_SMALL_JAR.get(),
                        ModItems.CLAY_MEDIUM_JAR.get(), ModItems.CLAY_LARGE_JAR.get(),
                        ModItems.WOODEN_CRUCIBLE_TONGS.get(), ModItems.IRON_CRUCIBLE_TONGS.get())));
        out.add(new Page("primalcraft.guide.t.p12", "primalcraft.guide.p.p12",
                icons(ModItems.CLAY_MOLD.get(), ModItems.FLINT_PICKAXE_HEAD.get(),
                        ModItems.CLAY_MOLD_PICKAXE_HEAD.get())));
        out.add(Page.withPhoto("primalcraft.guide.t.p13", "primalcraft.guide.p.p13",
                icons(Items.CHARCOAL, Items.FLINT_AND_STEEL, Items.FLINT, ModItems.SMALL_STONE.get()),
                tex("textures/gui/book/primal_oven.png"), 256, 224));

        // Copper age onward
        out.add(new Page("primalcraft.guide.t.p14", "primalcraft.guide.p.p14",
                icons(Items.RAW_COPPER, ModItems.FIRED_CLAY_SMALL_JAR.get(),
                        ModItems.COPPER_PICKAXE_HEAD.get())));
        out.add(new Page("primalcraft.guide.t.p15", "primalcraft.guide.p.p15",
                icons(ModItems.COPPER_PICKAXE.get(), ModItems.COPPER_AXE.get(),
                        ModItems.NATURAL_FIBER.get())));
        out.add(new Page("primalcraft.guide.t.p16", "primalcraft.guide.p.p16",
                icons(ModItems.COPPER_HAMMER.get(), ModItems.FINE_DUST.get(), Items.CLAY_BALL)));
        out.add(Page.withPhoto("primalcraft.guide.t.p17", "primalcraft.guide.p.p17",
                icons(ModItems.WORK_STATION.get()),
                tex("textures/gui/book/recipe_work_station.png"), 256, 144));
        out.add(new Page("primalcraft.guide.t.p18", "primalcraft.guide.p.p18",
                icons(ModItems.IRON_PICKAXE_HEAD.get(), ModItems.COPPER_HAMMER.get(),
                        Items.IRON_PICKAXE)));
        out.add(Page.withPhoto("primalcraft.guide.t.p19", "primalcraft.guide.p.p19",
                icons(ModItems.SMELTER.get(), Items.COAL, Items.CHARCOAL),
                tex("textures/gui/book/recipe_smelter.png"), 256, 143));
        out.add(Page.withPhoto("primalcraft.guide.t.p20", "primalcraft.guide.p.p20",
                icons(ModItems.GEM_CUTTER.get(), Items.AMETHYST_SHARD, Items.DIAMOND),
                tex("textures/gui/book/recipe_gem_cutter.png"), 256, 143));
        out.add(new Page("primalcraft.guide.t.p21", "primalcraft.guide.p.p21",
                icons(ModItems.OBSIDIAN_SHARD.get(), ModItems.DIAMOND_CHISEL.get(),
                        ModItems.OBSIDIAN_PICKAXE_HEAD.get())));
        out.add(new Page("primalcraft.guide.t.p22", "primalcraft.guide.p.p22",
                icons(Items.DIAMOND, Items.NETHERITE_INGOT, ModItems.NETHERITE_PICKAXE_HEAD.get())));
        out.add(new Page("primalcraft.guide.t.p23", "primalcraft.guide.p.p23",
                icons(ModItems.AREA_MINING_SMITHING_TEMPLATE.get(), Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE,
                        ModItems.NETHERITE_PICKAXE_HEAD.get(), Items.NETHERITE_PICKAXE)));
        out.add(Page.withIconsBelow("primalcraft.guide.t.p24", "primalcraft.guide.p.p24",
                icons(Items.LEATHER_HELMET, Items.LEATHER_CHESTPLATE,
                        ModItems.COPPER_ARMOR_PLATE.get(), ModItems.COPPER_CHESTPLATE.get(),
                        ModItems.AMETHYST_HELMET.get(), ModItems.OBSIDIAN_CHESTPLATE.get())));
        out.add(Page.withIconsBelow("primalcraft.guide.t.p25", "primalcraft.guide.p.p25",
                icons(Items.SHIELD, ModItems.SMALL_SHIELD.get(),
                        ModItems.COPPER_ARMOR_PLATE.get(), ModItems.COPPER_SHIELD.get(),
                        ModItems.IRON_SMALL_SHIELD.get(), ModItems.DIAMOND_SHIELD.get())));
        out.add(Page.withIconsBelow("primalcraft.guide.t.p26", "primalcraft.guide.p.p26",
                icons(Items.BOW, Items.CROSSBOW, ModItems.COPPER_BOW_LIMB.get(),
                        ModItems.COPPER_BOW.get(), ModItems.IRON_CROSSBOW.get(),
                        ModItems.DIAMOND_BOW.get())));
        out.add(Page.withIconsBelow("primalcraft.guide.t.p27", "primalcraft.guide.p.p27",
                icons(Items.TRIDENT, ModItems.COPPER_BLADE.get(),
                        ModItems.COPPER_TRIDENT.get(), ModItems.IRON_TRIDENT.get(),
                        ModItems.AMETHYST_TRIDENT.get(), ModItems.NETHERITE_TRIDENT.get())));

        return out;
    }

    private static ResourceLocation tex(String path)
    {
        return new ResourceLocation(PrimalCraft.MODID, path);
    }

    private static ItemStack[] icons(ItemLike... items)
    {
        ItemStack[] stacks = new ItemStack[items.length];
        for (int i = 0; i < items.length; i++)
        {
            stacks[i] = new ItemStack(items[i]);
        }
        return stacks;
    }
}
