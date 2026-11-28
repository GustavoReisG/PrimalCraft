package grgs.primalcraft.block.entity;

import grgs.primalcraft.block.StoneStationGrid;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

public class StoneStationBlockEntity extends BlockEntity
{
    private static final String TAG_CELLS = "Cells";

    /** Bit i set ⇒ cell filled. */
    private long cells;
    private VoxelShape cachedShape = Shapes.empty();
    private boolean shapeDirty = true;

    public StoneStationBlockEntity(BlockPos pos, BlockState state)
    {
        super(ModBlockEntities.STONE_PILE.get(), pos, state);
    }

    public boolean isFilled(int cx, int cy, int cz)
    {
        return (cells & (1L << StoneStationGrid.index(cx, cy, cz))) != 0;
    }

    public boolean isFilled(int index)
    {
        return (cells & (1L << index)) != 0;
    }

    public long getCellsMask()
    {
        return cells;
    }

    public void setCellsMask(long mask)
    {
        this.cells = mask;
        shapeDirty = true;
        setChanged();
        sync();
        if (level != null)
        {
            BlockState state = getBlockState();
            level.getChunkAt(worldPosition).setUnsaved(true);
            level.blockUpdated(worldPosition, state.getBlock());
        }
    }

    public boolean fill(int cx, int cy, int cz)
    {
        int i = StoneStationGrid.index(cx, cy, cz);
        long bit = 1L << i;
        if ((cells & bit) != 0)
        {
            return false;
        }
        cells |= bit;
        afterCellEdit();
        return true;
    }

    /** Clears one filled cell. Removes the block if the pile becomes empty. */
    public boolean clear(int cx, int cy, int cz)
    {
        int i = StoneStationGrid.index(cx, cy, cz);
        long bit = 1L << i;
        if ((cells & bit) == 0)
        {
            return false;
        }
        cells &= ~bit;
        afterCellEdit();
        if (cells == 0L && level != null && !level.isClientSide)
        {
            level.removeBlock(worldPosition, false);
        }
        return true;
    }

    private void afterCellEdit()
    {
        shapeDirty = true;
        setChanged();
        sync();
        if (level != null)
        {
            BlockState state = getBlockState();
            level.getChunkAt(worldPosition).setUnsaved(true);
            level.blockUpdated(worldPosition, state.getBlock());
        }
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
        VoxelShape shape = Shapes.empty();
        for (int cy = 0; cy < StoneStationGrid.SIZE; cy++)
        {
            for (int cz = 0; cz < StoneStationGrid.SIZE; cz++)
            {
                for (int cx = 0; cx < StoneStationGrid.SIZE; cx++)
                {
                    if (!isFilled(cx, cy, cz))
                    {
                        continue;
                    }
                    int x0 = cx * StoneStationGrid.CELL_PX;
                    int y0 = cy * StoneStationGrid.CELL_PX;
                    int z0 = cz * StoneStationGrid.CELL_PX;
                    VoxelShape cell = Block.box(x0, y0, z0, x0 + StoneStationGrid.CELL_PX,
                            y0 + StoneStationGrid.CELL_PX, z0 + StoneStationGrid.CELL_PX);
                    shape = Shapes.joinUnoptimized(shape, cell, BooleanOp.OR);
                }
            }
        }
        return shape.optimize();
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
        tag.putLong(TAG_CELLS, cells);
    }

    @Override
    public void load(CompoundTag tag)
    {
        super.load(tag);
        cells = tag.getLong(TAG_CELLS);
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
