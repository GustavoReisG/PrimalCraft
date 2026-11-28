package grgs.primalcraft.block.entity;

import grgs.primalcraft.block.SmelterBlock;
import grgs.primalcraft.block.SmelterFuel;
import grgs.primalcraft.inventory.SmelterMenu;
import grgs.primalcraft.item.CrucibleTongsItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** Master cell of the smelter. Five fuel slots, hopper-style. */
public class SmelterBlockEntity extends BlockEntity implements MenuProvider, Container
{
    public static final int SLOT_COUNT = 5;
    private static final String TAG_JAR = "Jar";
    private static final String TAG_BURN = "BurnRemaining";
    private static final String TAG_MELT = "MeltCooldown";

    private NonNullList<ItemStack> items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
    private ItemStack jar = ItemStack.EMPTY;
    /** Ticks left from the fuel unit already taken out of a slot. Pauses while unlit. */
    private int burnRemaining;
    private int meltCooldown;

    public SmelterBlockEntity(BlockPos pos, BlockState state)
    {
        super(ModBlockEntities.SMELTER.get(), pos, state);
    }

    public boolean hasCoal()
    {
        for (ItemStack stack : this.items)
        {
            if (!stack.isEmpty())
            {
                return true;
            }
        }
        return false;
    }

    public boolean hasBurnableFuel()
    {
        return this.burnRemaining > 0 || hasCoal();
    }

    public ItemStack getJar()
    {
        return this.jar;
    }

    public boolean hasJar()
    {
        return !this.jar.isEmpty();
    }

    /** Fired jar that these tongs can carry. */
    public boolean tryInsertJar(ItemStack tongs)
    {
        if (hasJar() || !CrucibleTongsItem.canCarry(tongs, CrucibleTongsItem.getHeldJar(tongs)))
        {
            return false;
        }
        ItemStack held = CrucibleTongsItem.getHeldJar(tongs);
        this.jar = held.copy();
        this.jar.setCount(1);
        this.meltCooldown = 0;
        CrucibleTongsItem.clearHeldJar(tongs);
        this.setChanged();
        return true;
    }

    public boolean tryTakeJar(ItemStack tongs)
    {
        if (!hasJar() || CrucibleTongsItem.hasHeldJar(tongs) || !CrucibleTongsItem.canCarry(tongs, this.jar))
        {
            return false;
        }
        CrucibleTongsItem.setHeldJar(tongs, this.jar);
        this.jar = ItemStack.EMPTY;
        this.meltCooldown = 0;
        this.setChanged();
        return true;
    }

    public void extinguish()
    {
        if (this.level == null || !this.getBlockState().getValue(SmelterBlock.LIT))
        {
            return;
        }
        this.level.setBlock(this.worldPosition, this.getBlockState().setValue(SmelterBlock.LIT, false), Block.UPDATE_ALL);
        this.level.playSound(null, this.worldPosition, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.6F, 1.0F);
        this.setChanged();
    }

    public static void tick(Level level, BlockPos pos, BlockState state, SmelterBlockEntity smelter)
    {
        if (level.isClientSide || !state.getValue(SmelterBlock.LIT))
        {
            return;
        }
        if (smelter.burnRemaining <= 0 && !smelter.consumeFuel())
        {
            smelter.extinguish();
            return;
        }
        smelter.burnRemaining--;
        boolean dirty = smelter.burnRemaining % 20 == 0;
        if (smelter.hasJar() && FiredClayJarBlockEntity.oreOf(smelter.jar) > 0)
        {
            smelter.meltCooldown++;
            if (smelter.meltCooldown >= FiredClayJarBlockEntity.MELT_INTERVAL_TICKS)
            {
                smelter.meltCooldown = 0;
                FiredClayJarBlockEntity.meltStep(smelter.jar);
                dirty = true;
            }
        }
        else if (smelter.meltCooldown != 0)
        {
            smelter.meltCooldown = 0;
            dirty = true;
        }
        if (dirty)
        {
            smelter.setChanged();
        }
    }

    private boolean consumeFuel()
    {
        for (int slot = 0; slot < SLOT_COUNT; slot++)
        {
            ItemStack stack = this.items.get(slot);
            int ticks = SmelterFuel.burnTicks(stack);
            if (ticks <= 0)
            {
                continue;
            }
            this.burnRemaining = ticks;
            stack.shrink(1);
            if (stack.isEmpty())
            {
                this.items.set(slot, ItemStack.EMPTY);
            }
            this.setChanged();
            return true;
        }
        return false;
    }

    @Override
    public int getContainerSize()
    {
        return SLOT_COUNT;
    }

    @Override
    public boolean isEmpty()
    {
        return !hasCoal();
    }

    @Override
    public ItemStack getItem(int slot)
    {
        return this.items.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount)
    {
        ItemStack result = ContainerHelper.removeItem(this.items, slot, amount);
        if (!result.isEmpty())
        {
            this.setChanged();
        }
        return result;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot)
    {
        return ContainerHelper.takeItem(this.items, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack)
    {
        this.items.set(slot, stack);
        if (stack.getCount() > this.getMaxStackSize())
        {
            stack.setCount(this.getMaxStackSize());
        }
        this.setChanged();
    }

    @Override
    public boolean stillValid(Player player)
    {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent()
    {
        this.items.clear();
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack)
    {
        return SmelterFuel.isAccepted(stack);
    }

    @Override
    public Component getDisplayName()
    {
        return Component.translatable("block.primalcraft.smelter");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player)
    {
        return new SmelterMenu(id, inventory, this);
    }

    @Override
    public void setChanged()
    {
        super.setChanged();
        if (this.level != null && !this.level.isClientSide())
        {
            BlockState state = this.getBlockState();
            this.level.sendBlockUpdated(this.worldPosition, state, state, 3);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag)
    {
        super.saveAdditional(tag);
        ContainerHelper.saveAllItems(tag, this.items);
        if (!this.jar.isEmpty())
        {
            tag.put(TAG_JAR, this.jar.save(new CompoundTag()));
        }
        tag.putInt(TAG_BURN, this.burnRemaining);
        tag.putInt(TAG_MELT, this.meltCooldown);
    }

    @Override
    public void load(CompoundTag tag)
    {
        super.load(tag);
        this.items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, this.items);
        this.jar = tag.contains(TAG_JAR) ? ItemStack.of(tag.getCompound(TAG_JAR)) : ItemStack.EMPTY;
        this.burnRemaining = Math.max(0, tag.getInt(TAG_BURN));
        this.meltCooldown = Math.max(0, tag.getInt(TAG_MELT));
    }

    @Override
    public CompoundTag getUpdateTag()
    {
        CompoundTag tag = super.getUpdateTag();
        this.saveAdditional(tag);
        return tag;
    }

    @Override
    public void handleUpdateTag(CompoundTag tag)
    {
        this.load(tag);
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
            this.load(tag);
        }
    }
}
