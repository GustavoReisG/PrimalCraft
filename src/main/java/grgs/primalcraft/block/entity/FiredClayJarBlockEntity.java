package grgs.primalcraft.block.entity;

import grgs.primalcraft.block.FiredClayJarBlock;
import grgs.primalcraft.block.ModBlocks;
import grgs.primalcraft.pottery.ClayJarSize;
import grgs.primalcraft.pottery.JarMetal;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/**
 * Fired jar contents: raw-ore fluid ({@code oreMb}) melts into molten on a lit primal oven.
 * 250 mb = 1 raw / 1 ingot worth. Conversion ~10 mb every 8 ticks ≈ 10 s per ore.
 */
public class FiredClayJarBlockEntity extends BlockEntity
{
    public static final String TAG_METAL = "Metal";
    public static final String TAG_ORE_MB = "OreMb";
    public static final String TAG_MOLTEN_MB = "MoltenMb";

    /** 10 mb × 25 steps × 8 ticks = 200 ticks ≈ 10 s per 250 mb ore. */
    public static final int MELT_STEP_MB = 10;
    public static final int MELT_INTERVAL_TICKS = 8;

    private final ClayJarSize jarSize;
    @Nullable
    private JarMetal metal;
    private int oreMb;
    private int moltenMb;
    private int meltCooldown;

    public FiredClayJarBlockEntity(BlockPos pos, BlockState state)
    {
        super(ModBlockEntities.FIRED_CLAY_JAR.get(), pos, state);
        this.jarSize = state.getBlock() instanceof FiredClayJarBlock jar
                ? jar.getJarSize()
                : ClayJarSize.TINY;
    }

    public ClayJarSize getJarSize()
    {
        return jarSize;
    }

    @Nullable
    public JarMetal getMetal()
    {
        return metal;
    }

    public int getOreMb()
    {
        return oreMb;
    }

    public int getMoltenMb()
    {
        return moltenMb;
    }

    public int getTotalMb()
    {
        return oreMb + moltenMb;
    }

    public int getCapacityMb()
    {
        return jarSize.capacityMb();
    }

    public int getFreeMb()
    {
        return Math.max(0, getCapacityMb() - getTotalMb());
    }

    public boolean isEmpty()
    {
        return oreMb <= 0 && moltenMb <= 0;
    }

    /** True when contents exist and every mb is molten (ore face → metal block render). */
    public boolean isFullyMolten()
    {
        return moltenMb > 0 && oreMb <= 0;
    }

    public float fillFraction()
    {
        int cap = getCapacityMb();
        return cap <= 0 ? 0f : getTotalMb() / (float) cap;
    }

    public boolean tryInsertRaw(JarMetal incoming)
    {
        if (getFreeMb() < ClayJarSize.MB_PER_ORE)
        {
            return false;
        }
        if (metal != null && metal != incoming)
        {
            return false;
        }
        metal = incoming;
        oreMb += ClayJarSize.MB_PER_ORE;
        setChanged();
        sync();
        return true;
    }

    /**
     * Removes one raw (250 mb ore) if nothing has melted yet.
     * @return raw stack, or empty if locked / insufficient ore
     */
    public ItemStack tryExtractRaw()
    {
        if (moltenMb > 0 || oreMb < ClayJarSize.MB_PER_ORE || metal == null)
        {
            return ItemStack.EMPTY;
        }
        oreMb -= ClayJarSize.MB_PER_ORE;
        ItemStack out = new ItemStack(metal.rawItem());
        if (isEmpty())
        {
            metal = null;
        }
        setChanged();
        sync();
        return out;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, FiredClayJarBlockEntity jar)
    {
        if (level.isClientSide)
        {
            return;
        }
        if (jar.oreMb <= 0 || !isOnLitOven(level, pos))
        {
            if (jar.meltCooldown != 0)
            {
                jar.meltCooldown = 0;
                jar.setChanged();
            }
            return;
        }
        jar.meltCooldown++;
        if (jar.meltCooldown < MELT_INTERVAL_TICKS)
        {
            return;
        }
        jar.meltCooldown = 0;
        int step = Math.min(MELT_STEP_MB, jar.oreMb);
        jar.oreMb -= step;
        jar.moltenMb += step;
        jar.setChanged();
        jar.sync();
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

    public static Optional<JarMetal> metalOf(ItemStack jar)
    {
        CompoundTag tag = BlockItem.getBlockEntityData(jar);
        if (tag == null)
        {
            return Optional.empty();
        }
        return JarMetal.byId(tag.getString(TAG_METAL));
    }

    public static int moltenOf(ItemStack jar)
    {
        CompoundTag tag = BlockItem.getBlockEntityData(jar);
        return tag == null ? 0 : Math.max(0, tag.getInt(TAG_MOLTEN_MB));
    }

    public static int oreOf(ItemStack jar)
    {
        CompoundTag tag = BlockItem.getBlockEntityData(jar);
        return tag == null ? 0 : Math.max(0, tag.getInt(TAG_ORE_MB));
    }

    /** One melt step on a jar item. Same rate as a jar sitting on a lit oven. */
    public static boolean meltStep(ItemStack jar)
    {
        CompoundTag tag = BlockItem.getBlockEntityData(jar);
        if (tag == null)
        {
            return false;
        }
        int ore = Math.max(0, tag.getInt(TAG_ORE_MB));
        if (ore <= 0)
        {
            return false;
        }
        int step = Math.min(MELT_STEP_MB, ore);
        tag.putInt(TAG_ORE_MB, ore - step);
        tag.putInt(TAG_MOLTEN_MB, Math.max(0, tag.getInt(TAG_MOLTEN_MB)) + step);
        BlockItem.setBlockEntityData(jar, ModBlockEntities.FIRED_CLAY_JAR.get(), tag);
        return true;
    }

    /** Removes {@code mb} molten from a jar item. Returns false if not enough. */
    public static boolean consumeMolten(ItemStack jar, int mb)
    {
        if (mb <= 0)
        {
            return true;
        }
        CompoundTag tag = BlockItem.getBlockEntityData(jar);
        if (tag == null)
        {
            return false;
        }
        int molten = Math.max(0, tag.getInt(TAG_MOLTEN_MB));
        if (molten < mb)
        {
            return false;
        }
        molten -= mb;
        tag.putInt(TAG_MOLTEN_MB, molten);
        int ore = Math.max(0, tag.getInt(TAG_ORE_MB));
        if (ore <= 0 && molten <= 0)
        {
            tag.remove(TAG_METAL);
            tag.putInt(TAG_ORE_MB, 0);
        }
        BlockItem.setBlockEntityData(jar, ModBlockEntities.FIRED_CLAY_JAR.get(), tag);
        return true;
    }

    public void loadFromItem(ItemStack stack)
    {
        CompoundTag tag = BlockItem.getBlockEntityData(stack);
        if (tag != null)
        {
            readContents(tag);
        }
    }

    public ItemStack createDrop(ItemStack blank)
    {
        if (isEmpty())
        {
            return blank;
        }
        CompoundTag tag = new CompoundTag();
        writeContents(tag);
        BlockItem.setBlockEntityData(blank, getType(), tag);
        return blank;
    }

    private void writeContents(CompoundTag tag)
    {
        if (metal != null)
        {
            tag.putString(TAG_METAL, metal.id());
        }
        tag.putInt(TAG_ORE_MB, oreMb);
        tag.putInt(TAG_MOLTEN_MB, moltenMb);
    }

    private void readContents(CompoundTag tag)
    {
        metal = JarMetal.byId(tag.getString(TAG_METAL)).orElse(null);
        oreMb = Math.max(0, tag.getInt(TAG_ORE_MB));
        moltenMb = Math.max(0, tag.getInt(TAG_MOLTEN_MB));
        if (oreMb + moltenMb > getCapacityMb())
        {
            int overflow = oreMb + moltenMb - getCapacityMb();
            oreMb = Math.max(0, oreMb - overflow);
        }
        if (oreMb <= 0 && moltenMb <= 0)
        {
            metal = null;
        }
        meltCooldown = 0;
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
        writeContents(tag);
        tag.putInt("MeltCooldown", meltCooldown);
    }

    @Override
    public void load(CompoundTag tag)
    {
        super.load(tag);
        readContents(tag);
        meltCooldown = tag.getInt("MeltCooldown");
    }

    @Override
    public CompoundTag getUpdateTag()
    {
        CompoundTag tag = super.getUpdateTag();
        writeContents(tag);
        return tag;
    }

    @Override
    public void handleUpdateTag(CompoundTag tag)
    {
        readContents(tag);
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
            readContents(tag);
        }
    }
}
