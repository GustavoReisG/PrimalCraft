package grgs.primalcraft.item;

import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Optional;

/**
 * Hammer crush chain: deepslate → cobble → gravel → sand → fine dust.
 * Fine dust + water (craft or drop in fluid) → clay ball.
 * Obsidian is handled separately (obsidian shard).
 */
public final class HammerCrushing
{
    private HammerCrushing()
    {
    }

    public static boolean isHammer(ItemStack stack)
    {
        return !stack.isEmpty() && stack.getItem() instanceof HammerItem;
    }

    /** Replacement drop when crushing stone-like blocks. Empty = use vanilla drops. */
    public static Optional<ItemStack> crushDrop(BlockState state)
    {
        Block block = state.getBlock();

        if (block == Blocks.OBSIDIAN)
        {
            return Optional.of(new ItemStack(ModItems.OBSIDIAN_SHARD.get()));
        }

        // Deepslate family → cobblestone
        if (block == Blocks.DEEPSLATE
                || block == Blocks.COBBLED_DEEPSLATE
                || block == Blocks.DEEPSLATE_BRICKS
                || block == Blocks.CRACKED_DEEPSLATE_BRICKS
                || block == Blocks.DEEPSLATE_TILES
                || block == Blocks.CRACKED_DEEPSLATE_TILES
                || block == Blocks.CHISELED_DEEPSLATE
                || block == Blocks.POLISHED_DEEPSLATE)
        {
            return Optional.of(new ItemStack(Items.COBBLESTONE));
        }

        // Stone / cobble / stone variants → gravel
        if (block == Blocks.STONE
                || block == Blocks.COBBLESTONE
                || block == Blocks.MOSSY_COBBLESTONE
                || block == Blocks.SMOOTH_STONE
                || block == Blocks.STONE_BRICKS
                || block == Blocks.MOSSY_STONE_BRICKS
                || block == Blocks.CRACKED_STONE_BRICKS
                || block == Blocks.CHISELED_STONE_BRICKS
                || block == Blocks.GRANITE
                || block == Blocks.POLISHED_GRANITE
                || block == Blocks.DIORITE
                || block == Blocks.POLISHED_DIORITE
                || block == Blocks.ANDESITE
                || block == Blocks.POLISHED_ANDESITE
                || block == Blocks.TUFF
                || block == Blocks.CALCITE
                || block == Blocks.DRIPSTONE_BLOCK
                || block == Blocks.BLACKSTONE
                || block == Blocks.POLISHED_BLACKSTONE
                || block == Blocks.POLISHED_BLACKSTONE_BRICKS
                || block == Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS
                || block == Blocks.CHISELED_POLISHED_BLACKSTONE
                || block == Blocks.GILDED_BLACKSTONE
                || block == Blocks.BASALT
                || block == Blocks.SMOOTH_BASALT
                || block == Blocks.POLISHED_BASALT
                || block == Blocks.NETHERRACK
                || block == Blocks.END_STONE)
        {
            return Optional.of(new ItemStack(Items.GRAVEL));
        }

        // Gravel → sand
        if (block == Blocks.GRAVEL)
        {
            return Optional.of(new ItemStack(Items.SAND));
        }

        // Sand → fine dust (wet → clay ball)
        if (block == Blocks.SAND || block == Blocks.RED_SAND)
        {
            return Optional.of(new ItemStack(ModItems.FINE_DUST.get()));
        }

        return Optional.empty();
    }

    public static boolean isOre(BlockState state)
    {
        return state.is(BlockTags.COAL_ORES)
                || state.is(BlockTags.COPPER_ORES)
                || state.is(BlockTags.IRON_ORES)
                || state.is(BlockTags.GOLD_ORES)
                || state.is(BlockTags.DIAMOND_ORES)
                || state.is(BlockTags.EMERALD_ORES)
                || state.is(BlockTags.LAPIS_ORES)
                || state.is(BlockTags.REDSTONE_ORES)
                || state.getBlock() == Blocks.NETHER_QUARTZ_ORE
                || state.getBlock() == Blocks.NETHER_GOLD_ORE
                || state.getBlock() == Blocks.ANCIENT_DEBRIS;
    }
}
