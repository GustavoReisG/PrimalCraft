package grgs.primalcraft.block.entity;

import grgs.primalcraft.block.IwsCrafting;
import grgs.primalcraft.block.ModBlocks;
import grgs.primalcraft.block.StoneStationGrid;
import grgs.primalcraft.item.ClayMoldItem;
import grgs.primalcraft.item.ModItems;
import grgs.primalcraft.knapping.FlintShardShapes;
import grgs.primalcraft.knapping.KnappingMaterial;
import grgs.primalcraft.knapping.KnappingPatterns;
import grgs.primalcraft.knapping.PixelGrid;
import grgs.primalcraft.pottery.ClayMoldType;
import grgs.primalcraft.pottery.JarMetal;
import grgs.primalcraft.pottery.MoldCasting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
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
    private static final String TAG_KNAPPING_MATERIAL = "KnappingMaterial";
    private static final String TAG_HAS_MOLD = "HasMold";
    private static final String TAG_MOLD_FIRED = "MoldFired";
    private static final String TAG_CAST_METAL = "CastMetal";
    private static final String TAG_CAST_START = "CastStart";

    public static final int CAST_FILL_TICKS = 40;
    public static final int CAST_COOL_TICKS = 40;
    public static final int CAST_TOTAL_TICKS = CAST_FILL_TICKS + CAST_COOL_TICKS;
    public static final float CAST_HEIGHT = 1.0f / 16.0f;

    protected final List<ItemStack> items = new ArrayList<>(3);
    @Nullable
    private PixelGrid knappingPixels;
    private KnappingMaterial knappingMaterial = KnappingMaterial.FLINT;
    @Nullable
    private PixelGrid moldPixels;
    @Nullable
    private ClayMoldType moldType;
    private boolean moldFired;
    @Nullable
    private JarMetal castMetal;
    private long castStartGameTime = -1L;
    private VoxelShape cachedShape;

    public ImprovisedWorkStationBlockEntity(BlockPos pos, BlockState state)
    {
        this(ModBlockEntities.IMPROVISED_WORK_STATION.get(), pos, state);
    }

    protected ImprovisedWorkStationBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state)
    {
        super(type, pos, state);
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

    public KnappingMaterial getKnappingMaterial()
    {
        return knappingMaterial;
    }

    public boolean hasMold()
    {
        return moldPixels != null;
    }

    @Nullable
    public PixelGrid getMoldPixels()
    {
        return moldPixels;
    }

    public boolean hasMoldPixel(int x, int y)
    {
        return moldPixels != null && moldPixels.get(x, y);
    }

    @Nullable
    public ClayMoldType getMoldType()
    {
        return moldType;
    }

    public boolean isMoldFired()
    {
        return moldFired;
    }

    public boolean isCasting()
    {
        return castMetal != null && castStartGameTime >= 0;
    }

    @Nullable
    public JarMetal getCastMetal()
    {
        return castMetal;
    }

    public float castFillHeight(Level level, float partialTick)
    {
        if (!isCasting() || level == null)
        {
            return 0f;
        }
        float elapsed = (level.getGameTime() - castStartGameTime) + partialTick;
        float progress = Math.max(0f, Math.min(1f, elapsed / CAST_FILL_TICKS));
        return CAST_HEIGHT * progress;
    }

    public boolean tryStartCast(JarMetal metal)
    {
        if (!hasMold() || !moldFired || moldType == null || isCasting() || hasItem() || metal == null)
        {
            return false;
        }
        if (MoldCasting.partFor(metal, moldType).isEmpty())
        {
            return false;
        }
        this.castMetal = metal;
        this.castStartGameTime = level != null ? level.getGameTime() : 0L;
        setChanged();
        sync();
        return true;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, ImprovisedWorkStationBlockEntity station)
    {
        if (level.isClientSide || !station.isCasting())
        {
            return;
        }
        if (level.getGameTime() < station.castStartGameTime + CAST_TOTAL_TICKS)
        {
            return;
        }
        station.finishCast();
    }

    private void finishCast()
    {
        if (castMetal == null || moldType == null)
        {
            clearCast();
            return;
        }
        Optional<ItemStack> part = MoldCasting.partFor(castMetal, moldType);
        clearCast();
        items.clear();
        part.ifPresent(items::add);
        setChanged();
        sync();
    }

    private void clearCast()
    {
        castMetal = null;
        castStartGameTime = -1L;
    }

    public void startMold(@Nullable ClayMoldType type, boolean fired)
    {
        this.moldType = type;
        this.moldFired = fired;
        this.moldPixels = ClayMoldType.platePixels(type);
        cachedShape = null;
        setChanged();
        sync();
    }

    /**
     * Presses a tool-part into unfired clay: cavities match the part pattern and the part stays inserted.
     */
    public boolean tryInsertToolPart(ItemStack part)
    {
        if (moldPixels == null || moldFired || hasItem() || isCasting() || part.isEmpty())
        {
            return false;
        }
        var typeOpt = ClayMoldType.fromToolPart(part);
        if (typeOpt.isEmpty() || typeOpt.get().patternGrid().isEmpty())
        {
            return false;
        }
        ClayMoldType type = typeOpt.get();
        if (moldType != null && moldType != type)
        {
            return false;
        }
        moldType = type;
        moldPixels = ClayMoldType.platePixels(type);
        items.add(part.copyWithCount(1));
        cachedShape = null;
        setChanged();
        sync();
        return true;
    }

    public ItemStack createMoldItem()
    {
        if (moldPixels == null)
        {
            return ItemStack.EMPTY;
        }
        if (moldFired)
        {
            return moldType == null
                    ? new ItemStack(ModItems.FIRED_CLAY_MOLD.get())
                    : moldType.firedStack();
        }
        return moldType == null
                ? new ItemStack(ModItems.CLAY_MOLD.get())
                : moldType.rawStack();
    }

    public ItemStack takeMoldAsItem()
    {
        ItemStack stack = createMoldItem();
        moldPixels = null;
        moldType = null;
        moldFired = false;
        clearCast();
        cachedShape = null;
        setChanged();
        sync();
        return stack;
    }

    public void clearMold()
    {
        moldPixels = null;
        moldType = null;
        moldFired = false;
        clearCast();
        cachedShape = null;
        setChanged();
        sync();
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
        startKnapping(pixelsTag, KnappingMaterial.FLINT);
    }

    public void startKnapping(@Nullable CompoundTag pixelsTag, KnappingMaterial material)
    {
        knappingMaterial = material == null ? KnappingMaterial.FLINT : material;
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
        if (knappingPixels.isEmpty())
        {
            knappingPixels = null;
            knappingMaterial = KnappingMaterial.FLINT;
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
        Optional<ItemStack> flint = KnappingPatterns.match(knappingPixels);
        if (flint.isEmpty())
        {
            return Optional.empty();
        }
        return knappingMaterial.remapResult(flint.get());
    }

    public void clearKnapping()
    {
        knappingPixels = null;
        knappingMaterial = KnappingMaterial.FLINT;
        setChanged();
        sync();
    }

    /** Pick up the knapping slab as a plate item (with pixel NBT). */
    public ItemStack takeKnappingAsItem()
    {
        ItemStack stack = createKnappingItem();
        knappingPixels = null;
        knappingMaterial = KnappingMaterial.FLINT;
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
        return knappingMaterial.plateItem(knappingPixels);
    }

    public boolean tryPlace(ItemStack stack)
    {
        if (hasKnapping() || hasMold() || stack.isEmpty() || !IwsCrafting.canAdd(items, stack))
        {
            return false;
        }
        items.add(stack.copyWithCount(1));
        setChanged();
        sync();
        return true;
    }

    /** Place vanilla flint or stick on an otherwise empty station. */
    public boolean tryPlaceSurface(ItemStack stack)
    {
        if (hasKnapping() || hasMold() || hasItem() || stack.isEmpty())
        {
            return false;
        }
        if (!stack.is(Items.FLINT) && !stack.is(Items.STICK))
        {
            return false;
        }
        items.add(stack.copyWithCount(1));
        setChanged();
        sync();
        return true;
    }

    /** Strike flint → start knapping plate; strike stick → small stick (stone or hammer). */
    public boolean tryWorkSurfaceWithStone()
    {
        return tryWorkSurface();
    }

    /** Strike flint → knapping plate; strike stick → small stick. */
    public boolean tryWorkSurface()
    {
        if (hasKnapping() || hasMold() || items.size() != 1)
        {
            return false;
        }
        ItemStack surface = items.get(0);
        if (surface.is(Items.FLINT))
        {
            items.clear();
            startKnapping(null);
            return true;
        }
        if (surface.is(Items.STICK))
        {
            items.clear();
            items.add(new ItemStack(ModItems.SMALL_STICK.get()));
            setChanged();
            sync();
            return true;
        }
        return false;
    }

    public boolean tryCompleteCraft()
    {
        if (hasKnapping() || hasMold())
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

    protected void sync()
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
            tag.putString(TAG_KNAPPING_MATERIAL, knappingMaterial.name());
        }
        tag.putBoolean(TAG_HAS_MOLD, moldPixels != null);
        if (moldPixels != null)
        {
            if (moldType != null)
            {
                tag.putString(ClayMoldItem.TAG_MOLD_TYPE, moldType.suffix());
            }
            tag.putBoolean(TAG_MOLD_FIRED, moldFired);
            if (castMetal != null && castStartGameTime >= 0)
            {
                tag.putString(TAG_CAST_METAL, castMetal.id());
                tag.putLong(TAG_CAST_START, castStartGameTime);
            }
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
            knappingMaterial = KnappingMaterial.byId(tag.getString(TAG_KNAPPING_MATERIAL));
        }
        else if (tag.contains(PixelGrid.TAG_PIXELS) && !tag.contains(TAG_HAS_KNAPPING) && !tag.getBoolean(TAG_HAS_MOLD))
        {
            // Older saves that only stored pixels.
            knappingPixels = PixelGrid.fromTag(tag.getCompound(PixelGrid.TAG_PIXELS));
            knappingMaterial = KnappingMaterial.FLINT;
        }
        else
        {
            knappingPixels = null;
            knappingMaterial = KnappingMaterial.FLINT;
        }

        if (tag.getBoolean(TAG_HAS_MOLD))
        {
            moldType = tag.contains(ClayMoldItem.TAG_MOLD_TYPE)
                    ? ClayMoldType.bySuffix(tag.getString(ClayMoldItem.TAG_MOLD_TYPE)).orElse(null)
                    : null;
            moldFired = tag.getBoolean(TAG_MOLD_FIRED);
            moldPixels = ClayMoldType.platePixels(moldType);
            castMetal = JarMetal.byId(tag.getString(TAG_CAST_METAL)).orElse(null);
            castStartGameTime = tag.contains(TAG_CAST_START) ? tag.getLong(TAG_CAST_START) : -1L;
            if (castMetal == null)
            {
                castStartGameTime = -1L;
            }
        }
        else
        {
            moldPixels = null;
            moldType = null;
            moldFired = false;
            clearCast();
        }
        cachedShape = null;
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
