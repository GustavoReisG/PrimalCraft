package grgs.primalcraft.item;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import java.util.UUID;
import java.util.function.Consumer;

/** Material trident: vanilla throw/melee + bonus attack damage by tier. */
public class ModTridentItem extends TridentItem
{
    private static final UUID ATTACK_DAMAGE_UUID =
            UUID.fromString("CB3F55D3-645C-4F38-A497-9C13A33DB5CF");
    private static final UUID ATTACK_SPEED_UUID =
            UUID.fromString("FA233E1C-4180-4865-B01B-BCCE9785ACA3");

    private final RangedWeaponTier tier;
    private final Multimap<Attribute, AttributeModifier> defaultModifiers;

    public ModTridentItem(RangedWeaponTier tier, Properties properties)
    {
        super(properties);
        this.tier = tier;
        float damage = 8.0f + tier.bonusDamage();
        ImmutableMultimap.Builder<Attribute, AttributeModifier> builder = ImmutableMultimap.builder();
        builder.put(Attributes.ATTACK_DAMAGE, new AttributeModifier(
                ATTACK_DAMAGE_UUID, "Tool modifier", damage, AttributeModifier.Operation.ADDITION));
        builder.put(Attributes.ATTACK_SPEED, new AttributeModifier(
                ATTACK_SPEED_UUID, "Tool modifier", -2.9, AttributeModifier.Operation.ADDITION));
        this.defaultModifiers = builder.build();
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
    public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot)
    {
        return slot == EquipmentSlot.MAINHAND ? this.defaultModifiers : super.getDefaultAttributeModifiers(slot);
    }

    @Override
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair)
    {
        return repairIngredient().test(repair) || super.isValidRepairItem(toRepair, repair);
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer)
    {
        consumer.accept(new IClientItemExtensions()
        {
            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer()
            {
                return grgs.primalcraft.client.ModTridentItemRenderer.INSTANCE;
            }
        });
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
