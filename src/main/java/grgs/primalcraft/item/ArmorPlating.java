package grgs.primalcraft.item;

import grgs.primalcraft.PrimalCraft;
import grgs.primalcraft.block.WorkStationCrafting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Progressive leather → plated armor on the Work Station:
 * leather piece + one matching armor plate, finished with a hammer strike.
 * NBT tracks material + plate count; at full count the stack becomes the final armor.
 */
public final class ArmorPlating
{
    public static final String TAG_ROOT = PrimalCraft.MODID + ":ArmorPlating";
    public static final String TAG_MATERIAL = "Material";
    public static final String TAG_COUNT = "Count";

    /** Blue durability-style bar (RGB). */
    public static final int BAR_COLOR = 0x3B8CFF;

    public enum PlateMaterial
    {
        COPPER(WorkStationCrafting.HammerTier.COPPER),
        IRON(WorkStationCrafting.HammerTier.COPPER),
        GOLD(WorkStationCrafting.HammerTier.COPPER),
        AMETHYST(WorkStationCrafting.HammerTier.IRON),
        OBSIDIAN(WorkStationCrafting.HammerTier.AMETHYST),
        DIAMOND(WorkStationCrafting.HammerTier.OBSIDIAN),
        NETHERITE(WorkStationCrafting.HammerTier.DIAMOND);

        private final WorkStationCrafting.HammerTier minHammer;

        PlateMaterial(WorkStationCrafting.HammerTier minHammer)
        {
            this.minHammer = minHammer;
        }

        public WorkStationCrafting.HammerTier minHammer()
        {
            return minHammer;
        }

        public String id()
        {
            return name().toLowerCase(Locale.ROOT);
        }

        public static Optional<PlateMaterial> byId(String id)
        {
            if (id == null || id.isEmpty())
            {
                return Optional.empty();
            }
            try
            {
                return Optional.of(valueOf(id.toUpperCase(Locale.ROOT)));
            }
            catch (IllegalArgumentException ignored)
            {
                return Optional.empty();
            }
        }
    }

    private ArmorPlating()
    {
    }

    public static boolean isLeatherArmor(ItemStack stack)
    {
        if (stack.isEmpty() || !(stack.getItem() instanceof ArmorItem armor))
        {
            return false;
        }
        return armor.getMaterial() == ArmorMaterials.LEATHER;
    }

    public static boolean isArmorPlate(ItemStack stack)
    {
        return plateMaterialOf(stack).isPresent();
    }

    public static Optional<PlateMaterial> plateMaterialOf(ItemStack stack)
    {
        if (stack.isEmpty())
        {
            return Optional.empty();
        }
        Item item = stack.getItem();
        if (item == ModItems.COPPER_ARMOR_PLATE.get()) return Optional.of(PlateMaterial.COPPER);
        if (item == ModItems.IRON_ARMOR_PLATE.get()) return Optional.of(PlateMaterial.IRON);
        if (item == ModItems.GOLDEN_ARMOR_PLATE.get()) return Optional.of(PlateMaterial.GOLD);
        if (item == ModItems.AMETHYST_ARMOR_PLATE.get()) return Optional.of(PlateMaterial.AMETHYST);
        if (item == ModItems.OBSIDIAN_ARMOR_PLATE.get()) return Optional.of(PlateMaterial.OBSIDIAN);
        if (item == ModItems.DIAMOND_ARMOR_PLATE.get()) return Optional.of(PlateMaterial.DIAMOND);
        if (item == ModItems.NETHERITE_ARMOR_PLATE.get()) return Optional.of(PlateMaterial.NETHERITE);
        return Optional.empty();
    }

    public static int platesRequired(ItemStack leather)
    {
        if (!(leather.getItem() instanceof ArmorItem armor))
        {
            return 0;
        }
        return platesRequired(armor.getType());
    }

    public static int platesRequired(ArmorItem.Type type)
    {
        return switch (type)
        {
            case HELMET -> 5;
            case CHESTPLATE -> 8;
            case LEGGINGS -> 7;
            case BOOTS -> 4;
        };
    }

    public static boolean hasPlating(ItemStack stack)
    {
        return isLeatherArmor(stack) && stack.getTagElement(TAG_ROOT) != null;
    }

    public static int getPlateCount(ItemStack stack)
    {
        CompoundTag tag = stack.getTagElement(TAG_ROOT);
        return tag == null ? 0 : Math.max(0, tag.getInt(TAG_COUNT));
    }

    public static Optional<PlateMaterial> getPlateMaterial(ItemStack stack)
    {
        CompoundTag tag = stack.getTagElement(TAG_ROOT);
        if (tag == null)
        {
            return Optional.empty();
        }
        return PlateMaterial.byId(tag.getString(TAG_MATERIAL));
    }

    public static boolean isArmorAssembly(List<ItemStack> stacks)
    {
        if (stacks.isEmpty() || stacks.size() > 2)
        {
            return false;
        }
        if (stacks.size() == 1)
        {
            return isLeatherArmor(stacks.get(0));
        }
        return findLeather(stacks).isPresent() && findPlate(stacks).isPresent();
    }

    /** Leather alone, or leather + one compatible plate. Plates cannot be placed first. */
    public static boolean canAdd(List<ItemStack> current, ItemStack incoming)
    {
        if (incoming.isEmpty())
        {
            return false;
        }
        if (current.isEmpty())
        {
            return isLeatherArmor(incoming);
        }
        if (current.size() != 1)
        {
            return false;
        }
        ItemStack base = current.get(0);
        return isLeatherArmor(base) && canAcceptPlate(base, incoming);
    }

    public static boolean canAcceptPlate(ItemStack leather, ItemStack plate)
    {
        if (!isLeatherArmor(leather))
        {
            return false;
        }
        Optional<PlateMaterial> plateMat = plateMaterialOf(plate);
        if (plateMat.isEmpty())
        {
            return false;
        }
        int count = getPlateCount(leather);
        int required = platesRequired(leather);
        if (required <= 0 || count >= required)
        {
            return false;
        }
        Optional<PlateMaterial> locked = getPlateMaterial(leather);
        return locked.isEmpty() || locked.get() == plateMat.get();
    }

    public static boolean canFinishWithHammer(List<ItemStack> assembly, ItemStack hammer)
    {
        if (assembly.size() != 2)
        {
            return false;
        }
        Optional<ItemStack> leather = findLeather(assembly);
        Optional<ItemStack> plate = findPlate(assembly);
        if (leather.isEmpty() || plate.isEmpty())
        {
            return false;
        }
        if (!canAcceptPlate(leather.get(), plate.get()))
        {
            return false;
        }
        Optional<PlateMaterial> mat = plateMaterialOf(plate.get());
        Optional<WorkStationCrafting.HammerTier> held = WorkStationCrafting.hammerTierOf(hammer);
        return mat.isPresent() && held.isPresent() && held.get().meets(mat.get().minHammer());
    }

    /**
     * Applies one plate onto the leather piece. When the count reaches the requirement,
     * returns the finished armor item instead.
     */
    public static Optional<ItemStack> tryPlate(List<ItemStack> assembly)
    {
        if (assembly.size() != 2)
        {
            return Optional.empty();
        }
        Optional<ItemStack> leatherOpt = findLeather(assembly);
        Optional<ItemStack> plateOpt = findPlate(assembly);
        if (leatherOpt.isEmpty() || plateOpt.isEmpty())
        {
            return Optional.empty();
        }
        ItemStack leather = leatherOpt.get();
        ItemStack plate = plateOpt.get();
        if (!canAcceptPlate(leather, plate))
        {
            return Optional.empty();
        }
        Optional<PlateMaterial> matOpt = plateMaterialOf(plate);
        if (matOpt.isEmpty() || !(leather.getItem() instanceof ArmorItem armor))
        {
            return Optional.empty();
        }

        PlateMaterial mat = matOpt.get();
        ItemStack next = leather.copyWithCount(1);
        int count = getPlateCount(next) + 1;
        int required = platesRequired(armor.getType());

        if (count >= required)
        {
            return Optional.of(finishArmor(next, armor.getType(), mat));
        }

        CompoundTag tag = next.getOrCreateTagElement(TAG_ROOT);
        tag.putString(TAG_MATERIAL, mat.id());
        tag.putInt(TAG_COUNT, count);
        return Optional.of(next);
    }

    public static boolean showProgressBar(ItemStack stack)
    {
        return isLeatherArmor(stack) && getPlateCount(stack) > 0;
    }

    /** Same scale as vanilla durability (0–13). */
    public static int getBarWidth(ItemStack stack)
    {
        int count = getPlateCount(stack);
        int required = platesRequired(stack);
        if (count <= 0 || required <= 0)
        {
            return 0;
        }
        return Math.round(13.0f * count / (float) required);
    }

    private static ItemStack finishArmor(ItemStack leather, ArmorItem.Type type, PlateMaterial mat)
    {
        Item finished = finishedArmor(type, mat);
        ItemStack result = new ItemStack(finished);
        EnchantmentHelper.setEnchantments(EnchantmentHelper.getEnchantments(leather), result);
        if (leather.hasCustomHoverName())
        {
            result.setHoverName(leather.getHoverName());
        }
        return result;
    }

    private static Item finishedArmor(ArmorItem.Type type, PlateMaterial mat)
    {
        return switch (mat)
        {
            case COPPER -> switch (type)
            {
                case HELMET -> ModItems.COPPER_HELMET.get();
                case CHESTPLATE -> ModItems.COPPER_CHESTPLATE.get();
                case LEGGINGS -> ModItems.COPPER_LEGGINGS.get();
                case BOOTS -> ModItems.COPPER_BOOTS.get();
            };
            case IRON -> switch (type)
            {
                case HELMET -> Items.IRON_HELMET;
                case CHESTPLATE -> Items.IRON_CHESTPLATE;
                case LEGGINGS -> Items.IRON_LEGGINGS;
                case BOOTS -> Items.IRON_BOOTS;
            };
            case GOLD -> switch (type)
            {
                case HELMET -> Items.GOLDEN_HELMET;
                case CHESTPLATE -> Items.GOLDEN_CHESTPLATE;
                case LEGGINGS -> Items.GOLDEN_LEGGINGS;
                case BOOTS -> Items.GOLDEN_BOOTS;
            };
            case AMETHYST -> switch (type)
            {
                case HELMET -> ModItems.AMETHYST_HELMET.get();
                case CHESTPLATE -> ModItems.AMETHYST_CHESTPLATE.get();
                case LEGGINGS -> ModItems.AMETHYST_LEGGINGS.get();
                case BOOTS -> ModItems.AMETHYST_BOOTS.get();
            };
            case OBSIDIAN -> switch (type)
            {
                case HELMET -> ModItems.OBSIDIAN_HELMET.get();
                case CHESTPLATE -> ModItems.OBSIDIAN_CHESTPLATE.get();
                case LEGGINGS -> ModItems.OBSIDIAN_LEGGINGS.get();
                case BOOTS -> ModItems.OBSIDIAN_BOOTS.get();
            };
            case DIAMOND -> switch (type)
            {
                case HELMET -> Items.DIAMOND_HELMET;
                case CHESTPLATE -> Items.DIAMOND_CHESTPLATE;
                case LEGGINGS -> Items.DIAMOND_LEGGINGS;
                case BOOTS -> Items.DIAMOND_BOOTS;
            };
            case NETHERITE -> switch (type)
            {
                case HELMET -> Items.NETHERITE_HELMET;
                case CHESTPLATE -> Items.NETHERITE_CHESTPLATE;
                case LEGGINGS -> Items.NETHERITE_LEGGINGS;
                case BOOTS -> Items.NETHERITE_BOOTS;
            };
        };
    }

    private static Optional<ItemStack> findLeather(List<ItemStack> stacks)
    {
        for (ItemStack stack : stacks)
        {
            if (isLeatherArmor(stack))
            {
                return Optional.of(stack);
            }
        }
        return Optional.empty();
    }

    private static Optional<ItemStack> findPlate(List<ItemStack> stacks)
    {
        for (ItemStack stack : stacks)
        {
            if (isArmorPlate(stack))
            {
                return Optional.of(stack);
            }
        }
        return Optional.empty();
    }
}
