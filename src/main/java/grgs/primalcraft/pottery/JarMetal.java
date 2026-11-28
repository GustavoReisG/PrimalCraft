package grgs.primalcraft.pottery;

import grgs.primalcraft.PrimalCraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;
import java.util.Optional;

/** Metals that can fill a fired jar from their raw ore. */
public enum JarMetal
{
    IRON(Items.RAW_IRON, Blocks.IRON_ORE, Blocks.IRON_BLOCK, "ore_iron", "molten_iron"),
    COPPER(Items.RAW_COPPER, Blocks.COPPER_ORE, Blocks.COPPER_BLOCK, "ore_copper", "molten_copper"),
    GOLD(Items.RAW_GOLD, Blocks.GOLD_ORE, Blocks.GOLD_BLOCK, null, null);

    private final Item rawItem;
    private final Block oreBlock;
    private final Block metalBlock;
    @Nullable
    private final String oreTexturePath;
    @Nullable
    private final String moltenTexturePath;

    JarMetal(Item rawItem, Block oreBlock, Block metalBlock,
             @Nullable String oreTexturePath, @Nullable String moltenTexturePath)
    {
        this.rawItem = rawItem;
        this.oreBlock = oreBlock;
        this.metalBlock = metalBlock;
        this.oreTexturePath = oreTexturePath;
        this.moltenTexturePath = moltenTexturePath;
    }

    public Item rawItem()
    {
        return rawItem;
    }

    public Block oreBlock()
    {
        return oreBlock;
    }

    public Block metalBlock()
    {
        return metalBlock;
    }

    /** Mod-owned ore surface texture when present (copper / iron). */
    public Optional<ResourceLocation> oreTexture()
    {
        return oreTexturePath == null
                ? Optional.empty()
                : Optional.of(new ResourceLocation(PrimalCraft.MODID, "block/" + oreTexturePath));
    }

    /** Mod-owned molten surface texture when present (copper / iron). */
    public Optional<ResourceLocation> moltenTexture()
    {
        return moltenTexturePath == null
                ? Optional.empty()
                : Optional.of(new ResourceLocation(PrimalCraft.MODID, "block/" + moltenTexturePath));
    }

    public String id()
    {
        return name().toLowerCase(Locale.ROOT);
    }

    /** Item-id prefix for cast tool parts ({@code iron}, {@code copper}, {@code golden}). */
    public String partPrefix()
    {
        return this == GOLD ? "golden" : id();
    }

    public static Optional<JarMetal> fromRaw(Item item)
    {
        for (JarMetal metal : values())
        {
            if (metal.rawItem == item)
            {
                return Optional.of(metal);
            }
        }
        return Optional.empty();
    }

    public static Optional<JarMetal> byId(String id)
    {
        if (id == null || id.isEmpty())
        {
            return Optional.empty();
        }
        try
        {
            return Optional.of(valueOf(id.toUpperCase(Locale.ROOT)));
        }
        catch (IllegalArgumentException e)
        {
            return Optional.empty();
        }
    }
}
