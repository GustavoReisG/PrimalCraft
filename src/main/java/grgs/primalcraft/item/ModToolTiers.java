package grgs.primalcraft.item;

import grgs.primalcraft.PrimalCraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.common.ForgeTier;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.TierSortingRegistry;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;

/**
 * Progression (weakest → strongest):
 * Flint → Gold → Copper → Iron → Obsidian → Amethyst → Diamond → Netherite
 */
public final class ModToolTiers
{
    private ModToolTiers()
    {
    }

    // level 0 | dura 100 | speed 3.5 | dmg 1.0 | before Gold
    public static final Tier FLINT = TierSortingRegistry.registerTier(
            new ForgeTier(0, 100, 3.5f, 1.0f, 5, Tags.Blocks.NEEDS_WOOD_TOOL,
                    () -> Ingredient.of(modItem("flint_shard"))),
            new ResourceLocation(PrimalCraft.MODID, "flint"),
            List.of(Tiers.WOOD),
            List.of(Tiers.GOLD)
    );

    // level 1 | dura 180 | speed 5.0 | dmg 1.5 | after Gold, before Iron
    public static final Tier COPPER = TierSortingRegistry.registerTier(
            new ForgeTier(1, 180, 5.0f, 1.5f, 8, BlockTags.NEEDS_STONE_TOOL,
                    () -> Ingredient.of(Items.COPPER_INGOT)),
            new ResourceLocation(PrimalCraft.MODID, "copper"),
            List.of(Tiers.GOLD),
            List.of(Tiers.IRON)
    );

    // level 2 | dura 500 | speed 6.5 | dmg 2.0 | after Iron, before Amethyst
    public static final Tier OBSIDIAN = TierSortingRegistry.registerTier(
            new ForgeTier(2, 500, 6.5f, 2.0f, 10, BlockTags.NEEDS_IRON_TOOL,
                    () -> Ingredient.of(modItem("obsidian_shard"))),
            new ResourceLocation(PrimalCraft.MODID, "obsidian"),
            List.of(Tiers.IRON),
            List.of(Tiers.DIAMOND)
    );

    // level 3 | dura 900 | speed 7.5 | dmg 2.5 | after Obsidian, before Diamond
    public static final Tier AMETHYST = TierSortingRegistry.registerTier(
            new ForgeTier(3, 900, 7.5f, 2.5f, 16, BlockTags.NEEDS_DIAMOND_TOOL,
                    () -> Ingredient.of(Items.AMETHYST_SHARD)),
            new ResourceLocation(PrimalCraft.MODID, "amethyst"),
            List.of(OBSIDIAN),
            List.of(Tiers.DIAMOND)
    );

    private static ItemLike modItem(String path)
    {
        return ForgeRegistries.ITEMS.getValue(new ResourceLocation(PrimalCraft.MODID, path));
    }
}
