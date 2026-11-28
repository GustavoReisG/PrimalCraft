package grgs.primalcraft.block.entity;

import grgs.primalcraft.block.ModBlocks;
import grgs.primalcraft.item.ClayMoldItem;
import grgs.primalcraft.item.ModItems;
import grgs.primalcraft.knapping.PixelGrid;
import grgs.primalcraft.pottery.ClayMoldType;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/** Placeable clay mold (raw or fired). Shape from registered {@link ClayMoldType}, not item NBT. */
public class ClayMoldBlockEntity extends BlockEntity
{
    public static final int HEIGHT_PX = 1;

    @Nullable
    private ClayMoldType moldType;
    private boolean fired;
    private int fireTime;
    private VoxelShape cachedShape;
    private boolean shapeDirty = true;

    public ClayMoldBlockEntity(BlockPos pos, BlockState state)
    {
        super(state.is(ModBlocks.FIRED_CLAY_MOLD.get())
                        ? ModBlockEntities.FIRED_CLAY_MOLD.get()
                        : ModBlockEntities.CLAY_MOLD.get(),
                pos, state);
        this.fired = state.is(ModBlocks.FIRED_CLAY_MOLD.get());
    }

    public PixelGrid getPixels()
    {
        return ClayMoldType.platePixels(moldType);
    }

    @Nullable
    public ClayMoldType getMoldType()
    {
        return moldType;
    }

    public boolean isFired()
    {
        return fired;
    }

    public void loadFromItem(ItemStack stack)
    {
        if (stack.getItem() instanceof ClayMoldItem mold)
        {
            moldType = mold.getMoldType();
            fired = mold.isFired();
        }
        else
        {
            moldType = null;
        }
        shapeDirty = true;
        setChanged();
        sync();
    }

    public ItemStack createDrop()
    {
        if (fired)
        {
            if (moldType == null)
            {
                return new ItemStack(ModItems.FIRED_CLAY_MOLD.get());
            }
            return moldType.firedStack();
        }
        if (moldType == null)
        {
            return new ItemStack(ModItems.CLAY_MOLD.get());
        }
        return moldType.rawStack();
    }

    public VoxelShape shape()
    {
        if (shapeDirty)
        {
            cachedShape = buildShape();
            shapeDirty = false;
        }
        return cachedShape;
    }

    private VoxelShape buildShape()
    {
        PixelGrid pixels = getPixels();
        VoxelShape shape = Shapes.empty();
        for (int y = 0; y < PixelGrid.SIZE; y++)
        {
            for (int x = 0; x < PixelGrid.SIZE; x++)
            {
                if (!pixels.get(x, y))
                {
                    continue;
                }
                shape = Shapes.joinUnoptimized(shape,
                        Block.box(x, 0, PixelGrid.SIZE - 1 - y, x + 1, HEIGHT_PX, PixelGrid.SIZE - y),
                        BooleanOp.OR);
            }
        }
        return shape.optimize();
    }

    public static void tick(Level level, BlockPos pos, BlockState state, ClayMoldBlockEntity mold)
    {
        if (level.isClientSide || mold.fired || mold.moldType == null)
        {
            return;
        }
        BlockPos below = pos.below();
        if (!level.getBlockState(below).is(ModBlocks.PRIMAL_OVEN.get())
                || !(level.getBlockEntity(below) instanceof PrimalOvenBlockEntity oven)
                || !oven.isLit())
        {
            if (mold.fireTime != 0)
            {
                mold.fireTime = 0;
                mold.setChanged();
            }
            return;
        }
        mold.fireTime++;
        if (mold.fireTime >= ClayJarBlockEntity.FIRE_DURATION_TICKS)
        {
            BlockState firedState = ModBlocks.FIRED_CLAY_MOLD.get().defaultBlockState();
            level.setBlock(pos, firedState, 3);
            if (level.getBlockEntity(pos) instanceof ClayMoldBlockEntity fresh)
            {
                fresh.moldType = mold.moldType;
                fresh.fired = true;
                fresh.shapeDirty = true;
                fresh.setChanged();
                fresh.sync();
            }
            level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.6f, 1.2f);
        }
        else if (mold.fireTime % 20 == 0)
        {
            mold.setChanged();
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
        if (moldType != null)
        {
            tag.putString(ClayMoldItem.TAG_MOLD_TYPE, moldType.suffix());
        }
        tag.putBoolean("Fired", fired);
        tag.putInt("FireTime", fireTime);
    }

    @Override
    public void load(CompoundTag tag)
    {
        super.load(tag);
        moldType = tag.contains(ClayMoldItem.TAG_MOLD_TYPE)
                ? ClayMoldType.bySuffix(tag.getString(ClayMoldItem.TAG_MOLD_TYPE)).orElse(null)
                : null;
        fired = tag.getBoolean("Fired") || getBlockState().is(ModBlocks.FIRED_CLAY_MOLD.get());
        fireTime = tag.getInt("FireTime");
        shapeDirty = true;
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
