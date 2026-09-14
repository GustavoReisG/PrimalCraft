package grgs.primalcraft.block.entity;

import grgs.primalcraft.block.IwsCrafting;
import grgs.primalcraft.block.ModBlocks;
import grgs.primalcraft.block.StoneStationGrid;
import grgs.primalcraft.item.ModItems;
import grgs.primalcraft.knapping.FlintShardShapes;
import grgs.primalcraft.knapping.KnappingPatterns;
import grgs.primalcraft.knapping.PixelGrid;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class ImprovisedWorkStationBlockEntity extends BlockEntity
{
    private static final String TAG_ITEMS = "Items";
    /** Legacy single-item key from earlier builds. */
    private static final String TAG_ITEM = "Item";
    private static final String TAG_HAS_KNAPPING = "HasKnapping";

    private final List<ItemStack> items = new ArrayList<>(3);
    @Nullable
    private PixelGrid knappingPixels;
    private VoxelShape cachedShape;

    public ImprovisedWorkStationBlockEntity(BlockPos pos, BlockState state)
    {
        super(ModBlockEntities.IMPROVISED_WORK_STATION.get(), pos, state);
    }

    public List<ItemStack> getItems()
    {
        return Collections.unmodifiableList(items);
    }

    public ItemStack getItem()
    {
        return items.isEmpty() ? ItemStack.EMPTY : items.get(0);
    }

    public boolean hasItem()
    {
        return !items.isEmpty();
    }

    public boolean hasKnapping()
    {
        return knappingPixels != null;
    }

    @Nullable
    public PixelGrid getKnappingPixels()
    {
        return knappingPixels;
    }

    public boolean hasKnappingPixel(int x, int y)
    {
        return knappingPixels != null && knappingPixels.get(x, y);
    }

    public void startKnapping(@Nullable CompoundTag pixelsTag)
    {
        if (pixelsTag != null)
        {
            knappingPixels = PixelGrid.fromTag(pixelsTag);
        }
        else
        {
            knappingPixels = FlintShardShapes.create();
        }
        setChanged();
        sync();
    }

    public boolean fractureKnappingPixel(int x, int y)
    {
        if (knappingPixels == null || !knappingPixels.clear(x, y))
        {
            return false;
        }
        setChanged();
        sync();
        return true;
    }

    public Optional<ItemStack> matchKnappingResult()
    {
        if (knappingPixels == null)
        {
            return Optional.empty();
        }
        return KnappingPatterns.match(knappingPixels);
    }

    public void clearKnapping()
    {
        knappingPixels = null;
        setChanged();
        sync();
    }

    /** Pick up the knapping slab as a flint_shard item (with pixel NBT). */
    public ItemStack takeKnappingAsItem()
    {
        ItemStack stack = createKnappingItem();
        knappingPixels = null;
        setChanged();
        sync();
        return stack;
    }

    public ItemStack createKnappingItem()
    {
        if (knappingPixels == null)
        {
            return ItemStack.EMPTY;
        }
        ItemStack stack = new ItemStack(ModItems.FLINT_SHARD.get());
        CompoundTag tag = new CompoundTag();
        tag.put(PixelGrid.TAG_PIXELS, knappingPixels.save());
        BlockItem.setBlockEntityData(stack, ModBlockEntities.FLINT_SHARD.get(), tag);
        return stack;
    }

    public boolean tryPlace(ItemStack stack)
    {
        if (hasKnapping() || stack.isEmpty() || !IwsCrafting.canAdd(items, stack))
        {
            return false;
        }
        items.add(stack.copyWithCount(1));
        setChanged();
        sync();
        return true;
    }

    public boolean tryCompleteCraft()
    {
        if (hasKnapping())
        {
            return false;
        }
        Optional<ItemStack> crafted = IwsCrafting.tryCraft(items);
        if (crafted.isEmpty())
        {
            return false;
        }
        items.clear();
        items.add(crafted.get());
        setChanged();
        sync();
        return true;
    }

    public List<ItemStack> takeAll()
    {
        List<ItemStack> out = new ArrayList<>(items);
        items.clear();
        setChanged();
        sync();
        return out;
    }

    public VoxelShape platformShape()
    {
        if (cachedShape == null)
        {
            cachedShape = buildBottomLayerShape();
        }
        return cachedShape;
    }

    private static VoxelShape buildBottomLayerShape()
    {
        VoxelShape shape = Shapes.empty();
        int px = StoneStationGrid.CELL_PX;
        for (int cz = 0; cz < StoneStationGrid.SIZE; cz++)
        {
            for (int cx = 0; cx < StoneStationGrid.SIZE; cx++)
            {
                int x0 = cx * px;
                int z0 = cz * px;
                VoxelShape cell = Block.box(x0, 0, z0, x0 + px, px, z0 + px);
                shape = Shapes.joinUnoptimized(shape, cell, BooleanOp.OR);
            }
        }
        return shape.optimize();
    }

    private void sync()
    {
        if (level != null && !level.isClientSide)
        {
            BlockState state = getBlockState();
            level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_ALL);
            level.blockEntityChanged(worldPosition);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag)
    {
        super.saveAdditional(tag);
        ListTag list = new ListTag();
        for (ItemStack stack : items)
        {
            list.add(stack.save(new CompoundTag()));
        }
        tag.put(TAG_ITEMS, list);
        tag.putBoolean(TAG_HAS_KNAPPING, knappingPixels != null);
        if (knappingPixels != null)
        {
            tag.put(PixelGrid.TAG_PIXELS, knappingPixels.save());
        }
    }

    @Override
    public void load(CompoundTag tag)
    {
        super.load(tag);
        items.clear();
        if (tag.contains(TAG_ITEMS, Tag.TAG_LIST))
        {
            ListTag list = tag.getList(TAG_ITEMS, Tag.TAG_COMPOUND);
            for (int i = 0; i < list.size(); i++)
            {
                ItemStack stack = ItemStack.of(list.getCompound(i));
                if (!stack.isEmpty())
                {
                    items.add(stack);
                }
            }
        }
        else if (tag.contains(TAG_ITEM, Tag.TAG_COMPOUND))
        {
            ItemStack stack = ItemStack.of(tag.getCompound(TAG_ITEM));
            if (!stack.isEmpty())
            {
                items.add(stack);
            }
        }

        if (tag.getBoolean(TAG_HAS_KNAPPING) && tag.contains(PixelGrid.TAG_PIXELS))
        {
            knappingPixels = PixelGrid.fromTag(tag.getCompound(PixelGrid.TAG_PIXELS));
        }
        else if (tag.contains(PixelGrid.TAG_PIXELS) && !tag.contains(TAG_HAS_KNAPPING))
        {
            // Older saves that only stored pixels.
            knappingPixels = PixelGrid.fromTag(tag.getCompound(PixelGrid.TAG_PIXELS));
        }
        else
        {
            knappingPixels = null;
        }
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

    public void convertToPileWithExtra(int cx, int cy, int cz)
    {
        if (level == null || level.isClientSide)
        {
            return;
        }
        long cells = StoneStationGrid.BOTTOM_LAYER_MASK;
        cells |= 1L << StoneStationGrid.index(cx, cy, cz);
        BlockPos pos = worldPosition;
        level.setBlock(pos, ModBlocks.STONE_PILE.get().defaultBlockState(), 3);
        if (level.getBlockEntity(pos) instanceof StoneStationBlockEntity pile)
        {
            pile.setCellsMask(cells);
        }
    }
}
