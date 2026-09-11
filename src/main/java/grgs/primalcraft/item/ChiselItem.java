package grgs.primalcraft.item;

import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TieredItem;

public class ChiselItem extends TieredItem
{
    public ChiselItem(Tier tier, Properties properties)
    {
        super(tier, properties.defaultDurability(tier.getUses()));
    }
}
