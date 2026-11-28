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
 * Flint → Copper → Iron → Amethyst → Diamond → Obsidian → Netherite
 * <p>
 * Harvest: Flint = stone; Copper/Iron = iron; Amethyst/Diamond = diamond;
 * Obsidian/Netherite = netherite (end-game).
 */
public final class ModToolTiers
{
    private ModToolTiers()
    {
    }

    // stone (1)
    public static final Tier FLINT = TierSortingRegistry.registerTier(
            new ForgeTier(1, 100, 3.5f, 1.0f, 5, BlockTags.NEEDS_STONE_TOOL,
                    () -> Ingredient.of(modItem("flint_plate"))),
            new ResourceLocation(PrimalCraft.MODID, "flint"),
            List.of(Tiers.WOOD),
            List.of()
    );

    // iron (2)
    public static final Tier COPPER = TierSortingRegistry.registerTier(
            new ForgeTier(2, 180, 5.0f, 1.5f, 8, BlockTags.NEEDS_IRON_TOOL,
                    () -> Ingredient.of(Items.COPPER_INGOT)),
            new ResourceLocation(PrimalCraft.MODID, "copper"),
            List.of(FLINT),
            List.of(Tiers.IRON)
    );

    // diamond (3) — after Iron, before Diamond
    public static final Tier AMETHYST = TierSortingRegistry.registerTier(
            new ForgeTier(3, 900, 7.5f, 2.5f, 16, BlockTags.NEEDS_DIAMOND_TOOL,
                    () -> Ingredient.of(Items.AMETHYST_SHARD)),
            new ResourceLocation(PrimalCraft.MODID, "amethyst"),
            List.of(Tiers.IRON),
            List.of(Tiers.DIAMOND)
    );

    // netherite (4) — after Diamond, before Netherite
    public static final Tier OBSIDIAN = TierSortingRegistry.registerTier(
            new ForgeTier(4, 500, 6.5f, 2.0f, 10, Tags.Blocks.NEEDS_NETHERITE_TOOL,
                    () -> Ingredient.of(modItem("obsidian_shard"))),
            new ResourceLocation(PrimalCraft.MODID, "obsidian"),
            List.of(Tiers.DIAMOND),
            List.of(Tiers.NETHERITE)
    );

    private static ItemLike modItem(String path)
    {
        return ForgeRegistries.ITEMS.getValue(new ResourceLocation(PrimalCraft.MODID, path));
    }
}
