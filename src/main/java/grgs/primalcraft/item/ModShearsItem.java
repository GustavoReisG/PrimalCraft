package grgs.primalcraft.item;

import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.Tier;

/** Material shears (crafted from two knife blades). */
public class ModShearsItem extends ShearsItem
{
    public ModShearsItem(Tier tier, Properties properties)
    {
        super(properties.defaultDurability(tier.getUses()));
    }
}
