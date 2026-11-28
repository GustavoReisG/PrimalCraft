package grgs.primalcraft.knapping;

import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Target pixel grids that award an item when a flint plate is knapped.
 * Patterns are authored as PNG masks under {@code data/.../knapping_patterns/}.
 */
public final class KnappingPatterns
{
    private static final List<Pattern> PATTERNS = new ArrayList<>();

    private KnappingPatterns()
    {
    }

    public static void register(String id, PixelGrid requiredPixels, ItemStack result)
    {
        PATTERNS.add(new Pattern(id, new PixelGrid(requiredPixels), result.copy()));
    }

    public static void clear()
    {
        PATTERNS.clear();
    }

    public static Optional<ItemStack> match(PixelGrid current)
    {
        for (Pattern pattern : PATTERNS)
        {
            if (pattern.result.isEmpty())
            {
                continue;
            }
            // Placement facing rotates the visual; accept any rotation/mirror of the target.
            if (pattern.requiredPixels.equalsGridAnyOrientation(current))
            {
                return Optional.of(pattern.result.copy());
            }
        }
        return Optional.empty();
    }

    public static Optional<PixelGrid> findGrid(String id)
    {
        for (Pattern pattern : PATTERNS)
        {
            if (pattern.id().equals(id))
            {
                return Optional.of(new PixelGrid(pattern.requiredPixels()));
            }
        }
        return Optional.empty();
    }

    public static Optional<Pattern> find(String id)
    {
        for (Pattern pattern : PATTERNS)
        {
            if (pattern.id().equals(id))
            {
                return Optional.of(pattern);
            }
        }
        return Optional.empty();
    }

    /** Snapshot of loaded patterns (datapack order). */
    public static List<Pattern> all()
    {
        return List.copyOf(PATTERNS);
    }

    public record Pattern(String id, PixelGrid requiredPixels, ItemStack result)
    {
    }
}
