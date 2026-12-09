package grgs.primalcraft.item;

import java.util.Locale;
import java.util.Optional;

/** Material tier for wooden / plated shields. */
public enum ShieldTier
{
    WOOD(0.25f, 0.15f),
    COPPER(0.35f, 0.25f),
    IRON(0.40f, 0.30f),
    GOLD(0.30f, 0.20f),
    AMETHYST(0.50f, 0.35f),
    OBSIDIAN(0.70f, 0.45f),
    DIAMOND(0.60f, 0.40f),
    NETHERITE(0.80f, 0.50f);

    private final float largeFraction;
    private final float smallFraction;

    ShieldTier(float largeFraction, float smallFraction)
    {
        this.largeFraction = largeFraction;
        this.smallFraction = smallFraction;
    }

    public float largeFraction()
    {
        return largeFraction;
    }

    public float smallFraction()
    {
        return smallFraction;
    }

    public float fraction(boolean small)
    {
        return small ? smallFraction : largeFraction;
    }

    public String id()
    {
        return name().toLowerCase(Locale.ROOT);
    }

    public static Optional<ShieldTier> byId(String id)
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
