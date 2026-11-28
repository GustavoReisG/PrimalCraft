package grgs.primalcraft.block.entity;

import grgs.primalcraft.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Fires into fired clay bucket after 10 s on a lit primal oven. */
public class ClayBucketBlockEntity extends BlockEntity
{
    private static final String TAG_FIRE_TIME = "FireTime";
    public static final int FIRE_DURATION_TICKS = 10 * 20;

    private int fireTime;

    public ClayBucketBlockEntity(BlockPos pos, BlockState state)
    {
        super(ModBlockEntities.CLAY_BUCKET.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, ClayBucketBlockEntity bucket)
    {
        if (level.isClientSide)
        {
            return;
        }
        if (!isOnLitOven(level, pos))
        {
            if (bucket.fireTime != 0)
            {
                bucket.fireTime = 0;
                bucket.setChanged();
            }
            return;
        }
        bucket.fireTime++;
        if (bucket.fireTime % 20 == 0)
        {
            bucket.setChanged();
        }
        if (bucket.fireTime >= FIRE_DURATION_TICKS)
        {
            level.setBlock(pos, ModBlocks.FIRED_CLAY_BUCKET.get().defaultBlockState(), 3);
            level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.6f, 1.2f);
        }
    }

    private static boolean isOnLitOven(Level level, BlockPos pos)
    {
        BlockPos below = pos.below();
        if (!level.getBlockState(below).is(ModBlocks.PRIMAL_OVEN.get()))
        {
            return false;
        }
        return level.getBlockEntity(below) instanceof PrimalOvenBlockEntity oven && oven.isLit();
    }

    @Override
    protected void saveAdditional(CompoundTag tag)
    {
        super.saveAdditional(tag);
        tag.putInt(TAG_FIRE_TIME, fireTime);
    }

    @Override
    public void load(CompoundTag tag)
    {
        super.load(tag);
        fireTime = tag.getInt(TAG_FIRE_TIME);
    }
}
