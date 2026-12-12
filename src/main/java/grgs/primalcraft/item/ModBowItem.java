package grgs.primalcraft.item;

import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

/** Material bow: vanilla bow behaviour + flat projectile damage bonus. */
public class ModBowItem extends BowItem
{
    private final RangedWeaponTier tier;

    public ModBowItem(RangedWeaponTier tier, Properties properties)
    {
        super(properties);
        this.tier = tier;
    }

    public RangedWeaponTier tier()
    {
        return tier;
    }

    public float bonusDamage()
    {
        return tier.bonusDamage();
    }

    @Override
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair)
    {
        return repairIngredient().test(repair) || super.isValidRepairItem(toRepair, repair);
    }

    private Ingredient repairIngredient()
    {
        return switch (tier)
        {
            case COPPER -> Ingredient.of(Items.COPPER_INGOT);
            case GOLD -> Ingredient.of(Items.GOLD_INGOT);
            case IRON -> Ingredient.of(Items.IRON_INGOT);
            case AMETHYST -> Ingredient.of(Items.AMETHYST_SHARD);
            case DIAMOND -> Ingredient.of(Items.DIAMOND);
            case OBSIDIAN -> Ingredient.of(ModItems.OBSIDIAN_SHARD.get());
            case NETHERITE -> Ingredient.of(Items.NETHERITE_INGOT);
        };
    }
}
