package grgs.primalcraft.item;

import grgs.primalcraft.PrimalCraft;
import grgs.primalcraft.block.ModBlocks;
import grgs.primalcraft.pottery.ClayJarSize;
import grgs.primalcraft.pottery.ClayMoldType;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SmithingTemplateItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.List;
import java.util.function.Supplier;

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
    public static final RegistryObject<Item> SURVIVAL_GUIDE = ITEMS.register("survival_guide",
            () -> new SurvivalGuideItem(new Item.Properties()));

    /** Wooden round buckler — lighter craft (1 iron + 4 planks). Vanilla shield stays the large wood one. */
    public static final RegistryObject<Item> SMALL_SHIELD = shield("small_shield",
            ModShieldItem.Form.SMALL, ShieldTier.WOOD, false);

    public static final RegistryObject<Item> COPPER_SHIELD = shield("copper_shield",
            ModShieldItem.Form.LARGE, ShieldTier.COPPER, false);
    public static final RegistryObject<Item> COPPER_SMALL_SHIELD = shield("copper_small_shield",
            ModShieldItem.Form.SMALL, ShieldTier.COPPER, false);
    public static final RegistryObject<Item> IRON_SHIELD = shield("iron_shield",
            ModShieldItem.Form.LARGE, ShieldTier.IRON, false);
    public static final RegistryObject<Item> IRON_SMALL_SHIELD = shield("iron_small_shield",
            ModShieldItem.Form.SMALL, ShieldTier.IRON, false);
    public static final RegistryObject<Item> GOLDEN_SHIELD = shield("golden_shield",
            ModShieldItem.Form.LARGE, ShieldTier.GOLD, false);
    public static final RegistryObject<Item> GOLDEN_SMALL_SHIELD = shield("golden_small_shield",
            ModShieldItem.Form.SMALL, ShieldTier.GOLD, false);
    public static final RegistryObject<Item> AMETHYST_SHIELD = shield("amethyst_shield",
            ModShieldItem.Form.LARGE, ShieldTier.AMETHYST, false);
    public static final RegistryObject<Item> AMETHYST_SMALL_SHIELD = shield("amethyst_small_shield",
            ModShieldItem.Form.SMALL, ShieldTier.AMETHYST, false);
    public static final RegistryObject<Item> OBSIDIAN_SHIELD = shield("obsidian_shield",
            ModShieldItem.Form.LARGE, ShieldTier.OBSIDIAN, false);
    public static final RegistryObject<Item> OBSIDIAN_SMALL_SHIELD = shield("obsidian_small_shield",
            ModShieldItem.Form.SMALL, ShieldTier.OBSIDIAN, false);
    public static final RegistryObject<Item> DIAMOND_SHIELD = shield("diamond_shield",
            ModShieldItem.Form.LARGE, ShieldTier.DIAMOND, false);
    public static final RegistryObject<Item> DIAMOND_SMALL_SHIELD = shield("diamond_small_shield",
            ModShieldItem.Form.SMALL, ShieldTier.DIAMOND, false);
    public static final RegistryObject<Item> NETHERITE_SHIELD = shield("netherite_shield",
            ModShieldItem.Form.LARGE, ShieldTier.NETHERITE, true);
    public static final RegistryObject<Item> NETHERITE_SMALL_SHIELD = shield("netherite_small_shield",
            ModShieldItem.Form.SMALL, ShieldTier.NETHERITE, true);

    /** Crushed sand; mix with water (craft or drop in fluid) → clay ball. */
    public static final RegistryObject<Item> FINE_DUST = ITEMS.register("fine_dust",
            () -> new Item(new Item.Properties()));
    // Flint / Stick blocks are placed with vanilla minecraft:flint and minecraft:stick
    public static final RegistryObject<Item> FLINT_PLATE = ITEMS.register("flint_plate",
            () -> new FlintShardItem(new Item.Properties()));
    public static final RegistryObject<Item> CLAY_BLOCK = ITEMS.register("clay_block",
            () -> new ClayBlockItem(new Item.Properties()));
    public static final RegistryObject<Item> CLAY_LARGE_JAR = ITEMS.register("clay_large_jar",
            () -> new ClayJarItem(ModBlocks.CLAY_LARGE_JAR.get(), new Item.Properties()));
    public static final RegistryObject<Item> FIRED_CLAY_LARGE_JAR = ITEMS.register("fired_clay_large_jar",
            () -> new ClayJarItem(ModBlocks.FIRED_CLAY_LARGE_JAR.get(), new Item.Properties()));
    public static final RegistryObject<Item> CLAY_MEDIUM_JAR = ITEMS.register("clay_medium_jar",
            () -> new ClayJarItem(ModBlocks.CLAY_MEDIUM_JAR.get(), new Item.Properties()));
    public static final RegistryObject<Item> FIRED_CLAY_MEDIUM_JAR = ITEMS.register("fired_clay_medium_jar",
            () -> new ClayJarItem(ModBlocks.FIRED_CLAY_MEDIUM_JAR.get(), new Item.Properties()));
    public static final RegistryObject<Item> CLAY_SMALL_JAR = ITEMS.register("clay_small_jar",
            () -> new ClayJarItem(ModBlocks.CLAY_SMALL_JAR.get(), new Item.Properties()));
    public static final RegistryObject<Item> FIRED_CLAY_SMALL_JAR = ITEMS.register("fired_clay_small_jar",
            () -> new ClayJarItem(ModBlocks.FIRED_CLAY_SMALL_JAR.get(), new Item.Properties()));
    public static final RegistryObject<Item> CLAY_TINY_JAR = ITEMS.register("clay_tiny_jar",
            () -> new ClayJarItem(ModBlocks.CLAY_TINY_JAR.get(), new Item.Properties()));
    public static final RegistryObject<Item> FIRED_CLAY_TINY_JAR = ITEMS.register("fired_clay_tiny_jar",
            () -> new ClayJarItem(ModBlocks.FIRED_CLAY_TINY_JAR.get(), new Item.Properties()));
    public static final RegistryObject<Item> CLAY_BUCKET = ITEMS.register("clay_bucket",
            () -> new BlockItem(ModBlocks.CLAY_BUCKET.get(), new Item.Properties()));
    /** Usable empty bucket (dropped when breaking the fired 3D block). Water only. */
    public static final RegistryObject<Item> FIRED_CLAY_BUCKET = ITEMS.register("fired_clay_bucket",
            () -> new FiredClayBucketItem(() -> Fluids.EMPTY, new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> FIRED_CLAY_WATER_BUCKET = ITEMS.register("fired_clay_water_bucket",
            () -> new FiredClayBucketItem(() -> Fluids.WATER,
                    new Item.Properties().craftRemainder(FIRED_CLAY_BUCKET.get()).stacksTo(1)));
    public static final RegistryObject<Item> FIRED_CLAY_COD_BUCKET = mobBucket("fired_clay_cod_bucket",
            () -> EntityType.COD, () -> SoundEvents.BUCKET_EMPTY_FISH);
    public static final RegistryObject<Item> FIRED_CLAY_SALMON_BUCKET = mobBucket("fired_clay_salmon_bucket",
            () -> EntityType.SALMON, () -> SoundEvents.BUCKET_EMPTY_FISH);
    public static final RegistryObject<Item> FIRED_CLAY_PUFFERFISH_BUCKET = mobBucket("fired_clay_pufferfish_bucket",
            () -> EntityType.PUFFERFISH, () -> SoundEvents.BUCKET_EMPTY_FISH);
    public static final RegistryObject<Item> FIRED_CLAY_TROPICAL_FISH_BUCKET = mobBucket("fired_clay_tropical_fish_bucket",
            () -> EntityType.TROPICAL_FISH, () -> SoundEvents.BUCKET_EMPTY_FISH);
    public static final RegistryObject<Item> FIRED_CLAY_AXOLOTL_BUCKET = mobBucket("fired_clay_axolotl_bucket",
            () -> EntityType.AXOLOTL, () -> SoundEvents.BUCKET_EMPTY_AXOLOTL);
    public static final RegistryObject<Item> FIRED_CLAY_TADPOLE_BUCKET = mobBucket("fired_clay_tadpole_bucket",
            () -> EntityType.TADPOLE, () -> SoundEvents.BUCKET_EMPTY_TADPOLE);

    public static final RegistryObject<Item> WOODEN_CRUCIBLE_TONGS = ITEMS.register("wooden_crucible_tongs",
            () -> new CrucibleTongsItem(ClayJarSize.SMALL, new Item.Properties().defaultDurability(Tiers.WOOD.getUses())));
    public static final RegistryObject<Item> IRON_CRUCIBLE_TONGS = ITEMS.register("iron_crucible_tongs",
            () -> new CrucibleTongsItem(ClayJarSize.LARGE, new Item.Properties().defaultDurability(Tiers.IRON.getUses())));

    public static final RegistryObject<Item> CLAY_MOLD = ITEMS.register("clay_mold",
            () -> new ClayMoldItem(ModBlocks.CLAY_MOLD.get(), null, false, new Item.Properties()));
    public static final RegistryObject<Item> FIRED_CLAY_MOLD = ITEMS.register("fired_clay_mold",
            () -> new ClayMoldItem(ModBlocks.FIRED_CLAY_MOLD.get(), null, true, new Item.Properties()));
    public static final RegistryObject<Item> CLAY_MOLD_PICKAXE_HEAD = mold("clay_mold_pickaxe_head",
            ClayMoldType.PICKAXE_HEAD, false);
    public static final RegistryObject<Item> CLAY_MOLD_AXE_HEAD = mold("clay_mold_axe_head",
            ClayMoldType.AXE_HEAD, false);
    public static final RegistryObject<Item> CLAY_MOLD_SHOVEL_HEAD = mold("clay_mold_shovel_head",
            ClayMoldType.SHOVEL_HEAD, false);
    public static final RegistryObject<Item> CLAY_MOLD_HOE_HEAD = mold("clay_mold_hoe_head",
            ClayMoldType.HOE_HEAD, false);
    public static final RegistryObject<Item> CLAY_MOLD_KNIFE_BLADE = mold("clay_mold_knife_blade",
            ClayMoldType.KNIFE_BLADE, false);
    public static final RegistryObject<Item> CLAY_MOLD_LONGBLADE = mold("clay_mold_longblade",
            ClayMoldType.LONGBLADE, false);
    public static final RegistryObject<Item> CLAY_MOLD_SWORD_SUPPORT = mold("clay_mold_sword_support",
            ClayMoldType.SWORD_SUPPORT, false);
    public static final RegistryObject<Item> CLAY_MOLD_CHISEL_HEAD = mold("clay_mold_chisel_head",
            ClayMoldType.CHISEL_HEAD, false);
    public static final RegistryObject<Item> CLAY_MOLD_HAMMER_HEAD = mold("clay_mold_hammer_head",
            ClayMoldType.HAMMER_HEAD, false);
    public static final RegistryObject<Item> CLAY_MOLD_ARMOR_PLATE = mold("clay_mold_armor_plate",
            ClayMoldType.ARMOR_PLATE, false);
    public static final RegistryObject<Item> CLAY_MOLD_BOW_LIMB = mold("clay_mold_bow_limb",
            ClayMoldType.BOW_LIMB, false);

    public static final RegistryObject<Item> FIRED_CLAY_MOLD_PICKAXE_HEAD = mold("fired_clay_mold_pickaxe_head",
            ClayMoldType.PICKAXE_HEAD, true);
    public static final RegistryObject<Item> FIRED_CLAY_MOLD_AXE_HEAD = mold("fired_clay_mold_axe_head",
            ClayMoldType.AXE_HEAD, true);
    public static final RegistryObject<Item> FIRED_CLAY_MOLD_SHOVEL_HEAD = mold("fired_clay_mold_shovel_head",
            ClayMoldType.SHOVEL_HEAD, true);
    public static final RegistryObject<Item> FIRED_CLAY_MOLD_HOE_HEAD = mold("fired_clay_mold_hoe_head",
            ClayMoldType.HOE_HEAD, true);
    public static final RegistryObject<Item> FIRED_CLAY_MOLD_KNIFE_BLADE = mold("fired_clay_mold_knife_blade",
            ClayMoldType.KNIFE_BLADE, true);
    public static final RegistryObject<Item> FIRED_CLAY_MOLD_LONGBLADE = mold("fired_clay_mold_longblade",
            ClayMoldType.LONGBLADE, true);
    public static final RegistryObject<Item> FIRED_CLAY_MOLD_SWORD_SUPPORT = mold("fired_clay_mold_sword_support",
            ClayMoldType.SWORD_SUPPORT, true);
    public static final RegistryObject<Item> FIRED_CLAY_MOLD_CHISEL_HEAD = mold("fired_clay_mold_chisel_head",
            ClayMoldType.CHISEL_HEAD, true);
    public static final RegistryObject<Item> FIRED_CLAY_MOLD_HAMMER_HEAD = mold("fired_clay_mold_hammer_head",
            ClayMoldType.HAMMER_HEAD, true);
    public static final RegistryObject<Item> FIRED_CLAY_MOLD_ARMOR_PLATE = mold("fired_clay_mold_armor_plate",
            ClayMoldType.ARMOR_PLATE, true);
    public static final RegistryObject<Item> FIRED_CLAY_MOLD_BOW_LIMB = mold("fired_clay_mold_bow_limb",
            ClayMoldType.BOW_LIMB, true);

    public static final RegistryObject<Item> WORK_STATION = ITEMS.register("work_station",
            () -> new WorkStationBlockItem(new Item.Properties()));
    public static final RegistryObject<Item> SMELTER = ITEMS.register("smelter",
            () -> new BlockItem(ModBlocks.SMELTER.get(), new Item.Properties()));
    public static final RegistryObject<Item> GEM_CUTTER = ITEMS.register("gem_cutter",
            () -> new BlockItem(ModBlocks.GEM_CUTTER.get(), new Item.Properties()));

    // Materials — plate placed on IWS for amethyst+ chisel carving
    public static final RegistryObject<Item> OBSIDIAN_SHARD = ITEMS.register("obsidian_shard",
            () -> new ObsidianShardItem(new Item.Properties()));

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

    // Shears (2 knife blades; no flint)
    public static final RegistryObject<Item> COPPER_SHEARS = ITEMS.register("copper_shears",
            () -> new ModShearsItem(ModToolTiers.COPPER, new Item.Properties()));
    public static final RegistryObject<Item> GOLDEN_SHEARS = ITEMS.register("golden_shears",
            () -> new ModShearsItem(Tiers.GOLD, new Item.Properties()));
    public static final RegistryObject<Item> IRON_SHEARS = ITEMS.register("iron_shears",
            () -> new ModShearsItem(Tiers.IRON, new Item.Properties()));
    public static final RegistryObject<Item> AMETHYST_SHEARS = ITEMS.register("amethyst_shears",
            () -> new ModShearsItem(ModToolTiers.AMETHYST, new Item.Properties()));
    public static final RegistryObject<Item> OBSIDIAN_SHEARS = ITEMS.register("obsidian_shears",
            () -> new ModShearsItem(ModToolTiers.OBSIDIAN, new Item.Properties()));
    public static final RegistryObject<Item> DIAMOND_SHEARS = ITEMS.register("diamond_shears",
            () -> new ModShearsItem(Tiers.DIAMOND, new Item.Properties()));
    public static final RegistryObject<Item> NETHERITE_SHEARS = ITEMS.register("netherite_shears",
            () -> new ModShearsItem(Tiers.NETHERITE, new Item.Properties().fireResistant()));
    public static final RegistryObject<Item> DIAMOND_KNIFE = ITEMS.register("diamond_knife",
            () -> new KnifeItem(Tiers.DIAMOND, new Item.Properties()));
    public static final RegistryObject<Item> NETHERITE_KNIFE = ITEMS.register("netherite_knife",
            () -> new KnifeItem(Tiers.NETHERITE, new Item.Properties().fireResistant()));

    // Chisels (talhadeira)
    public static final RegistryObject<Item> FLINT_CHISEL = ITEMS.register("flint_chisel",
            () -> new ChiselItem(ModToolTiers.FLINT, new Item.Properties()));
    public static final RegistryObject<Item> COPPER_CHISEL = ITEMS.register("copper_chisel",
            () -> new ChiselItem(ModToolTiers.COPPER, new Item.Properties()));
    public static final RegistryObject<Item> IRON_CHISEL = ITEMS.register("iron_chisel",
            () -> new ChiselItem(Tiers.IRON, new Item.Properties()));
    public static final RegistryObject<Item> GOLDEN_CHISEL = ITEMS.register("golden_chisel",
            () -> new ChiselItem(Tiers.GOLD, new Item.Properties()));
    public static final RegistryObject<Item> AMETHYST_CHISEL = ITEMS.register("amethyst_chisel",
            () -> new ChiselItem(ModToolTiers.AMETHYST, new Item.Properties()));
    public static final RegistryObject<Item> DIAMOND_CHISEL = ITEMS.register("diamond_chisel",
            () -> new ChiselItem(Tiers.DIAMOND, new Item.Properties()));
    public static final RegistryObject<Item> OBSIDIAN_CHISEL = ITEMS.register("obsidian_chisel",
            () -> new ChiselItem(ModToolTiers.OBSIDIAN, new Item.Properties()));
    public static final RegistryObject<Item> NETHERITE_CHISEL = ITEMS.register("netherite_chisel",
            () -> new ChiselItem(Tiers.NETHERITE, new Item.Properties().fireResistant()));

    // Hammers (gold included for mining/crushing)
    public static final RegistryObject<Item> FLINT_HAMMER = ITEMS.register("flint_hammer",
            () -> new HammerItem(ModToolTiers.FLINT, new Item.Properties()));
    public static final RegistryObject<Item> COPPER_HAMMER = ITEMS.register("copper_hammer",
            () -> new HammerItem(ModToolTiers.COPPER, new Item.Properties()));
    public static final RegistryObject<Item> GOLDEN_HAMMER = ITEMS.register("golden_hammer",
            () -> new HammerItem(Tiers.GOLD, new Item.Properties()));
    public static final RegistryObject<Item> IRON_HAMMER = ITEMS.register("iron_hammer",
            () -> new HammerItem(Tiers.IRON, new Item.Properties()));
    public static final RegistryObject<Item> AMETHYST_HAMMER = ITEMS.register("amethyst_hammer",
            () -> new HammerItem(ModToolTiers.AMETHYST, new Item.Properties()));
    public static final RegistryObject<Item> OBSIDIAN_HAMMER = ITEMS.register("obsidian_hammer",
            () -> new HammerItem(ModToolTiers.OBSIDIAN, new Item.Properties()));
    public static final RegistryObject<Item> DIAMOND_HAMMER = ITEMS.register("diamond_hammer",
            () -> new HammerItem(Tiers.DIAMOND, new Item.Properties()));
    public static final RegistryObject<Item> NETHERITE_HAMMER = ITEMS.register("netherite_hammer",
            () -> new HammerItem(Tiers.NETHERITE, new Item.Properties().fireResistant()));

    // Tool / armor parts
    public static final RegistryObject<Item> FLINT_PICKAXE_HEAD = part("flint_pickaxe_head");
    public static final RegistryObject<Item> FLINT_SHOVEL_HEAD = part("flint_shovel_head");
    public static final RegistryObject<Item> FLINT_AXE_HEAD = part("flint_axe_head");
    public static final RegistryObject<Item> FLINT_HOE_HEAD = part("flint_hoe_head");
    public static final RegistryObject<Item> FLINT_BLADE = part("flint_blade");
    public static final RegistryObject<Item> FLINT_LONGBLADE = part("flint_longblade");
    public static final RegistryObject<Item> FLINT_SWORD_SUPPORT = part("flint_sword_support");
    public static final RegistryObject<Item> FLINT_HAMMER_HEAD = part("flint_hammer_head");
    public static final RegistryObject<Item> FLINT_ARMOR_PLATE = part("flint_armor_plate");
    public static final RegistryObject<Item> FLINT_BOW_LIMB = part("flint_bow_limb");

    public static final RegistryObject<Item> OBSIDIAN_PICKAXE_HEAD = part("obsidian_pickaxe_head");
    public static final RegistryObject<Item> OBSIDIAN_SHOVEL_HEAD = part("obsidian_shovel_head");
    public static final RegistryObject<Item> OBSIDIAN_AXE_HEAD = part("obsidian_axe_head");
    public static final RegistryObject<Item> OBSIDIAN_HOE_HEAD = part("obsidian_hoe_head");
    public static final RegistryObject<Item> OBSIDIAN_BLADE = part("obsidian_blade");
    public static final RegistryObject<Item> OBSIDIAN_LONGBLADE = part("obsidian_longblade");
    public static final RegistryObject<Item> OBSIDIAN_SWORD_SUPPORT = part("obsidian_sword_support");
    public static final RegistryObject<Item> OBSIDIAN_CHISEL_HEAD = part("obsidian_chisel_head");
    public static final RegistryObject<Item> OBSIDIAN_HAMMER_HEAD = part("obsidian_hammer_head");
    public static final RegistryObject<Item> OBSIDIAN_ARMOR_PLATE = part("obsidian_armor_plate");
    public static final RegistryObject<Item> OBSIDIAN_BOW_LIMB = part("obsidian_bow_limb");

    public static final RegistryObject<Item> COPPER_PICKAXE_HEAD = part("copper_pickaxe_head");
    public static final RegistryObject<Item> COPPER_SHOVEL_HEAD = part("copper_shovel_head");
    public static final RegistryObject<Item> COPPER_AXE_HEAD = part("copper_axe_head");
    public static final RegistryObject<Item> COPPER_HOE_HEAD = part("copper_hoe_head");
    public static final RegistryObject<Item> COPPER_BLADE = part("copper_blade");
    public static final RegistryObject<Item> COPPER_LONGBLADE = part("copper_longblade");
    public static final RegistryObject<Item> COPPER_SWORD_SUPPORT = part("copper_sword_support");
    public static final RegistryObject<Item> COPPER_CHISEL_HEAD = part("copper_chisel_head");
    public static final RegistryObject<Item> COPPER_HAMMER_HEAD = part("copper_hammer_head");
    public static final RegistryObject<Item> COPPER_ARMOR_PLATE = part("copper_armor_plate");
    public static final RegistryObject<Item> COPPER_BOW_LIMB = part("copper_bow_limb");

    public static final RegistryObject<Item> AMETHYST_PICKAXE_HEAD = part("amethyst_pickaxe_head");
    public static final RegistryObject<Item> AMETHYST_SHOVEL_HEAD = part("amethyst_shovel_head");
    public static final RegistryObject<Item> AMETHYST_AXE_HEAD = part("amethyst_axe_head");
    public static final RegistryObject<Item> AMETHYST_HOE_HEAD = part("amethyst_hoe_head");
    public static final RegistryObject<Item> AMETHYST_BLADE = part("amethyst_blade");
    public static final RegistryObject<Item> AMETHYST_LONGBLADE = part("amethyst_longblade");
    public static final RegistryObject<Item> AMETHYST_SWORD_SUPPORT = part("amethyst_sword_support");
    public static final RegistryObject<Item> AMETHYST_CHISEL_HEAD = part("amethyst_chisel_head");
    public static final RegistryObject<Item> AMETHYST_HAMMER_HEAD = part("amethyst_hammer_head");
    public static final RegistryObject<Item> AMETHYST_ARMOR_PLATE = part("amethyst_armor_plate");
    public static final RegistryObject<Item> AMETHYST_BOW_LIMB = part("amethyst_bow_limb");

    public static final RegistryObject<Item> IRON_PICKAXE_HEAD = part("iron_pickaxe_head");
    public static final RegistryObject<Item> IRON_SHOVEL_HEAD = part("iron_shovel_head");
    public static final RegistryObject<Item> IRON_AXE_HEAD = part("iron_axe_head");
    public static final RegistryObject<Item> IRON_HOE_HEAD = part("iron_hoe_head");
    public static final RegistryObject<Item> IRON_BLADE = part("iron_blade");
    public static final RegistryObject<Item> IRON_LONGBLADE = part("iron_longblade");
    public static final RegistryObject<Item> IRON_SWORD_SUPPORT = part("iron_sword_support");
    public static final RegistryObject<Item> IRON_CHISEL_HEAD = part("iron_chisel_head");
    public static final RegistryObject<Item> IRON_HAMMER_HEAD = part("iron_hammer_head");
    public static final RegistryObject<Item> IRON_ARMOR_PLATE = part("iron_armor_plate");
    public static final RegistryObject<Item> IRON_BOW_LIMB = part("iron_bow_limb");

    public static final RegistryObject<Item> GOLDEN_PICKAXE_HEAD = part("golden_pickaxe_head");
    public static final RegistryObject<Item> GOLDEN_SHOVEL_HEAD = part("golden_shovel_head");
    public static final RegistryObject<Item> GOLDEN_AXE_HEAD = part("golden_axe_head");
    public static final RegistryObject<Item> GOLDEN_HOE_HEAD = part("golden_hoe_head");
    public static final RegistryObject<Item> GOLDEN_BLADE = part("golden_blade");
    public static final RegistryObject<Item> GOLDEN_LONGBLADE = part("golden_longblade");
    public static final RegistryObject<Item> GOLDEN_SWORD_SUPPORT = part("golden_sword_support");
    public static final RegistryObject<Item> GOLDEN_CHISEL_HEAD = part("golden_chisel_head");
    public static final RegistryObject<Item> GOLDEN_HAMMER_HEAD = part("golden_hammer_head");
    public static final RegistryObject<Item> GOLDEN_ARMOR_PLATE = part("golden_armor_plate");
    public static final RegistryObject<Item> GOLDEN_BOW_LIMB = part("golden_bow_limb");

    public static final RegistryObject<Item> DIAMOND_PICKAXE_HEAD = part("diamond_pickaxe_head");
    public static final RegistryObject<Item> DIAMOND_SHOVEL_HEAD = part("diamond_shovel_head");
    public static final RegistryObject<Item> DIAMOND_AXE_HEAD = part("diamond_axe_head");
    public static final RegistryObject<Item> DIAMOND_HOE_HEAD = part("diamond_hoe_head");
    public static final RegistryObject<Item> DIAMOND_BLADE = part("diamond_blade");
    public static final RegistryObject<Item> DIAMOND_LONGBLADE = part("diamond_longblade");
    public static final RegistryObject<Item> DIAMOND_SWORD_SUPPORT = part("diamond_sword_support");
    public static final RegistryObject<Item> DIAMOND_CHISEL_HEAD = part("diamond_chisel_head");
    public static final RegistryObject<Item> DIAMOND_HAMMER_HEAD = part("diamond_hammer_head");
    public static final RegistryObject<Item> DIAMOND_ARMOR_PLATE = part("diamond_armor_plate");
    public static final RegistryObject<Item> DIAMOND_BOW_LIMB = part("diamond_bow_limb");

    public static final RegistryObject<Item> NETHERITE_PICKAXE_HEAD = part("netherite_pickaxe_head");
    public static final RegistryObject<Item> NETHERITE_SHOVEL_HEAD = part("netherite_shovel_head");
    public static final RegistryObject<Item> NETHERITE_AXE_HEAD = part("netherite_axe_head");
    public static final RegistryObject<Item> NETHERITE_HOE_HEAD = part("netherite_hoe_head");
    public static final RegistryObject<Item> NETHERITE_BLADE = part("netherite_blade");
    public static final RegistryObject<Item> NETHERITE_LONGBLADE = part("netherite_longblade");
    public static final RegistryObject<Item> NETHERITE_SWORD_SUPPORT = part("netherite_sword_support");
    public static final RegistryObject<Item> NETHERITE_CHISEL_HEAD = part("netherite_chisel_head");
    public static final RegistryObject<Item> NETHERITE_HAMMER_HEAD = part("netherite_hammer_head");
    public static final RegistryObject<Item> NETHERITE_ARMOR_PLATE = part("netherite_armor_plate");
    public static final RegistryObject<Item> NETHERITE_BOW_LIMB = part("netherite_bow_limb");

    // Ranged weapons (vanilla base + material upgrade on Work Station)
    public static final RegistryObject<Item> COPPER_BOW = bow("copper_bow", RangedWeaponTier.COPPER, false);
    public static final RegistryObject<Item> GOLDEN_BOW = bow("golden_bow", RangedWeaponTier.GOLD, false);
    public static final RegistryObject<Item> IRON_BOW = bow("iron_bow", RangedWeaponTier.IRON, false);
    public static final RegistryObject<Item> AMETHYST_BOW = bow("amethyst_bow", RangedWeaponTier.AMETHYST, false);
    public static final RegistryObject<Item> DIAMOND_BOW = bow("diamond_bow", RangedWeaponTier.DIAMOND, false);
    public static final RegistryObject<Item> OBSIDIAN_BOW = bow("obsidian_bow", RangedWeaponTier.OBSIDIAN, false);
    public static final RegistryObject<Item> NETHERITE_BOW = bow("netherite_bow", RangedWeaponTier.NETHERITE, true);

    public static final RegistryObject<Item> COPPER_CROSSBOW = crossbow("copper_crossbow", RangedWeaponTier.COPPER, false);
    public static final RegistryObject<Item> GOLDEN_CROSSBOW = crossbow("golden_crossbow", RangedWeaponTier.GOLD, false);
    public static final RegistryObject<Item> IRON_CROSSBOW = crossbow("iron_crossbow", RangedWeaponTier.IRON, false);
    public static final RegistryObject<Item> AMETHYST_CROSSBOW = crossbow("amethyst_crossbow", RangedWeaponTier.AMETHYST, false);
    public static final RegistryObject<Item> DIAMOND_CROSSBOW = crossbow("diamond_crossbow", RangedWeaponTier.DIAMOND, false);
    public static final RegistryObject<Item> OBSIDIAN_CROSSBOW = crossbow("obsidian_crossbow", RangedWeaponTier.OBSIDIAN, false);
    public static final RegistryObject<Item> NETHERITE_CROSSBOW = crossbow("netherite_crossbow", RangedWeaponTier.NETHERITE, true);

    public static final RegistryObject<Item> COPPER_TRIDENT = trident("copper_trident", RangedWeaponTier.COPPER, false);
    public static final RegistryObject<Item> GOLDEN_TRIDENT = trident("golden_trident", RangedWeaponTier.GOLD, false);
    public static final RegistryObject<Item> IRON_TRIDENT = trident("iron_trident", RangedWeaponTier.IRON, false);
    public static final RegistryObject<Item> AMETHYST_TRIDENT = trident("amethyst_trident", RangedWeaponTier.AMETHYST, false);
    public static final RegistryObject<Item> DIAMOND_TRIDENT = trident("diamond_trident", RangedWeaponTier.DIAMOND, false);
    public static final RegistryObject<Item> OBSIDIAN_TRIDENT = trident("obsidian_trident", RangedWeaponTier.OBSIDIAN, false);
    public static final RegistryObject<Item> NETHERITE_TRIDENT = trident("netherite_trident", RangedWeaponTier.NETHERITE, true);

    /** Smithing template: tool + matching netherite part → 3×3 area mining. */
    public static final RegistryObject<Item> AREA_MINING_SMITHING_TEMPLATE =
            ITEMS.register("area_mining_smithing_template", ModItems::areaMiningTemplate);

    private static SmithingTemplateItem areaMiningTemplate()
    {
        return new SmithingTemplateItem(
                Component.translatable("item.primalcraft.area_mining_smithing_template.applies_to")
                        .withStyle(ChatFormatting.BLUE),
                Component.translatable("item.primalcraft.area_mining_smithing_template.ingredients")
                        .withStyle(ChatFormatting.BLUE),
                Component.translatable("upgrade.primalcraft.area_mining")
                        .withStyle(ChatFormatting.GRAY),
                Component.translatable("item.primalcraft.area_mining_smithing_template.base_slot_description"),
                Component.translatable("item.primalcraft.area_mining_smithing_template.additions_slot_description"),
                List.of(
                        new ResourceLocation("item/empty_slot_pickaxe"),
                        new ResourceLocation("item/empty_slot_shovel"),
                        new ResourceLocation("item/empty_slot_axe"),
                        new ResourceLocation("item/empty_slot_hoe"),
                        new ResourceLocation("item/empty_slot_sword")),
                List.of(
                        new ResourceLocation("item/empty_slot_ingot")))
        {
            @Override
            public boolean isFoil(net.minecraft.world.item.ItemStack stack)
            {
                // Permanent enchanted glint on the rune tablet.
                return true;
            }
        };
    }

    private static RegistryObject<Item> mold(String name, ClayMoldType type, boolean fired)
    {
        return ITEMS.register(name, () -> new ClayMoldItem(
                fired ? ModBlocks.FIRED_CLAY_MOLD.get() : ModBlocks.CLAY_MOLD.get(),
                type, fired, new Item.Properties()));
    }

    private static RegistryObject<Item> part(String name)
    {
        return ITEMS.register(name, () -> new Item(new Item.Properties()));
    }

    private static RegistryObject<Item> mobBucket(String name, Supplier<? extends EntityType<?>> entity,
                                                  Supplier<? extends SoundEvent> emptySound)
    {
        return ITEMS.register(name, () -> new FiredClayMobBucketItem(entity, emptySound,
                new Item.Properties().stacksTo(1)));
    }

    private static RegistryObject<Item> shield(String name, ModShieldItem.Form form, ShieldTier tier,
                                              boolean fireResistant)
    {
        return ITEMS.register(name, () -> {
            Item.Properties props = new Item.Properties().durability(336);
            if (fireResistant)
            {
                props.fireResistant();
            }
            return new ModShieldItem(form, tier, props);
        });
    }

    private static RegistryObject<Item> bow(String name, RangedWeaponTier tier, boolean fireResistant)
    {
        return ITEMS.register(name, () -> {
            Item.Properties props = new Item.Properties().durability(384);
            if (fireResistant)
            {
                props.fireResistant();
            }
            return new ModBowItem(tier, props);
        });
    }

    private static RegistryObject<Item> crossbow(String name, RangedWeaponTier tier, boolean fireResistant)
    {
        return ITEMS.register(name, () -> {
            Item.Properties props = new Item.Properties().durability(465);
            if (fireResistant)
            {
                props.fireResistant();
            }
            return new ModCrossbowItem(tier, props);
        });
    }

    private static RegistryObject<Item> trident(String name, RangedWeaponTier tier, boolean fireResistant)
    {
        return ITEMS.register(name, () -> {
            Item.Properties props = new Item.Properties().durability(250);
            if (fireResistant)
            {
                props.fireResistant();
            }
            return new ModTridentItem(tier, props);
        });
    }

    public static void register(IEventBus eventBus)
    {
        ITEMS.register(eventBus);
    }

    private ModItems()
    {
    }
}
