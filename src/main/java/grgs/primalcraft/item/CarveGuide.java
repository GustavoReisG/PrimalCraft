package grgs.primalcraft.item;

import grgs.primalcraft.knapping.KnappingPatternReloadListener;
import grgs.primalcraft.knapping.KnappingPatterns;
import grgs.primalcraft.knapping.PixelGrid;
import grgs.primalcraft.pottery.ClayPatterns;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Selected chisel carving template (gabarito). Flint and clay selections are stored separately
 * so scrolling while looking at clay only cycles jars, and flint plate only cycles toolparts.
 */
public final class CarveGuide
{
    public static final String TAG_FLINT = "CarveGuideFlint";
    public static final String TAG_CLAY = "CarveGuideClay";

    public enum Kind
    {
        FLINT,
        CLAY
    }

    public record Entry(String id, Kind kind, Component name, @Nullable PixelGrid flintPixels,
                        @Nullable int[] clayOuterTopToBottom)
    {
        public boolean isFlint()
        {
            return kind == Kind.FLINT;
        }

        public boolean isClay()
        {
            return kind == Kind.CLAY;
        }
    }

    private CarveGuide()
    {
    }

    public static boolean isChisel(ItemStack stack)
    {
        return !stack.isEmpty() && stack.getItem() instanceof ChiselItem;
    }

    /** Obsidian plate requires amethyst-tier chisel or better (level ≥ 3). */
    public static boolean canCarveObsidian(ItemStack chisel)
    {
        if (!(chisel.getItem() instanceof ChiselItem item))
        {
            return false;
        }
        return item.getTier().getLevel() >= ModToolTiers.AMETHYST.getLevel();
    }

    public static List<Entry> catalog(Kind kind)
    {
        return kind == Kind.FLINT ? flintCatalog() : clayCatalog();
    }

    public static List<Entry> flintCatalog()
    {
        List<Entry> out = new ArrayList<>();
        for (KnappingPatterns.Pattern pattern : KnappingPatterns.all())
        {
            if (KnappingPatternReloadListener.FLINT_PLATE.equals(pattern.id())
                    || pattern.result().isEmpty())
            {
                continue;
            }
            out.add(new Entry(
                    pattern.id(),
                    Kind.FLINT,
                    partDisplayName(pattern.result()),
                    new PixelGrid(pattern.requiredPixels()),
                    null));
        }
        return out;
    }

    /** "Flint Axe Head" → "Axe Head" (material stripped for the chisel guide HUD). */
    private static Component partDisplayName(ItemStack result)
    {
        if (result.isEmpty())
        {
            return Component.empty();
        }
        ResourceLocation key = ForgeRegistries.ITEMS.getKey(result.getItem());
        if (key == null)
        {
            return result.getHoverName();
        }
        String part = stripMaterialPrefix(key.getPath());
        return Component.translatable("carve_guide.primalcraft." + part);
    }

    private static String stripMaterialPrefix(String path)
    {
        String[] materials = {
                "flint_", "obsidian_", "copper_", "amethyst_", "iron_",
                "golden_", "diamond_", "netherite_"
        };
        for (String prefix : materials)
        {
            if (path.startsWith(prefix))
            {
                return path.substring(prefix.length());
            }
        }
        return path;
    }

    public static List<Entry> clayCatalog()
    {
        List<Entry> out = new ArrayList<>();
        out.add(clayEntry("clay_large_jar", ModItems.CLAY_LARGE_JAR));
        out.add(clayEntry("clay_medium_jar", ModItems.CLAY_MEDIUM_JAR));
        out.add(clayEntry("clay_small_jar", ModItems.CLAY_SMALL_JAR));
        out.add(clayEntry("clay_tiny_jar", ModItems.CLAY_TINY_JAR));
        out.add(clayEntry("clay_bucket", ModItems.CLAY_BUCKET));
        return out;
    }

    private static Entry clayEntry(String id, net.minecraftforge.registries.RegistryObject<? extends net.minecraft.world.item.Item> item)
    {
        int[] outer = switch (id)
        {
            case "clay_medium_jar" -> ClayPatterns.MEDIUM_JAR_OUTER_TOP_TO_BOTTOM;
            case "clay_small_jar" -> ClayPatterns.SMALL_JAR_OUTER_TOP_TO_BOTTOM;
            case "clay_tiny_jar" -> ClayPatterns.TINY_JAR_OUTER_TOP_TO_BOTTOM;
            case "clay_bucket" -> ClayPatterns.BUCKET_OUTER_TOP_TO_BOTTOM;
            default -> ClayPatterns.LARGE_JAR_OUTER_TOP_TO_BOTTOM;
        };
        return new Entry(id, Kind.CLAY, new ItemStack(item.get()).getHoverName(), null, outer);
    }

    public static Optional<Entry> find(String id)
    {
        if (id == null || id.isEmpty())
        {
            return Optional.empty();
        }
        for (Entry entry : flintCatalog())
        {
            if (entry.id().equals(id))
            {
                return Optional.of(entry);
            }
        }
        for (Entry entry : clayCatalog())
        {
            if (entry.id().equals(id))
            {
                return Optional.of(entry);
            }
        }
        return Optional.empty();
    }

    private static String tagKey(Kind kind)
    {
        return kind == Kind.FLINT ? TAG_FLINT : TAG_CLAY;
    }

    public static Optional<Entry> getSelected(ItemStack stack, Kind kind)
    {
        if (!isChisel(stack))
        {
            return Optional.empty();
        }
        List<Entry> entries = catalog(kind);
        if (entries.isEmpty())
        {
            return Optional.empty();
        }
        CompoundTag tag = stack.getTag();
        String key = tagKey(kind);
        String id = tag != null && tag.contains(key) ? tag.getString(key) : "";
        Optional<Entry> found = find(id).filter(e -> e.kind() == kind);
        if (found.isPresent())
        {
            return found;
        }
        return Optional.of(entries.get(0));
    }

    public static void setSelectedId(ItemStack stack, String id)
    {
        if (!isChisel(stack))
        {
            return;
        }
        find(id).ifPresent(entry ->
                stack.getOrCreateTag().putString(tagKey(entry.kind()), entry.id()));
    }

    /** Cycles within {@code kind} only. */
    public static Optional<Entry> cycle(ItemStack stack, Kind kind, int delta)
    {
        if (!isChisel(stack) || delta == 0)
        {
            return getSelected(stack, kind);
        }
        List<Entry> entries = catalog(kind);
        if (entries.isEmpty())
        {
            return Optional.empty();
        }
        String current = getSelected(stack, kind).map(Entry::id).orElse("");
        int index = 0;
        for (int i = 0; i < entries.size(); i++)
        {
            if (entries.get(i).id().equals(current))
            {
                index = i;
                break;
            }
        }
        int next = Math.floorMod(index + delta, entries.size());
        Entry entry = entries.get(next);
        setSelectedId(stack, entry.id());
        return Optional.of(entry);
    }

    public static boolean isFlintPixelProtected(ItemStack chisel, int x, int y)
    {
        Optional<Entry> guide = getSelected(chisel, Kind.FLINT);
        if (guide.isEmpty() || guide.get().flintPixels() == null)
        {
            return false;
        }
        return guide.get().flintPixels().get(x, y);
    }

    public static boolean canShrinkClayLayer(ItemStack chisel, int layerIndex, int currentSize)
    {
        Optional<Entry> guide = getSelected(chisel, Kind.CLAY);
        if (guide.isEmpty() || guide.get().clayOuterTopToBottom() == null)
        {
            return true;
        }
        int targetOuter = ClayPatterns.outerForLayer(guide.get().clayOuterTopToBottom(), layerIndex);
        if (targetOuter <= 0)
        {
            return true;
        }
        return currentSize - 2 >= targetOuter;
    }

    public static boolean canCarveClayHole(ItemStack chisel, int layerIndex, int currentSize, int currentHole)
    {
        Optional<Entry> guide = getSelected(chisel, Kind.CLAY);
        if (guide.isEmpty() || guide.get().clayOuterTopToBottom() == null)
        {
            return true;
        }
        int targetOuter = ClayPatterns.outerForLayer(guide.get().clayOuterTopToBottom(), layerIndex);
        int targetHole = ClayPatterns.holeForLayer(guide.get().clayOuterTopToBottom(), layerIndex);
        if (targetOuter <= 0)
        {
            return true;
        }
        return currentHole + 2 <= targetHole && currentHole + 2 < currentSize;
    }
}
