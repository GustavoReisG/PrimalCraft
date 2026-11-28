package grgs.primalcraft.block.entity;

import grgs.primalcraft.block.FlintShardBlock;
import grgs.primalcraft.item.ModItems;
import grgs.primalcraft.knapping.FlintShardShapes;
import grgs.primalcraft.knapping.KnappingPatterns;
import grgs.primalcraft.knapping.PixelGrid;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class FlintShardBlockEntity extends BlockEntity
{
    private PixelGrid pixels = FlintShardShapes.create();
    private Direction cachedFacing;
    private VoxelShape cachedFacingShape;

    public FlintShardBlockEntity(BlockPos pos, BlockState state)
    {
        super(ModBlockEntities.FLINT_PLATE.get(), pos, state);
    }

    public PixelGrid getPixels()
    {
        return pixels;
    }

    public boolean hasPixel(int x, int y)
    {
        return pixels.get(x, y);
    }

    public VoxelShape getOutlineShape(Direction facing)
    {
        if (cachedFacingShape == null || cachedFacing != facing)
        {
            cachedFacing = facing;
            cachedFacingShape = FlintShardBlock.shapeFromPixels(pixels, facing);
        }
        return cachedFacingShape;
    }

    private void invalidateShapeCache()
    {
        cachedFacing = null;
        cachedFacingShape = null;
    }

    public boolean fracturePixel(int x, int y)
    {
        if (!pixels.clear(x, y))
        {
            return false;
        }
        invalidateShapeCache();
        setChanged();
        sync();
        if (pixels.isEmpty() && level != null && !level.isClientSide)
        {
            level.removeBlock(worldPosition, false);
        }
        return true;
    }

    public void resetToDefaultPixels()
    {
        this.pixels = FlintShardShapes.create();
        invalidateShapeCache();
        setChanged();
        sync();
    }

    public boolean isPristine()
    {
        return pixels.equalsGrid(FlintShardShapes.pristine());
    }

    public ItemStack resolveDrop()
    {
        if (isPristine())
        {
            return new ItemStack(ModItems.FLINT_PLATE.get());
        }
        return KnappingPatterns.match(pixels).orElse(ItemStack.EMPTY);
    }

    public void saveToItem(ItemStack stack)
    {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag);
        BlockItem.setBlockEntityData(stack, getType(), tag);
    }

    public void loadFromItem(@Nullable CompoundTag blockEntityTag)
    {
        if (blockEntityTag != null && blockEntityTag.contains(PixelGrid.TAG_PIXELS))
        {
            pixels = PixelGrid.fromTag(blockEntityTag.getCompound(PixelGrid.TAG_PIXELS));
        }
        else
        {
            pixels = FlintShardShapes.create();
        }
        invalidateShapeCache();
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
        tag.put(PixelGrid.TAG_PIXELS, pixels.save());
    }

    @Override
    public void load(CompoundTag tag)
    {
        super.load(tag);
        if (tag.contains(PixelGrid.TAG_PIXELS))
        {
            pixels = PixelGrid.fromTag(tag.getCompound(PixelGrid.TAG_PIXELS));
        }
        else
        {
            pixels = FlintShardShapes.create();
        }
        invalidateShapeCache();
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
