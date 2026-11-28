package grgs.primalcraft.block;

import grgs.primalcraft.item.CrucibleTongsItem;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Shared jar pickup via crucible tongs (unfired + fired).
 * The jar is stored on the tongs NBT instead of entering the inventory as a loose item.
 */
public final class JarPickup
{
    private JarPickup()
    {
    }

    public static boolean isJarBlock(BlockState state)
    {
        Block block = state.getBlock();
        return block instanceof ClayJarBlock || block instanceof FiredClayJarBlock;
    }

    /**
     * If holding empty tongs, attach the jar to them and remove the block.
     * Returns empty if this is not a tongs pickup attempt.
     */
    public static InteractionResult tryPickup(Level level, BlockPos pos, BlockState state,
                                              Player player, InteractionHand hand)
    {
        ItemStack held = player.getItemInHand(hand);
        if (!CrucibleTongsItem.isTongs(held) || CrucibleTongsItem.hasHeldJar(held))
        {
            return InteractionResult.PASS;
        }
        ItemStack preview = new ItemStack(state.getBlock().asItem());
        if (!CrucibleTongsItem.canCarry(held, preview))
        {
            return InteractionResult.FAIL;
        }
        if (!isJarBlock(state))
        {
            return InteractionResult.PASS;
        }

        ItemStack drop = jarAsItem(level, pos, state);
        CrucibleTongsItem.setHeldJar(held, drop);
        player.setItemInHand(hand, held);
        if (!level.isClientSide)
        {
            level.removeBlock(pos, false);
            if (!player.getAbilities().instabuild)
            {
                ItemStack jarCopy = drop.copy();
                held.hurtAndBreak(1, player, p -> {
                    if (!jarCopy.isEmpty())
                    {
                        Block.popResource(level, pos, jarCopy);
                    }
                    p.broadcastBreakEvent(hand);
                });
            }
            level.playSound(null, pos, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 0.8f, 1.0f);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static ItemStack jarAsItem(Level level, BlockPos pos, BlockState state)
    {
        ItemStack blank = new ItemStack(state.getBlock().asItem());
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof grgs.primalcraft.block.entity.FiredClayJarBlockEntity jar)
        {
            return jar.createDrop(blank);
        }
        return blank;
    }
}
