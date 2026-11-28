package grgs.primalcraft.block.entity;

import grgs.primalcraft.block.PrimalOvenBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** Primal Oven: charcoal fuel, lit burn cycle (~5 min), then returns to empty oven. */
public class PrimalOvenBlockEntity extends BlockEntity
{
    private static final String TAG_HAS_FUEL = "HasFuel";
    private static final String TAG_LIT = "Lit";
    private static final String TAG_BURN_TIME = "BurnTime";

    /** 5 minutes at 20 tps. */
    public static final int BURN_DURATION_TICKS = 5 * 60 * 20;

    private boolean hasFuel;
    private boolean lit;
    private int burnTime;

    public PrimalOvenBlockEntity(BlockPos pos, BlockState state)
    {
        super(ModBlockEntities.PRIMAL_OVEN.get(), pos, state);
    }

    public boolean hasFuel()
    {
        return hasFuel;
    }

    public boolean isLit()
    {
        return lit;
    }

    public boolean tryInsertCharcoal(ItemStack stack)
    {
        if (hasFuel || stack.isEmpty() || !stack.is(Items.CHARCOAL))
        {
            return false;
        }
        hasFuel = true;
        lit = false;
        burnTime = 0;
        setChanged();
        sync();
        return true;
    }

    public boolean tryLight()
    {
        if (!hasFuel || lit)
        {
            return false;
        }
        lit = true;
        burnTime = 0;
        setChanged();
        sync();
        if (level != null)
        {
            level.getChunkSource().getLightEngine().checkBlock(worldPosition);
        }
        return true;
    }

    public ItemStack takeFuel()
    {
        if (!hasFuel || lit)
        {
            return ItemStack.EMPTY;
        }
        hasFuel = false;
        burnTime = 0;
        setChanged();
        sync();
        return new ItemStack(Items.CHARCOAL);
    }

    public ItemStack createFuelDrop()
    {
        return hasFuel ? new ItemStack(Items.CHARCOAL) : ItemStack.EMPTY;
    }

    private void finishBurn()
    {
        hasFuel = false;
        lit = false;
        burnTime = 0;
        setChanged();
        sync();
        if (level != null)
        {
            level.playSound(null, worldPosition, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.6f, 1.0f);
            level.getChunkSource().getLightEngine().checkBlock(worldPosition);
        }
    }

    public static void tick(Level level, BlockPos pos, BlockState state, PrimalOvenBlockEntity oven)
    {
        if (!oven.lit)
        {
            return;
        }

        if (level.isClientSide)
        {
            spawnSmoke(level, pos, level.random);
            return;
        }

        oven.burnTime++;
        if (oven.burnTime % 20 == 0)
        {
            oven.setChanged();
        }
        if (oven.burnTime >= BURN_DURATION_TICKS)
        {
            oven.finishBurn();
        }
    }

    private static void spawnSmoke(Level level, BlockPos pos, RandomSource random)
    {
        double x = pos.getX() + 0.5D + (random.nextDouble() - 0.5D) * 0.3D;
        double y = pos.getY() + 0.45D + random.nextDouble() * 0.15D;
        double z = pos.getZ() + 0.5D + (random.nextDouble() - 0.5D) * 0.3D;
        if (random.nextFloat() < 0.6f)
        {
            level.addParticle(ParticleTypes.SMOKE, x, y, z, 0.0D, 0.02D + random.nextDouble() * 0.02D, 0.0D);
        }
        if (random.nextFloat() < 0.25f)
        {
            level.addParticle(ParticleTypes.LARGE_SMOKE, x, y + 0.1D, z, 0.0D, 0.03D, 0.0D);
        }
        if (random.nextFloat() < 0.15f)
        {
            level.addParticle(ParticleTypes.FLAME, x, y, z, 0.0D, 0.01D, 0.0D);
        }
    }

    private void sync()
    {
        if (level != null && !level.isClientSide)
        {
            BlockState state = getBlockState();
            level.sendBlockUpdated(worldPosition, state, state, 3);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag)
    {
        super.saveAdditional(tag);
        tag.putBoolean(TAG_HAS_FUEL, hasFuel);
        tag.putBoolean(TAG_LIT, lit);
        tag.putInt(TAG_BURN_TIME, burnTime);
    }

    @Override
    public void load(CompoundTag tag)
    {
        super.load(tag);
        hasFuel = tag.getBoolean(TAG_HAS_FUEL);
        lit = tag.getBoolean(TAG_LIT);
        burnTime = tag.getInt(TAG_BURN_TIME);
    }

    @Override
    public CompoundTag getUpdateTag()
    {
        CompoundTag tag = super.getUpdateTag();
        saveAdditional(tag);
        return tag;
    }

    @Override
    public void handleUpdateTag(CompoundTag tag)
    {
        load(tag);
    }

    @Nullable
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket()
    {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket packet)
    {
        CompoundTag tag = packet.getTag();
        if (tag != null)
        {
            load(tag);
        }
    }
}
