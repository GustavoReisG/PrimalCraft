package grgs.primalcraft.block.entity;

import grgs.primalcraft.block.IwsCrafting;
import grgs.primalcraft.block.WorkStationCrafting;
import grgs.primalcraft.block.WorkStationLogs;
import grgs.primalcraft.block.WorkStationModelData;
import grgs.primalcraft.item.ArmorPlating;
import grgs.primalcraft.item.RangedWeaponUpgrade;
import grgs.primalcraft.item.ShieldPlating;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;

import java.util.Optional;

/**
 * Full work table: IWS craft/knapping/mold surface + dynamic log legs.
 */
public class WorkStationBlockEntity extends ImprovisedWorkStationBlockEntity
{
    public static final String TAG_LOG = "Log";

    private ResourceLocation logId = WorkStationLogs.DEFAULT_LOG_ID;

    public WorkStationBlockEntity(BlockPos pos, BlockState state)
    {
        super(ModBlockEntities.WORK_STATION.get(), pos, state);
    }

    public ResourceLocation getLogId()
    {
        return logId != null ? logId : WorkStationLogs.DEFAULT_LOG_ID;
    }

    public Block getLog()
    {
        return WorkStationLogs.fromId(getLogId());
    }

    public void setLogId(ResourceLocation id)
    {
        this.logId = id != null ? id : WorkStationLogs.DEFAULT_LOG_ID;
        setChanged();
        refreshModel();
        syncWood();
    }

    @Override
    public void onLoad()
    {
        super.onLoad();
        refreshModel();
    }

    private void refreshModel()
    {
        requestModelDataUpdate();
        if (level != null && level.isClientSide)
        {
            BlockState state = getBlockState();
            level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_ALL);
        }
    }

    private void syncWood()
    {
        if (level != null && !level.isClientSide)
        {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public ModelData getModelData()
    {
        return ModelData.builder().with(WorkStationModelData.LOG, getLogId()).build();
    }

    @Override
    public boolean tryPlace(ItemStack stack)
    {
        if (hasKnapping() || hasMold() || stack.isEmpty())
        {
            return false;
        }
        if (!WorkStationCrafting.canAdd(items, stack) && !IwsCrafting.canAdd(items, stack))
        {
            return false;
        }
        items.add(stack.copyWithCount(1));
        setChanged();
        syncWood();
        return true;
    }

    @Override
    public boolean tryCompleteCraft()
    {
        if (hasKnapping() || hasMold())
        {
            return false;
        }
        Optional<ItemStack> plated = ArmorPlating.tryPlate(items);
        if (plated.isEmpty())
        {
            plated = ShieldPlating.tryPlate(items);
        }
        if (plated.isPresent())
        {
            items.clear();
            items.add(plated.get());
            setChanged();
            syncWood();
            return true;
        }
        Optional<ItemStack> crafted = RangedWeaponUpgrade.tryCraft(items);
        if (crafted.isEmpty())
        {
            crafted = WorkStationCrafting.tryCraft(items);
        }
        if (crafted.isEmpty())
        {
            crafted = IwsCrafting.tryCraft(items);
        }
        if (crafted.isEmpty())
        {
            return false;
        }
        items.clear();
        items.add(crafted.get());
        setChanged();
        syncWood();
        return true;
    }

    @Override
    protected void saveAdditional(CompoundTag tag)
    {
        super.saveAdditional(tag);
        tag.putString(TAG_LOG, getLogId().toString());
    }

    @Override
    public void load(CompoundTag tag)
    {
        super.load(tag);
        if (tag.contains(TAG_LOG))
        {
            ResourceLocation id = ResourceLocation.tryParse(tag.getString(TAG_LOG));
            logId = id != null ? id : WorkStationLogs.DEFAULT_LOG_ID;
        }
        refreshModel();
    }
}
