package grgs.primalcraft.item;

import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Tier;

/**
 * Mining / crushing hammer — digs like a pickaxe.
 * Stone is crushed down a tier; ores have a chance of bonus drops (see ModEvents).
 */
public class HammerItem extends PickaxeItem
{
    public HammerItem(Tier tier, Properties properties)
    {
        super(tier, 1, -2.8f, properties);
    }
}
