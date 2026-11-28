package grgs.primalcraft.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.event.ForgeEventFactory;

import java.util.function.Supplier;

/**
 * Terracotta-style bucket. Empty: picks up water only (not lava).
 * Water variant places water and returns the empty fired clay bucket.
 */
public class FiredClayBucketItem extends BucketItem
{
    public FiredClayBucketItem(Supplier<? extends Fluid> fluid, Properties properties)
    {
        super(fluid, properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand)
    {
        ItemStack stack = player.getItemInHand(hand);
        Fluid content = getFluid();
        BlockHitResult hit = getPlayerPOVHitResult(level, player,
                content == Fluids.EMPTY ? ClipContext.Fluid.SOURCE_ONLY : ClipContext.Fluid.NONE);
        InteractionResultHolder<ItemStack> eventResult =
                ForgeEventFactory.onBucketUse(player, level, stack, hit);
        if (eventResult != null)
        {
            return eventResult;
        }
        if (hit.getType() == HitResult.Type.MISS)
        {
            return InteractionResultHolder.pass(stack);
        }
        if (hit.getType() != HitResult.Type.BLOCK)
        {
            return InteractionResultHolder.pass(stack);
        }

        BlockPos pos = hit.getBlockPos();
        Direction face = hit.getDirection();
        BlockPos placePos = pos.relative(face);
        if (!level.mayInteract(player, pos) || !player.mayUseItemAt(placePos, face, stack))
        {
            return InteractionResultHolder.fail(stack);
        }

        BlockState state = level.getBlockState(pos);
        if (content == Fluids.EMPTY)
        {
            // Only water sources — never lava.
            if (state.getFluidState().is(Fluids.WATER) && state.getFluidState().isSource())
            {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), 11);
                player.awardStat(Stats.ITEM_USED.get(this));
                level.playSound(player, pos, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 1.0f, 1.0f);
                level.gameEvent(player, GameEvent.FLUID_PICKUP, pos);
                ItemStack filled = ItemUtils.createFilledResult(stack, player,
                        new ItemStack(ModItems.FIRED_CLAY_WATER_BUCKET.get()));
                return InteractionResultHolder.sidedSuccess(filled, level.isClientSide());
            }
            return InteractionResultHolder.fail(stack);
        }

        // Place water (same as BucketItem, but remainder is our empty bucket).
        BlockPos target = canHoldFluidHere(level, pos, state) ? pos : placePos;
        if (emptyContents(player, level, target, hit, stack))
        {
            player.awardStat(Stats.ITEM_USED.get(this));
            return InteractionResultHolder.sidedSuccess(
                    emptiedBucket(stack, player), level.isClientSide());
        }
        return InteractionResultHolder.fail(stack);
    }

    private static ItemStack emptiedBucket(ItemStack stack, Player player)
    {
        return !player.getAbilities().instabuild
                ? new ItemStack(ModItems.FIRED_CLAY_BUCKET.get())
                : stack;
    }

    private boolean canHoldFluidHere(Level level, BlockPos pos, BlockState state)
    {
        return state.getBlock() instanceof LiquidBlockContainer container
                && container.canPlaceLiquid(level, pos, state, getFluid());
    }
}
