package grgs.primalcraft.item;

import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import java.util.function.Consumer;

/** PrimalCraft shield (small buckler or plated large/small variants). */
public class ModShieldItem extends ShieldItem
{
    public enum Form
    {
        LARGE,
        SMALL
    }

    private final Form form;
    private final ShieldTier tier;

    public ModShieldItem(Form form, ShieldTier tier, Properties properties)
    {
        super(properties);
        this.form = form;
        this.tier = tier;
    }

    public Form form()
    {
        return form;
    }

    public ShieldTier tier()
    {
        return tier;
    }

    public boolean isSmall()
    {
        return form == Form.SMALL;
    }

    @Override
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair)
    {
        return repair.is(ItemTags.PLANKS) || super.isValidRepairItem(toRepair, repair);
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer)
    {
        grgs.primalcraft.client.ModShieldClient.init(consumer, this);
    }
}
