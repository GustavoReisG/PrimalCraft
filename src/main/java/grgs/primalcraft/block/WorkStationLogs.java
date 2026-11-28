package grgs.primalcraft.block;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/** Discovers log/stem blocks (vanilla + modded) usable as work-station legs — not wood/hyphae. */
public final class WorkStationLogs
{
    public static final ResourceLocation DEFAULT_LOG_ID = new ResourceLocation("minecraft", "oak_log");

    private WorkStationLogs()
    {
    }

    public static Block defaultLog()
    {
        return Blocks.OAK_LOG;
    }

    public static boolean isLog(Block block)
    {
        if (block == null || !(block instanceof RotatedPillarBlock))
        {
            return false;
        }
        if (!block.builtInRegistryHolder().is(BlockTags.LOGS))
        {
            return false;
        }
        ResourceLocation id = ForgeRegistries.BLOCKS.getKey(block);
        if (id == null)
        {
            return false;
        }
        String path = id.getPath();
        // Keep oak_log / stripped_oak_log / crimson_stem; skip oak_wood / hyphae.
        return (path.endsWith("_log") || path.endsWith("_stem"))
                && !path.endsWith("_wood")
                && !path.endsWith("_hyphae");
    }

    public static boolean isLog(ItemStack stack)
    {
        return !stack.isEmpty() && isLog(Block.byItem(stack.getItem()));
    }

    public static Optional<ResourceLocation> idOf(Block block)
    {
        if (block == null)
        {
            return Optional.empty();
        }
        ResourceLocation id = ForgeRegistries.BLOCKS.getKey(block);
        return Optional.ofNullable(id);
    }

    public static Block fromId(ResourceLocation id)
    {
        if (id == null)
        {
            return defaultLog();
        }
        Block block = ForgeRegistries.BLOCKS.getValue(id);
        return isLog(block) ? block : defaultLog();
    }

    /** All currently registered logs (mods included once their blocks are registered). */
    public static List<Block> allLogs()
    {
        List<Block> out = new ArrayList<>();
        for (Block block : ForgeRegistries.BLOCKS)
        {
            if (isLog(block))
            {
                out.add(block);
            }
        }
        out.sort(Comparator.comparing(b -> String.valueOf(ForgeRegistries.BLOCKS.getKey(b))));
        return out;
    }
}
