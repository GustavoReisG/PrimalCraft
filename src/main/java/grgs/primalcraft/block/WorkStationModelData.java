package grgs.primalcraft.block;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.model.data.ModelProperty;

/** Shared model data key for work-station log texture remapping. */
public final class WorkStationModelData
{
    public static final ModelProperty<ResourceLocation> LOG = new ModelProperty<>();

    private WorkStationModelData()
    {
    }
}
