package grgs.primalcraft.item;

import grgs.primalcraft.block.ModBlocks;
import grgs.primalcraft.block.WorkStationLogs;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.ForgeRegistries;

/** Work station item that remembers which log was used for the legs. */
public class WorkStationBlockItem extends BlockItem
{
    public static final String TAG_LOG = "Log";

    public WorkStationBlockItem(Properties properties)
    {
        super(ModBlocks.WORK_STATION.get(), properties);
    }

    public static ItemStack create(Block log)
    {
        ItemStack stack = new ItemStack(ModItems.WORK_STATION.get());
        setLog(stack, WorkStationLogs.idOf(log).orElse(WorkStationLogs.DEFAULT_LOG_ID));
        return stack;
    }

    public static ItemStack create(ResourceLocation logId)
    {
        ItemStack stack = new ItemStack(ModItems.WORK_STATION.get());
        setLog(stack, logId != null ? logId : WorkStationLogs.DEFAULT_LOG_ID);
        return stack;
    }

    public static void setLog(ItemStack stack, ResourceLocation logId)
    {
        if (stack.isEmpty() || logId == null)
        {
            return;
        }
        CompoundTag be = stack.getOrCreateTagElement("BlockEntityTag");
        be.putString(TAG_LOG, logId.toString());
    }

    public static ResourceLocation getLogId(ItemStack stack)
    {
        CompoundTag be = BlockItem.getBlockEntityData(stack);
        if (be != null && be.contains(TAG_LOG))
        {
            ResourceLocation id = ResourceLocation.tryParse(be.getString(TAG_LOG));
            if (id != null)
            {
                return id;
            }
        }
        return WorkStationLogs.DEFAULT_LOG_ID;
    }

    public static Block getLog(ItemStack stack)
    {
        return WorkStationLogs.fromId(getLogId(stack));
    }

    @Override
    public Component getName(ItemStack stack)
    {
        Block log = getLog(stack);
        ResourceLocation id = ForgeRegistries.BLOCKS.getKey(log);
        Component woodName = log.getName();
        if (id != null && id.getNamespace().equals("minecraft"))
        {
            return Component.translatable("block.primalcraft.work_station.named", woodName);
        }
        return Component.translatable("block.primalcraft.work_station.named", woodName);
    }
}
