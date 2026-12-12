package grgs.primalcraft.item;

import grgs.primalcraft.block.WorkStationCrafting;

import java.util.Locale;
import java.util.Optional;

/**
 * Material tiers for bows, crossbows, and tridents.
 * Flat final-hit damage bonus (not velocity-scaled):
 * Copper/Gold → Iron → Amethyst → Diamond → Obsidian → Netherite (+1 each).
 */
public enum RangedWeaponTier
{
    COPPER(1, WorkStationCrafting.HammerTier.COPPER),
    GOLD(1, WorkStationCrafting.HammerTier.COPPER),
    IRON(2, WorkStationCrafting.HammerTier.COPPER),
    AMETHYST(3, WorkStationCrafting.HammerTier.IRON),
    DIAMOND(4, WorkStationCrafting.HammerTier.OBSIDIAN),
    OBSIDIAN(5, WorkStationCrafting.HammerTier.AMETHYST),
    NETHERITE(6, WorkStationCrafting.HammerTier.DIAMOND);

    private final float bonusDamage;
    private final WorkStationCrafting.HammerTier minHammer;

    RangedWeaponTier(float bonusDamage, WorkStationCrafting.HammerTier minHammer)
    {
        this.bonusDamage = bonusDamage;
        this.minHammer = minHammer;
    }

    public float bonusDamage()
    {
        return bonusDamage;
    }

    public WorkStationCrafting.HammerTier minHammer()
    {
        return minHammer;
    }

    public String id()
    {
        return name().toLowerCase(Locale.ROOT);
    }

    public static Optional<RangedWeaponTier> byId(String id)
    {
        if (id == null || id.isEmpty())
        {
            return Optional.empty();
        }
        try
        {
            return Optional.of(valueOf(id.toUpperCase(Locale.ROOT)));
        }
        catch (IllegalArgumentException ignored)
        {
            return Optional.empty();
        }
    }
}
