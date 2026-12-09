package grgs.primalcraft.item;

import grgs.primalcraft.PrimalCraft;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SwordItem;

import java.util.List;

/** Smithing upgrade: area effects (3×3 / improved sweep). Knife excluded. */
public final class AreaMining
{
    public static final String TAG_ROOT = PrimalCraft.MODID + ":AreaMining";

    private AreaMining()
    {
    }

    public static boolean isUpgradeableTool(ItemStack stack)
    {
        if (stack.isEmpty())
        {
            return false;
        }
        var item = stack.getItem();
        if (item instanceof HammerItem || item instanceof KnifeItem)
        {
            return false;
        }
        return item instanceof PickaxeItem
                || item instanceof ShovelItem
                || item instanceof AxeItem
                || item instanceof HoeItem
                || item instanceof ShearsItem
                || item instanceof SwordItem;
    }

    public static boolean hasUpgrade(ItemStack stack)
    {
        return !stack.isEmpty() && stack.getTagElement(TAG_ROOT) != null;
    }

    public static ItemStack apply(ItemStack tool)
    {
        ItemStack out = tool.copy();
        out.getOrCreateTagElement(TAG_ROOT);
        return out;
    }

    public static void appendHoverText(ItemStack stack, List<Component> tooltip)
    {
        if (!hasUpgrade(stack))
        {
            return;
        }
        var item = stack.getItem();
        String key;
        if (item instanceof HoeItem)
        {
            key = "item.primalcraft.area_mining.tooltip.hoe";
        }
        else if (item instanceof ShearsItem)
        {
            key = "item.primalcraft.area_mining.tooltip.shears";
        }
        else if (item instanceof SwordItem)
        {
            key = "item.primalcraft.area_mining.tooltip.sword";
        }
        else if (item instanceof AxeItem)
        {
            key = "item.primalcraft.area_mining.tooltip.axe";
        }
        else
        {
            key = "item.primalcraft.area_mining.tooltip";
        }
        tooltip.add(Component.translatable(key).withStyle(ChatFormatting.GOLD));
    }
}
