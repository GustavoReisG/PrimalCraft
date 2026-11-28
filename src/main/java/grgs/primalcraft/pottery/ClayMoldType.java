package grgs.primalcraft.pottery;

import grgs.primalcraft.item.ModItems;
import grgs.primalcraft.knapping.KnappingPatterns;
import grgs.primalcraft.knapping.PixelGrid;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.Comparator;
import java.util.Locale;
import java.util.Optional;

/**
 * Clay mold kinds. Cavity patterns reuse knapping {@code flint_&lt;partSuffix&gt;} grids.
 * Item ids use {@link #suffix()} (e.g. {@code clay_mold_knife_blade}).
 */
public enum ClayMoldType
{
    PICKAXE_HEAD("pickaxe_head", "pickaxe_head"),
    AXE_HEAD("axe_head", "axe_head"),
    SHOVEL_HEAD("shovel_head", "shovel_head"),
    HOE_HEAD("hoe_head", "hoe_head"),
    KNIFE_BLADE("knife_blade", "blade"),
    LONGBLADE("longblade", "longblade"),
    SWORD_SUPPORT("sword_support", "sword_support"),
    CHISEL_HEAD("chisel_head", "chisel_head"),
    HAMMER_HEAD("hammer_head", "hammer_head"),
    ARMOR_PLATE("armor_plate", "armor_plate");

    private final String suffix;
    /** Knapping / tool-part path suffix (e.g. {@code blade} for knife molds). */
    private final String partSuffix;

    ClayMoldType(String suffix, String partSuffix)
    {
        this.suffix = suffix;
        this.partSuffix = partSuffix;
    }

    public String suffix()
    {
        return suffix;
    }

    public String partSuffix()
    {
        return partSuffix;
    }

    public String patternId()
    {
        return "flint_" + partSuffix;
    }

    public String rawItemId()
    {
        return "clay_mold_" + suffix;
    }

    public String firedItemId()
    {
        return "fired_clay_mold_" + suffix;
    }

    public Optional<PixelGrid> patternGrid()
    {
        return KnappingPatterns.findGrid(patternId());
    }

    /**
     * Solid clay plate with cavities where the knapping pattern is solid.
     * Blank ({@code null}) is a full 16×16 plate.
     */
    public static PixelGrid platePixels(@Nullable ClayMoldType type)
    {
        PixelGrid plate = PixelGrid.full();
        if (type == null)
        {
            return plate;
        }
        Optional<PixelGrid> pattern = type.patternGrid();
        if (pattern.isEmpty())
        {
            return plate;
        }
        PixelGrid mask = pattern.get();
        for (int y = 0; y < PixelGrid.SIZE; y++)
        {
            for (int x = 0; x < PixelGrid.SIZE; x++)
            {
                if (mask.get(x, y))
                {
                    plate.set(x, y, false);
                }
            }
        }
        return plate;
    }

    public ItemStack rawStack()
    {
        return new ItemStack(rawItem().get());
    }

    public ItemStack firedStack()
    {
        return new ItemStack(firedItem().get());
    }

    public RegistryObject<Item> rawItem()
    {
        return switch (this)
        {
            case PICKAXE_HEAD -> ModItems.CLAY_MOLD_PICKAXE_HEAD;
            case AXE_HEAD -> ModItems.CLAY_MOLD_AXE_HEAD;
            case SHOVEL_HEAD -> ModItems.CLAY_MOLD_SHOVEL_HEAD;
            case HOE_HEAD -> ModItems.CLAY_MOLD_HOE_HEAD;
            case KNIFE_BLADE -> ModItems.CLAY_MOLD_KNIFE_BLADE;
            case LONGBLADE -> ModItems.CLAY_MOLD_LONGBLADE;
            case SWORD_SUPPORT -> ModItems.CLAY_MOLD_SWORD_SUPPORT;
            case CHISEL_HEAD -> ModItems.CLAY_MOLD_CHISEL_HEAD;
            case HAMMER_HEAD -> ModItems.CLAY_MOLD_HAMMER_HEAD;
            case ARMOR_PLATE -> ModItems.CLAY_MOLD_ARMOR_PLATE;
        };
    }

    public RegistryObject<Item> firedItem()
    {
        return switch (this)
        {
            case PICKAXE_HEAD -> ModItems.FIRED_CLAY_MOLD_PICKAXE_HEAD;
            case AXE_HEAD -> ModItems.FIRED_CLAY_MOLD_AXE_HEAD;
            case SHOVEL_HEAD -> ModItems.FIRED_CLAY_MOLD_SHOVEL_HEAD;
            case HOE_HEAD -> ModItems.FIRED_CLAY_MOLD_HOE_HEAD;
            case KNIFE_BLADE -> ModItems.FIRED_CLAY_MOLD_KNIFE_BLADE;
            case LONGBLADE -> ModItems.FIRED_CLAY_MOLD_LONGBLADE;
            case SWORD_SUPPORT -> ModItems.FIRED_CLAY_MOLD_SWORD_SUPPORT;
            case CHISEL_HEAD -> ModItems.FIRED_CLAY_MOLD_CHISEL_HEAD;
            case HAMMER_HEAD -> ModItems.FIRED_CLAY_MOLD_HAMMER_HEAD;
            case ARMOR_PLATE -> ModItems.FIRED_CLAY_MOLD_ARMOR_PLATE;
        };
    }

    /** Molten metal required to cast this mold. */
    public int castCostMb()
    {
        return switch (this)
        {
            case PICKAXE_HEAD, AXE_HEAD -> 3000;
            case HOE_HEAD, LONGBLADE, ARMOR_PLATE, HAMMER_HEAD -> 2000;
            case SHOVEL_HEAD, KNIFE_BLADE, SWORD_SUPPORT, CHISEL_HEAD -> 1000;
        };
    }

    /** Maps a tool-part item (any material) to a mold type by registry path suffix. */
    public static Optional<ClayMoldType> fromToolPart(ItemStack stack)
    {
        if (stack.isEmpty())
        {
            return Optional.empty();
        }
        var key = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (key == null)
        {
            return Optional.empty();
        }
        String path = key.getPath().toLowerCase(Locale.ROOT);
        // Longest partSuffix first so longblade wins over blade.
        return Arrays.stream(values())
                .sorted(Comparator.comparingInt((ClayMoldType t) -> t.partSuffix.length()).reversed())
                .filter(type -> path.endsWith("_" + type.partSuffix) || path.equals(type.partSuffix))
                .findFirst();
    }

    public static Optional<ClayMoldType> bySuffix(String suffix)
    {
        if ("blade".equals(suffix))
        {
            return Optional.of(KNIFE_BLADE);
        }
        for (ClayMoldType type : values())
        {
            if (type.suffix.equals(suffix) || type.partSuffix.equals(suffix))
            {
                return Optional.of(type);
            }
        }
        return Optional.empty();
    }
}
