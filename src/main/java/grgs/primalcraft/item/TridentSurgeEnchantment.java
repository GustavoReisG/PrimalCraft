package grgs.primalcraft.item;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraft.world.item.enchantment.Enchantments;

/**
 * Riptide-like thrust that works without rain/water, only while airborne.
 * Compatible with Loyalty and Channeling; incompatible with Riptide.
 */
public class TridentSurgeEnchantment extends Enchantment
{
    public TridentSurgeEnchantment()
    {
        super(Rarity.RARE, EnchantmentCategory.TRIDENT, new EquipmentSlot[]{EquipmentSlot.MAINHAND});
    }

    @Override
    public int getMinCost(int level)
    {
        return 10 + level * 7;
    }

    @Override
    public int getMaxCost(int level)
    {
        return 50;
    }

    @Override
    public int getMaxLevel()
    {
        return 3;
    }

    @Override
    public boolean checkCompatibility(Enchantment other)
    {
        return super.checkCompatibility(other) && other != Enchantments.RIPTIDE;
    }
}
