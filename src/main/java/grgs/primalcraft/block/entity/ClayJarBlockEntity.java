package grgs.primalcraft.block.entity;

import grgs.primalcraft.block.ClayJarBlock;
import grgs.primalcraft.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Counts lit-oven time while sitting on a primal oven; at 10 s becomes the paired fired clay jar.
 */
public class ClayJarBlockEntity extends BlockEntity
{
    private static final String TAG_FIRE_TIME = "FireTime";

    /** 10 seconds at 20 tps. */
    public static final int FIRE_DURATION_TICKS = 10 * 20;

    private int fireTime;

    public ClayJarBlockEntity(BlockPos pos, BlockState state)
    {
        super(ModBlockEntities.CLAY_JAR.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, ClayJarBlockEntity jar)
    {
        if (level.isClientSide)
        {
            return;
        }
        if (!isOnLitOven(level, pos))
        {
            if (jar.fireTime != 0)
            {
                jar.fireTime = 0;
                jar.setChanged();
            }
            return;
        }
        jar.fireTime++;
        if (jar.fireTime % 20 == 0)
        {
            jar.setChanged();
        }
        if (jar.fireTime >= FIRE_DURATION_TICKS && state.getBlock() instanceof ClayJarBlock clayJar)
        {
            level.setBlock(pos, clayJar.getFiredBlock().defaultBlockState(), 3);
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
