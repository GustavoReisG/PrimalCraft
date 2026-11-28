package grgs.primalcraft.block.entity;

import grgs.primalcraft.block.GemCutterBlock;
import grgs.primalcraft.block.GemCutterRecipes;
import grgs.primalcraft.inventory.GemCutterMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class GemCutterBlockEntity extends BlockEntity implements MenuProvider, Container
{
    public static final int SLOT_GEM = 0;
    public static final int SLOT_RESULT = 1;
    public static final int SLOT_COUNT = 2;

    public static final int CUT_TICKS = 100; // 5 seconds

    private static final String TAG_SELECTED = "Selected";
    private static final String TAG_PROGRESS = "Progress";
    private static final String TAG_SPIN = "Spin";

    private final NonNullList<ItemStack> items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
    private int selectedRecipe = -1;
    private int cutProgress;
    private float spinDegrees;

    public GemCutterBlockEntity(BlockPos pos, BlockState state)
    {
        super(ModBlockEntities.GEM_CUTTER.get(), pos, state);
    }

    public ItemStack getGem()
    {
        return items.get(SLOT_GEM);
    }

    public ItemStack getResult()
    {
        return items.get(SLOT_RESULT);
    }

    public int getSelectedRecipe()
    {
        return selectedRecipe;
    }

    public int getCutProgress()
    {
        return cutProgress;
    }

    public float getSpinDegrees()
    {
        return spinDegrees;
    }

    /** True while an automatic cut is in progress (client uses this for animation). */
    public boolean isCutting()
    {
        return cutProgress > 0;
    }

    public List<GemCutterRecipes.Recipe> availableRecipes()
    {
        return GemCutterRecipes.forGem(getGem());
    }

    public void setSelectedRecipe(int index)
    {
        List<GemCutterRecipes.Recipe> recipes = availableRecipes();
        if (index < 0 || index >= recipes.size())
        {
            selectedRecipe = -1;
        }
        else
        {
            selectedRecipe = index;
        }
        cutProgress = 0;
        setChanged();
        sync();
    }

    public boolean canCut()
    {
        if (getGem().isEmpty())
        {
            return false;
        }
        List<GemCutterRecipes.Recipe> recipes = availableRecipes();
        if (selectedRecipe < 0 || selectedRecipe >= recipes.size())
        {
            return false;
        }
        GemCutterRecipes.Recipe recipe = recipes.get(selectedRecipe);
        if (!getGem().is(recipe.gem()))
        {
            return false;
        }
        ItemStack out = getResult();
        ItemStack made = recipe.resultStack();
        return out.isEmpty() || (ItemStack.isSameItemSameTags(out, made) && out.getCount() < out.getMaxStackSize());
    }

    /** Server tick: with gem + recipe selected, run the cut automatically. */
    public static void serverTick(Level level, BlockPos pos, BlockState state, GemCutterBlockEntity cutter)
    {
        if (level.isClientSide)
        {
            return;
        }
        cutter.tickCut();
    }

    private void tickCut()
    {
        if (!canCut())
        {
            if (cutProgress != 0)
            {
                cutProgress = 0;
                setChanged();
                sync();
            }
            return;
        }

        cutProgress++;
        spinDegrees = (spinDegrees + 18.0f) % 360.0f;
        if (cutProgress % 5 == 0)
        {
            level.playSound(null, worldPosition, SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS,
                    0.35f, 1.2f + level.random.nextFloat() * 0.2f);
        }
        spawnCutParticles();
        if (cutProgress >= CUT_TICKS)
        {
            finishCut();
        }
        setChanged();
        // Sync every few ticks so clients see push/particles progress without spam.
        if (cutProgress == 1 || cutProgress % 4 == 0 || cutProgress >= CUT_TICKS)
        {
            sync();
        }
    }

    /** Block-break crumbs at the gem/disc contact point while cutting. */
    private void spawnCutParticles()
    {
        if (!(level instanceof ServerLevel server))
        {
            return;
        }
        ItemStack gem = getGem();
        BlockState particleState;
        if (gem.is(Items.DIAMOND))
        {
            particleState = Blocks.DIAMOND_BLOCK.defaultBlockState();
        }
        else if (gem.is(Items.AMETHYST_SHARD))
        {
            particleState = Blocks.AMETHYST_BLOCK.defaultBlockState();
        }
        else
        {
            return;
        }

        float push = Mth.clamp(cutProgress / (float) CUT_TICKS, 0.0f, 1.0f);
        float localZ = Mth.lerp(push, GemCutterBlock.GEM_REST_Z, GemCutterBlock.GEM_CUT_Z);
        Direction facing = getBlockState().hasProperty(GemCutterBlock.FACING)
                ? getBlockState().getValue(GemCutterBlock.FACING)
                : Direction.NORTH;
        Vec3 local = new Vec3(0.5D, 11.5 / 16.0, localZ);
        Vec3 world = localToWorld(facing, local).add(worldPosition.getX(), worldPosition.getY(), worldPosition.getZ());

        server.sendParticles(
                new BlockParticleOption(ParticleTypes.BLOCK, particleState),
                world.x, world.y, world.z,
                4,
                0.08D, 0.04D, 0.08D,
                0.02D);
    }

    /** Convert north-facing local offset into world-space offset for the block's facing. */
    private static Vec3 localToWorld(Direction facing, Vec3 local)
    {
        double x = local.x;
        double y = local.y;
        double z = local.z;
        return switch (facing)
        {
            case SOUTH -> new Vec3(1.0 - x, y, 1.0 - z);
            case WEST -> new Vec3(1.0 - z, y, x);
            case EAST -> new Vec3(z, y, 1.0 - x);
            default -> new Vec3(x, y, z);
        };
    }

    private void finishCut()
    {
        List<GemCutterRecipes.Recipe> recipes = availableRecipes();
        if (selectedRecipe < 0 || selectedRecipe >= recipes.size())
        {
            cutProgress = 0;
            return;
        }
        GemCutterRecipes.Recipe recipe = recipes.get(selectedRecipe);
        ItemStack made = recipe.resultStack();
        ItemStack out = getResult();
        if (out.isEmpty())
        {
            items.set(SLOT_RESULT, made);
        }
        else
        {
            out.grow(1);
        }
        getGem().shrink(1);
        cutProgress = 0;
        if (getGem().isEmpty() || !getGem().is(recipe.gem()))
        {
            selectedRecipe = -1;
        }
        level.playSound(null, worldPosition, SoundEvents.UI_STONECUTTER_TAKE_RESULT, SoundSource.BLOCKS,
                1.0f, 1.0f);
        setChanged();
        sync();
    }

    private void sync()
    {
        if (level != null && !level.isClientSide)
        {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public Component getDisplayName()
    {
        return Component.translatable("block.primalcraft.gem_cutter");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player)
    {
        return new GemCutterMenu(id, inventory, this);
    }

    @Override
    public int getContainerSize()
    {
        return SLOT_COUNT;
    }

    @Override
    public boolean isEmpty()
    {
        for (ItemStack stack : items)
        {
            if (!stack.isEmpty())
            {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack getItem(int slot)
    {
        return items.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount)
    {
        ItemStack stack = ContainerHelper.removeItem(items, slot, amount);
        if (!stack.isEmpty())
        {
            if (slot == SLOT_GEM)
            {
                selectedRecipe = -1;
                cutProgress = 0;
            }
            setChanged();
            sync();
        }
        return stack;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot)
    {
        return ContainerHelper.takeItem(items, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack)
    {
        items.set(slot, stack);
        if (stack.getCount() > getMaxStackSize())
        {
            stack.setCount(getMaxStackSize());
        }
        if (slot == SLOT_GEM)
        {
            selectedRecipe = -1;
            cutProgress = 0;
        }
        setChanged();
        sync();
    }

    @Override
    public boolean stillValid(Player player)
    {
        if (level == null || level.getBlockEntity(worldPosition) != this)
        {
            return false;
        }
        return player.distanceToSqr(worldPosition.getX() + 0.5D, worldPosition.getY() + 0.5D,
                worldPosition.getZ() + 0.5D) <= 64.0D;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack)
    {
        return slot == SLOT_GEM && GemCutterRecipes.isGem(stack);
    }

    @Override
    public void clearContent()
    {
        items.clear();
    }

    @Override
    protected void saveAdditional(CompoundTag tag)
    {
        super.saveAdditional(tag);
        ContainerHelper.saveAllItems(tag, items);
        tag.putInt(TAG_SELECTED, selectedRecipe);
        tag.putInt(TAG_PROGRESS, cutProgress);
        tag.putFloat(TAG_SPIN, spinDegrees);
    }

    @Override
    public void load(CompoundTag tag)
    {
        super.load(tag);
        items.clear();
        ContainerHelper.loadAllItems(tag, items);
        selectedRecipe = tag.getInt(TAG_SELECTED);
        cutProgress = tag.getInt(TAG_PROGRESS);
        spinDegrees = tag.getFloat(TAG_SPIN);
    }

    @Override
    public CompoundTag getUpdateTag()
    {
        return saveWithoutMetadata();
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
    public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt)
    {
        CompoundTag tag = pkt.getTag();
        if (tag != null)
        {
            load(tag);
        }
    }
}
