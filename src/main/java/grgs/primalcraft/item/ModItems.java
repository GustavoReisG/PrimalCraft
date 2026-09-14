package grgs.primalcraft.item;

import grgs.primalcraft.PrimalCraft;
import grgs.primalcraft.block.ModBlocks;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems
{
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, PrimalCraft.MODID);

    // Placeable ground blocks
    public static final RegistryObject<Item> SMALL_STONE = ITEMS.register("small_stone",
            () -> new SmallStoneItem(ModBlocks.SMALL_STONE.get(), new Item.Properties()));
    public static final RegistryObject<Item> SMALL_STICK = ITEMS.register("small_stick",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> NATURAL_FIBER = ITEMS.register("natural_fiber",
            () -> new Item(new Item.Properties()));
    // Flint / Stick blocks are placed with vanilla minecraft:flint and minecraft:stick
    public static final RegistryObject<Item> FLINT_SHARD = ITEMS.register("flint_shard",
            () -> new FlintShardItem(new Item.Properties()));

    // Materials
    public static final RegistryObject<Item> OBSIDIAN_SHARD = ITEMS.register("obsidian_shard",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> SANDPAP = ITEMS.register("sandpaper",
            () -> new Item(new Item.Properties().durability(64)));

    // Flint tools (armor: leather)
    public static final RegistryObject<Item> FLINT_SWORD = ITEMS.register("flint_sword",
            () -> new SwordItem(ModToolTiers.FLINT, 3, -2.4f, new Item.Properties()));
    public static final RegistryObject<Item> FLINT_PICKAXE = ITEMS.register("flint_pickaxe",
            () -> new PickaxeItem(ModToolTiers.FLINT, 1, -2.8f, new Item.Properties()));
    public static final RegistryObject<Item> FLINT_SHOVEL = ITEMS.register("flint_shovel",
            () -> new ShovelItem(ModToolTiers.FLINT, 1.5f, -3.0f, new Item.Properties()));
    public static final RegistryObject<Item> FLINT_AXE = ITEMS.register("flint_axe",
            () -> new AxeItem(ModToolTiers.FLINT, 6.0f, -3.1f, new Item.Properties()));
    public static final RegistryObject<Item> FLINT_HOE = ITEMS.register("flint_hoe",
            () -> new HoeItem(ModToolTiers.FLINT, -1, -2.0f, new Item.Properties()));

    // Obsidian tools
    public static final RegistryObject<Item> OBSIDIAN_SWORD = ITEMS.register("obsidian_sword",
            () -> new SwordItem(ModToolTiers.OBSIDIAN, 3, -2.4f, new Item.Properties()));
    public static final RegistryObject<Item> OBSIDIAN_PICKAXE = ITEMS.register("obsidian_pickaxe",
            () -> new PickaxeItem(ModToolTiers.OBSIDIAN, 1, -2.8f, new Item.Properties()));
    public static final RegistryObject<Item> OBSIDIAN_SHOVEL = ITEMS.register("obsidian_shovel",
            () -> new ShovelItem(ModToolTiers.OBSIDIAN, 1.5f, -3.0f, new Item.Properties()));
    public static final RegistryObject<Item> OBSIDIAN_AXE = ITEMS.register("obsidian_axe",
            () -> new AxeItem(ModToolTiers.OBSIDIAN, 5.5f, -3.0f, new Item.Properties()));
    public static final RegistryObject<Item> OBSIDIAN_HOE = ITEMS.register("obsidian_hoe",
            () -> new HoeItem(ModToolTiers.OBSIDIAN, -2, -1.0f, new Item.Properties()));

    // Obsidian armor
    public static final RegistryObject<Item> OBSIDIAN_HELMET = ITEMS.register("obsidian_helmet",
            () -> new ArmorItem(ModArmorMaterials.OBSIDIAN, ArmorItem.Type.HELMET, new Item.Properties()));
    public static final RegistryObject<Item> OBSIDIAN_CHESTPLATE = ITEMS.register("obsidian_chestplate",
            () -> new ArmorItem(ModArmorMaterials.OBSIDIAN, ArmorItem.Type.CHESTPLATE, new Item.Properties()));
    public static final RegistryObject<Item> OBSIDIAN_LEGGINGS = ITEMS.register("obsidian_leggings",
            () -> new ArmorItem(ModArmorMaterials.OBSIDIAN, ArmorItem.Type.LEGGINGS, new Item.Properties()));
    public static final RegistryObject<Item> OBSIDIAN_BOOTS = ITEMS.register("obsidian_boots",
            () -> new ArmorItem(ModArmorMaterials.OBSIDIAN, ArmorItem.Type.BOOTS, new Item.Properties()));

    // Copper tools
    public static final RegistryObject<Item> COPPER_SWORD = ITEMS.register("copper_sword",
            () -> new SwordItem(ModToolTiers.COPPER, 3, -2.4f, new Item.Properties()));
    public static final RegistryObject<Item> COPPER_PICKAXE = ITEMS.register("copper_pickaxe",
            () -> new PickaxeItem(ModToolTiers.COPPER, 1, -2.8f, new Item.Properties()));
    public static final RegistryObject<Item> COPPER_SHOVEL = ITEMS.register("copper_shovel",
            () -> new ShovelItem(ModToolTiers.COPPER, 1.5f, -3.0f, new Item.Properties()));
    public static final RegistryObject<Item> COPPER_AXE = ITEMS.register("copper_axe",
            () -> new AxeItem(ModToolTiers.COPPER, 6.0f, -3.1f, new Item.Properties()));
    public static final RegistryObject<Item> COPPER_HOE = ITEMS.register("copper_hoe",
            () -> new HoeItem(ModToolTiers.COPPER, -1, -2.0f, new Item.Properties()));

    // Copper armor
    public static final RegistryObject<Item> COPPER_HELMET = ITEMS.register("copper_helmet",
            () -> new ArmorItem(ModArmorMaterials.COPPER, ArmorItem.Type.HELMET, new Item.Properties()));
    public static final RegistryObject<Item> COPPER_CHESTPLATE = ITEMS.register("copper_chestplate",
            () -> new ArmorItem(ModArmorMaterials.COPPER, ArmorItem.Type.CHESTPLATE, new Item.Properties()));
    public static final RegistryObject<Item> COPPER_LEGGINGS = ITEMS.register("copper_leggings",
            () -> new ArmorItem(ModArmorMaterials.COPPER, ArmorItem.Type.LEGGINGS, new Item.Properties()));
    public static final RegistryObject<Item> COPPER_BOOTS = ITEMS.register("copper_boots",
            () -> new ArmorItem(ModArmorMaterials.COPPER, ArmorItem.Type.BOOTS, new Item.Properties()));

    // Amethyst tools
    public static final RegistryObject<Item> AMETHYST_SWORD = ITEMS.register("amethyst_sword",
            () -> new SwordItem(ModToolTiers.AMETHYST, 3, -2.4f, new Item.Properties()));
    public static final RegistryObject<Item> AMETHYST_PICKAXE = ITEMS.register("amethyst_pickaxe",
            () -> new PickaxeItem(ModToolTiers.AMETHYST, 1, -2.8f, new Item.Properties()));
    public static final RegistryObject<Item> AMETHYST_SHOVEL = ITEMS.register("amethyst_shovel",
            () -> new ShovelItem(ModToolTiers.AMETHYST, 1.5f, -3.0f, new Item.Properties()));
    public static final RegistryObject<Item> AMETHYST_AXE = ITEMS.register("amethyst_axe",
            () -> new AxeItem(ModToolTiers.AMETHYST, 5.0f, -3.0f, new Item.Properties()));
    public static final RegistryObject<Item> AMETHYST_HOE = ITEMS.register("amethyst_hoe",
            () -> new HoeItem(ModToolTiers.AMETHYST, -3, 0.0f, new Item.Properties()));

    // Amethyst armor
    public static final RegistryObject<Item> AMETHYST_HELMET = ITEMS.register("amethyst_helmet",
            () -> new ArmorItem(ModArmorMaterials.AMETHYST, ArmorItem.Type.HELMET, new Item.Properties()));
    public static final RegistryObject<Item> AMETHYST_CHESTPLATE = ITEMS.register("amethyst_chestplate",
            () -> new ArmorItem(ModArmorMaterials.AMETHYST, ArmorItem.Type.CHESTPLATE, new Item.Properties()));
    public static final RegistryObject<Item> AMETHYST_LEGGINGS = ITEMS.register("amethyst_leggings",
            () -> new ArmorItem(ModArmorMaterials.AMETHYST, ArmorItem.Type.LEGGINGS, new Item.Properties()));
    public static final RegistryObject<Item> AMETHYST_BOOTS = ITEMS.register("amethyst_boots",
            () -> new ArmorItem(ModArmorMaterials.AMETHYST, ArmorItem.Type.BOOTS, new Item.Properties()));

    // Knives
    public static final RegistryObject<Item> FLINT_KNIFE = ITEMS.register("flint_knife",
            () -> new KnifeItem(ModToolTiers.FLINT, new Item.Properties()));
    public static final RegistryObject<Item> OBSIDIAN_KNIFE = ITEMS.register("obsidian_knife",
            () -> new KnifeItem(ModToolTiers.OBSIDIAN, new Item.Properties()));
    public static final RegistryObject<Item> COPPER_KNIFE = ITEMS.register("copper_knife",
            () -> new KnifeItem(ModToolTiers.COPPER, new Item.Properties()));
    public static final RegistryObject<Item> AMETHYST_KNIFE = ITEMS.register("amethyst_knife",
            () -> new KnifeItem(ModToolTiers.AMETHYST, new Item.Properties()));
    public static final RegistryObject<Item> IRON_KNIFE = ITEMS.register("iron_knife",
            () -> new KnifeItem(Tiers.IRON, new Item.Properties()));
    public static final RegistryObject<Item> GOLDEN_KNIFE = ITEMS.register("golden_knife",
            () -> new KnifeItem(Tiers.GOLD, new Item.Properties()));
    public static final RegistryObject<Item> DIAMOND_KNIFE = ITEMS.register("diamond_knife",
            () -> new KnifeItem(Tiers.DIAMOND, new Item.Properties()));
    public static final RegistryObject<Item> NETHERITE_KNIFE = ITEMS.register("netherite_knife",
            () -> new KnifeItem(Tiers.NETHERITE, new Item.Properties().fireResistant()));

    // Chisels (talhadeira)
    public static final RegistryObject<Item> WOODEN_CHISEL = ITEMS.register("wooden_chisel",
            () -> new ChiselItem(Tiers.WOOD, new Item.Properties()));
    public static final RegistryObject<Item> COPPER_CHISEL = ITEMS.register("copper_chisel",
            () -> new ChiselItem(ModToolTiers.COPPER, new Item.Properties()));
    public static final RegistryObject<Item> IRON_CHISEL = ITEMS.register("iron_chisel",
            () -> new ChiselItem(Tiers.IRON, new Item.Properties()));
    public static final RegistryObject<Item> GOLDEN_CHISEL = ITEMS.register("golden_chisel",
            () -> new ChiselItem(Tiers.GOLD, new Item.Properties()));
    public static final RegistryObject<Item> NETHERITE_CHISEL = ITEMS.register("netherite_chisel",
            () -> new ChiselItem(Tiers.NETHERITE, new Item.Properties().fireResistant()));

    // Tool / armor parts
    public static final RegistryObject<Item> WOODEN_PICKAXE_HEAD = part("wooden_pickaxe_head");
    public static final RegistryObject<Item> WOODEN_SHOVEL_HEAD = part("wooden_shovel_head");
    public static final RegistryObject<Item> WOODEN_AXE_HEAD = part("wooden_axe_head");
    public static final RegistryObject<Item> WOODEN_BLADE = part("wooden_blade");
    public static final RegistryObject<Item> WOODEN_ARMOR_PLATE = part("wooden_armor_plate");

    public static final RegistryObject<Item> FLINT_PICKAXE_HEAD = part("flint_pickaxe_head");
    public static final RegistryObject<Item> FLINT_SHOVEL_HEAD = part("flint_shovel_head");
    public static final RegistryObject<Item> FLINT_AXE_HEAD = part("flint_axe_head");
    public static final RegistryObject<Item> FLINT_HOE_HEAD = part("flint_hoe_head");
    public static final RegistryObject<Item> FLINT_BLADE = part("flint_blade");
    public static final RegistryObject<Item> FLINT_LONGBLADE = part("flint_longblade");
    public static final RegistryObject<Item> FLINT_SWORD_SUPPORT = part("flint_sword_support");
    public static final RegistryObject<Item> FLINT_ARMOR_PLATE = part("flint_armor_plate");

    public static final RegistryObject<Item> OBSIDIAN_PICKAXE_HEAD = part("obsidian_pickaxe_head");
    public static final RegistryObject<Item> OBSIDIAN_SHOVEL_HEAD = part("obsidian_shovel_head");
    public static final RegistryObject<Item> OBSIDIAN_AXE_HEAD = part("obsidian_axe_head");
    public static final RegistryObject<Item> OBSIDIAN_HOE_HEAD = part("obsidian_hoe_head");
    public static final RegistryObject<Item> OBSIDIAN_BLADE = part("obsidian_blade");
    public static final RegistryObject<Item> OBSIDIAN_LONGBLADE = part("obsidian_longblade");
    public static final RegistryObject<Item> OBSIDIAN_SWORD_SUPPORT = part("obsidian_sword_support");
    public static final RegistryObject<Item> OBSIDIAN_ARMOR_PLATE = part("obsidian_armor_plate");

    public static final RegistryObject<Item> COPPER_PICKAXE_HEAD = part("copper_pickaxe_head");
    public static final RegistryObject<Item> COPPER_SHOVEL_HEAD = part("copper_shovel_head");
    public static final RegistryObject<Item> COPPER_AXE_HEAD = part("copper_axe_head");
    public static final RegistryObject<Item> COPPER_HOE_HEAD = part("copper_hoe_head");
    public static final RegistryObject<Item> COPPER_BLADE = part("copper_blade");
    public static final RegistryObject<Item> COPPER_LONGBLADE = part("copper_longblade");
    public static final RegistryObject<Item> COPPER_SWORD_SUPPORT = part("copper_sword_support");
    public static final RegistryObject<Item> COPPER_ARMOR_PLATE = part("copper_armor_plate");

    public static final RegistryObject<Item> AMETHYST_PICKAXE_HEAD = part("amethyst_pickaxe_head");
    public static final RegistryObject<Item> AMETHYST_SHOVEL_HEAD = part("amethyst_shovel_head");
    public static final RegistryObject<Item> AMETHYST_AXE_HEAD = part("amethyst_axe_head");
    public static final RegistryObject<Item> AMETHYST_HOE_HEAD = part("amethyst_hoe_head");
    public static final RegistryObject<Item> AMETHYST_BLADE = part("amethyst_blade");
    public static final RegistryObject<Item> AMETHYST_LONGBLADE = part("amethyst_longblade");
    public static final RegistryObject<Item> AMETHYST_SWORD_SUPPORT = part("amethyst_sword_support");
    public static final RegistryObject<Item> AMETHYST_ARMOR_PLATE = part("amethyst_armor_plate");

    public static final RegistryObject<Item> IRON_PICKAXE_HEAD = part("iron_pickaxe_head");
    public static final RegistryObject<Item> IRON_SHOVEL_HEAD = part("iron_shovel_head");
    public static final RegistryObject<Item> IRON_AXE_HEAD = part("iron_axe_head");
    public static final RegistryObject<Item> IRON_HOE_HEAD = part("iron_hoe_head");
    public static final RegistryObject<Item> IRON_BLADE = part("iron_blade");
    public static final RegistryObject<Item> IRON_LONGBLADE = part("iron_longblade");
    public static final RegistryObject<Item> IRON_SWORD_SUPPORT = part("iron_sword_support");
    public static final RegistryObject<Item> IRON_ARMOR_PLATE = part("iron_armor_plate");

    public static final RegistryObject<Item> GOLDEN_PICKAXE_HEAD = part("golden_pickaxe_head");
    public static final RegistryObject<Item> GOLDEN_SHOVEL_HEAD = part("golden_shovel_head");
    public static final RegistryObject<Item> GOLDEN_AXE_HEAD = part("golden_axe_head");
    public static final RegistryObject<Item> GOLDEN_HOE_HEAD = part("golden_hoe_head");
    public static final RegistryObject<Item> GOLDEN_BLADE = part("golden_blade");
    public static final RegistryObject<Item> GOLDEN_LONGBLADE = part("golden_longblade");
    public static final RegistryObject<Item> GOLDEN_SWORD_SUPPORT = part("golden_sword_support");
    public static final RegistryObject<Item> GOLDEN_ARMOR_PLATE = part("golden_armor_plate");

    public static final RegistryObject<Item> DIAMOND_PICKAXE_HEAD = part("diamond_pickaxe_head");
    public static final RegistryObject<Item> DIAMOND_SHOVEL_HEAD = part("diamond_shovel_head");
    public static final RegistryObject<Item> DIAMOND_AXE_HEAD = part("diamond_axe_head");
    public static final RegistryObject<Item> DIAMOND_HOE_HEAD = part("diamond_hoe_head");
    public static final RegistryObject<Item> DIAMOND_BLADE = part("diamond_blade");
    public static final RegistryObject<Item> DIAMOND_LONGBLADE = part("diamond_longblade");
    public static final RegistryObject<Item> DIAMOND_SWORD_SUPPORT = part("diamond_sword_support");
    public static final RegistryObject<Item> DIAMOND_ARMOR_PLATE = part("diamond_armor_plate");

    public static final RegistryObject<Item> NETHERITE_PICKAXE_HEAD = part("netherite_pickaxe_head");
    public static final RegistryObject<Item> NETHERITE_SHOVEL_HEAD = part("netherite_shovel_head");
    public static final RegistryObject<Item> NETHERITE_AXE_HEAD = part("netherite_axe_head");
    public static final RegistryObject<Item> NETHERITE_HOE_HEAD = part("netherite_hoe_head");
    public static final RegistryObject<Item> NETHERITE_BLADE = part("netherite_blade");
    public static final RegistryObject<Item> NETHERITE_LONGBLADE = part("netherite_longblade");
    public static final RegistryObject<Item> NETHERITE_SWORD_SUPPORT = part("netherite_sword_support");
    public static final RegistryObject<Item> NETHERITE_ARMOR_PLATE = part("netherite_armor_plate");

    private static RegistryObject<Item> part(String name)
    {
        return ITEMS.register(name, () -> new Item(new Item.Properties()));
    }

    public static void register(IEventBus eventBus)
    {
        ITEMS.register(eventBus);
    }

    private ModItems()
    {
    }
}
