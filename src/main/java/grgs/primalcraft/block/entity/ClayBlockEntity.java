package grgs.primalcraft.block.entity;

import grgs.primalcraft.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * 16 stacked clay disks.
 * {@code LVL1}…{@code LVL16}: outer diameter (even 0..16).
 * {@code HOLE1}…{@code HOLE16}: centered hole diameter (even 0..16, &lt; outer).
 * LVL1 / HOLE1 = bottom.
 */
public class ClayBlockEntity extends BlockEntity
{
    public static final int LAYERS = 16;
    public static final int MAX_SIZE = 16;

    private final int[] sizes = new int[LAYERS];
    private final int[] holes = new int[LAYERS];
    private VoxelShape cachedShape = Shapes.empty();
    private boolean shapeDirty = true;

    public ClayBlockEntity(BlockPos pos, BlockState state)
    {
        super(ModBlockEntities.CLAY_BLOCK.get(), pos, state);
        fillPristine();
    }

    public static String levelKey(int layerIndex)
    {
        return "LVL" + (layerIndex + 1);
    }

    public static String holeKey(int layerIndex)
    {
        return "HOLE" + (layerIndex + 1);
    }

    public void fillPristine()
    {
        for (int i = 0; i < LAYERS; i++)
        {
            sizes[i] = MAX_SIZE;
            holes[i] = 0;
        }
        shapeDirty = true;
    }

    public int getSize(int layerIndex)
    {
        if (layerIndex < 0 || layerIndex >= LAYERS)
        {
            return 0;
        }
        return sizes[layerIndex];
    }

    public int getHole(int layerIndex)
    {
        if (layerIndex < 0 || layerIndex >= LAYERS)
        {
            return 0;
        }
        return holes[layerIndex];
    }

    /** True if the layer still has clay (outer &gt; hole). */
    public boolean hasClay(int layerIndex)
    {
        int size = getSize(layerIndex);
        return size > 0 && getHole(layerIndex) < size;
    }

    public boolean isPristine()
    {
        for (int i = 0; i < LAYERS; i++)
        {
            if (sizes[i] != MAX_SIZE || holes[i] != 0)
            {
                return false;
            }
        }
        return true;
    }

    public boolean isEmpty()
    {
        for (int i = 0; i < LAYERS; i++)
        {
            if (hasClay(i))
            {
                return false;
            }
        }
        return true;
    }

    /**
     * Shrinks outer diameter by 2 px (carve from outside in).
     */
    public boolean shrinkLayer(int layerIndex)
    {
        if (layerIndex < 0 || layerIndex >= LAYERS || !hasClay(layerIndex))
        {
            return false;
        }
        int size = sizes[layerIndex] - 2;
        if (size <= holes[layerIndex])
        {
            sizes[layerIndex] = 0;
            holes[layerIndex] = 0;
        }
        else
        {
            sizes[layerIndex] = size;
        }
        return afterEdit();
    }

    /**
     * Expands centered hole by 2 px (carve from inside out).
     */
    public boolean carveHole(int layerIndex)
    {
        if (layerIndex < 0 || layerIndex >= LAYERS || !hasClay(layerIndex))
        {
            return false;
        }
        int hole = holes[layerIndex] + 2;
        if (hole >= sizes[layerIndex])
        {
            sizes[layerIndex] = 0;
            holes[layerIndex] = 0;
        }
        else
        {
            holes[layerIndex] = hole;
        }
        return afterEdit();
    }

    /**
     * Cuts a 2-px slab from the top for a blank clay mold.
     */
    public boolean cutMoldSlab()
    {
        int removed = 0;
        for (int i = LAYERS - 1; i >= 0 && removed < 2; i--)
        {
            if (!hasClay(i))
            {
                continue;
            }
            sizes[i] = 0;
            holes[i] = 0;
            removed++;
        }
        if (removed == 0)
        {
            return false;
        }
        return afterEdit();
    }

    private boolean afterEdit()
    {
        shapeDirty = true;
        setChanged();
        sync();
        if (level != null)
        {
            BlockState state = getBlockState();
            level.getChunkAt(worldPosition).setUnsaved(true);
            level.blockUpdated(worldPosition, state.getBlock());
            if (isEmpty())
            {
                level.removeBlock(worldPosition, false);
            }
        }
        return true;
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

    public static VoxelShape shapeForLayer(int layer, int size, int hole)
    {
        if (size <= 0 || hole >= size)
        {
            return Shapes.empty();
        }
        int inset = (MAX_SIZE - size) / 2;
        VoxelShape disk = Block.box(inset, layer, inset, inset + size, layer + 1, inset + size);
        if (hole <= 0)
        {
            return disk;
        }
        int holeInset = (MAX_SIZE - hole) / 2;
        VoxelShape cavity = Block.box(holeInset, layer, holeInset,
                holeInset + hole, layer + 1, holeInset + hole);
        return Shapes.join(disk, cavity, BooleanOp.ONLY_FIRST);
    }

    private VoxelShape buildShape()
    {
        VoxelShape shape = Shapes.empty();
        for (int layer = 0; layer < LAYERS; layer++)
        {
            VoxelShape disk = shapeForLayer(layer, sizes[layer], holes[layer]);
            if (!disk.isEmpty())
            {
                shape = Shapes.joinUnoptimized(shape, disk, BooleanOp.OR);
            }
        }
        return shape.optimize();
    }

    public ItemStack createDrop()
    {
        if (isEmpty())
        {
            return ItemStack.EMPTY;
        }
        if (isPristine())
        {
            return new ItemStack(Items.CLAY);
        }
        ItemStack stack = new ItemStack(ModItems.CLAY_BLOCK.get());
        CompoundTag tag = new CompoundTag();
        saveLayers(tag);
        BlockItem.setBlockEntityData(stack, getType(), tag);
        return stack;
    }

    public void loadFromItem(@Nullable CompoundTag blockEntityTag)
    {
        if (blockEntityTag != null)
        {
            loadLayers(blockEntityTag);
        }
        else
        {
            fillPristine();
        }
        shapeDirty = true;
    }

    public void saveLayers(CompoundTag tag)
    {
        for (int i = 0; i < LAYERS; i++)
        {
            tag.putInt(levelKey(i), sizes[i]);
            tag.putInt(holeKey(i), holes[i]);
        }
    }

    public void loadLayers(CompoundTag tag)
    {
        for (int i = 0; i < LAYERS; i++)
        {
            String key = levelKey(i);
            int size = tag.contains(key) ? tag.getInt(key) : MAX_SIZE;
            sizes[i] = sanitizeSize(size);
            String hKey = holeKey(i);
            int hole = tag.contains(hKey) ? tag.getInt(hKey) : 0;
            holes[i] = sanitizeSize(hole);
            if (holes[i] >= sizes[i])
            {
                if (sizes[i] <= 0)
                {
                    holes[i] = 0;
                }
                else
                {
                    holes[i] = Math.max(0, sizes[i] - 2);
                }
            }
        }
        shapeDirty = true;
    }

    public static int sanitizeSize(int value)
    {
        int clamped = Math.max(0, Math.min(MAX_SIZE, value));
        if ((clamped & 1) != 0)
        {
            clamped--;
        }
        return clamped;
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
        saveLayers(tag);
    }

    @Override
    public void load(CompoundTag tag)
    {
        super.load(tag);
        loadLayers(tag);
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
