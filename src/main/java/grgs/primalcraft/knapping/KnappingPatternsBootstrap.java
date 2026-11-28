package grgs.primalcraft.knapping;

/**
 * Knapping patterns are loaded from datapack JSON via {@link KnappingPatternReloadListener}.
 */
public final class KnappingPatternsBootstrap
{
    private KnappingPatternsBootstrap()
    {
    }

    /** No-op kept for call sites; patterns come from {@code data/.../knapping_patterns/*.png}. */
    public static void registerAll()
    {
    }
}
