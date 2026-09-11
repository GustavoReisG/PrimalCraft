package grgs.primalcraft.item;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraftforge.common.ToolAction;

public class KnifeItem extends SwordItem
{
    /** Farmer's Delight / Butcher's Delight cutting-board action. */
    public static final ToolAction KNIFE_DIG = ToolAction.get("knife_dig");
    /** Farmer's Delight harvest / scavenging action. */
    public static final ToolAction KNIFE_HARVEST = ToolAction.get("knife_harvest");

    public KnifeItem(Tier tier, Properties properties)
    {
        super(tier, 1, -1.6f, properties);
    }

    @Override
    public boolean canPerformAction(ItemStack stack, ToolAction toolAction)
    {
        return toolAction.equals(KNIFE_DIG)
                || toolAction.equals(KNIFE_HARVEST)
                || super.canPerformAction(stack, toolAction);
    }
}
