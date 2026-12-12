package grgs.primalcraft.item;

import grgs.primalcraft.PrimalCraft;
import net.minecraft.resources.ResourceLocation;

/** Shared trident entity-texture ids (safe on dedicated server). */
public final class ModTridentTextures
{
    public static final String TAG_TEXTURE = PrimalCraft.MODID + ":TridentTexture";
    public static final String TAG_BONUS = PrimalCraft.MODID + ":TridentBonus";
    public static final String TAG_TIER = PrimalCraft.MODID + ":TridentTier";

    private ModTridentTextures()
    {
    }

    public static ResourceLocation entityTexture(RangedWeaponTier tier)
    {
        String prefix = switch (tier)
        {
            case COPPER -> "copper";
            case GOLD -> "golden";
            case IRON -> "iron";
            case AMETHYST -> "amethyst";
            case OBSIDIAN -> "obsidian";
            case DIAMOND -> "diamond";
            case NETHERITE -> "netherite";
        };
        return new ResourceLocation(PrimalCraft.MODID, "textures/entity/" + prefix + "_trident.png");
    }
}
