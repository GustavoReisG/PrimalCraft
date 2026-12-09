package grgs.primalcraft.item;

import grgs.primalcraft.PrimalCraft;
import grgs.primalcraft.block.WorkStationCrafting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

import java.util.List;
import java.util.Optional;

/**
 * Wooden shield + armor plates on the Work Station (6 plates), same flow as armor.
 * Bases: {@link Items#SHIELD} (large) and wood {@link ModItems#SMALL_SHIELD}.
 */
public final class ShieldPlating
{
    public static final String TAG_ROOT = PrimalCraft.MODID + ":ShieldPlating";
    public static final String TAG_MATERIAL = "Material";
    public static final String TAG_COUNT = "Count";
    public static final int PLATES_REQUIRED = 6;
    public static final int BAR_COLOR = ArmorPlating.BAR_COLOR;

    private ShieldPlating()
    {
    }

    public static boolean isWoodenBase(ItemStack stack)
    {
        return ShieldGuard.isWoodenBase(stack);
    }

    public static boolean isShieldAssembly(List<ItemStack> stacks)
    {
        if (stacks.isEmpty() || stacks.size() > 2)
        {
            return false;
        }
        if (stacks.size() == 1)
        {
            return isWoodenBase(stacks.get(0));
        }
        return findBase(stacks).isPresent() && findPlate(stacks).isPresent();
    }

    public static boolean canAdd(List<ItemStack> current, ItemStack incoming)
    {
        if (incoming.isEmpty())
        {
            return false;
        }
        if (current.isEmpty())
        {
            return isWoodenBase(incoming);
        }
        if (current.size() != 1)
        {
            return false;
        }
        return isWoodenBase(current.get(0)) && canAcceptPlate(current.get(0), incoming);
    }

    public static boolean canAcceptPlate(ItemStack base, ItemStack plate)
    {
        if (!isWoodenBase(base) || ArmorPlating.plateMaterialOf(plate).isEmpty())
        {
            return false;
        }
        int count = getPlateCount(base);
        if (count >= PLATES_REQUIRED)
        {
            return false;
        }
        Optional<ArmorPlating.PlateMaterial> locked = getPlateMaterial(base);
        Optional<ArmorPlating.PlateMaterial> plateMat = ArmorPlating.plateMaterialOf(plate);
        return locked.isEmpty() || locked.equals(plateMat);
    }

    public static boolean canFinishWithHammer(List<ItemStack> assembly, ItemStack hammer)
    {
        if (assembly.size() != 2)
        {
            return false;
        }
        Optional<ItemStack> base = findBase(assembly);
        Optional<ItemStack> plate = findPlate(assembly);
        if (base.isEmpty() || plate.isEmpty() || !canAcceptPlate(base.get(), plate.get()))
        {
            return false;
        }
        Optional<ArmorPlating.PlateMaterial> mat = ArmorPlating.plateMaterialOf(plate.get());
        Optional<WorkStationCrafting.HammerTier> held = WorkStationCrafting.hammerTierOf(hammer);
        return mat.isPresent() && held.isPresent() && held.get().meets(mat.get().minHammer());
    }

    public static Optional<ItemStack> tryPlate(List<ItemStack> assembly)
    {
        if (assembly.size() != 2)
        {
            return Optional.empty();
        }
        Optional<ItemStack> baseOpt = findBase(assembly);
        Optional<ItemStack> plateOpt = findPlate(assembly);
        if (baseOpt.isEmpty() || plateOpt.isEmpty() || !canAcceptPlate(baseOpt.get(), plateOpt.get()))
        {
            return Optional.empty();
        }
        Optional<ArmorPlating.PlateMaterial> matOpt = ArmorPlating.plateMaterialOf(plateOpt.get());
        if (matOpt.isEmpty())
        {
            return Optional.empty();
        }

        ItemStack base = baseOpt.get();
        ArmorPlating.PlateMaterial mat = matOpt.get();
        ItemStack next = base.copyWithCount(1);
        int count = getPlateCount(next) + 1;
        if (count >= PLATES_REQUIRED)
        {
            return Optional.of(finishShield(next, mat));
        }
        CompoundTag tag = next.getOrCreateTagElement(TAG_ROOT);
        tag.putString(TAG_MATERIAL, mat.id());
        tag.putInt(TAG_COUNT, count);
        return Optional.of(next);
    }

    public static boolean showProgressBar(ItemStack stack)
    {
        return isWoodenBase(stack) && getPlateCount(stack) > 0;
    }

    public static int getBarWidth(ItemStack stack)
    {
        int count = getPlateCount(stack);
        if (count <= 0)
        {
            return 0;
        }
        return Math.round(13.0f * count / (float) PLATES_REQUIRED);
    }

    public static int getPlateCount(ItemStack stack)
    {
        CompoundTag tag = stack.getTagElement(TAG_ROOT);
        return tag == null ? 0 : Math.max(0, tag.getInt(TAG_COUNT));
    }

    public static Optional<ArmorPlating.PlateMaterial> getPlateMaterial(ItemStack stack)
    {
        CompoundTag tag = stack.getTagElement(TAG_ROOT);
        if (tag == null)
        {
            return Optional.empty();
        }
        return ArmorPlating.PlateMaterial.byId(tag.getString(TAG_MATERIAL));
    }

    private static ItemStack finishShield(ItemStack base, ArmorPlating.PlateMaterial mat)
    {
        boolean small = ShieldGuard.isSmall(base);
        Item finished = finishedItem(mat, small);
        ItemStack result = new ItemStack(finished);
        EnchantmentHelper.setEnchantments(EnchantmentHelper.getEnchantments(base), result);
        if (base.hasCustomHoverName())
        {
            result.setHoverName(base.getHoverName());
        }
        return result;
    }

    private static Item finishedItem(ArmorPlating.PlateMaterial mat, boolean small)
    {
        return switch (mat)
        {
            case COPPER -> small ? ModItems.COPPER_SMALL_SHIELD.get() : ModItems.COPPER_SHIELD.get();
            case IRON -> small ? ModItems.IRON_SMALL_SHIELD.get() : ModItems.IRON_SHIELD.get();
            case GOLD -> small ? ModItems.GOLDEN_SMALL_SHIELD.get() : ModItems.GOLDEN_SHIELD.get();
            case AMETHYST -> small ? ModItems.AMETHYST_SMALL_SHIELD.get() : ModItems.AMETHYST_SHIELD.get();
            case OBSIDIAN -> small ? ModItems.OBSIDIAN_SMALL_SHIELD.get() : ModItems.OBSIDIAN_SHIELD.get();
            case DIAMOND -> small ? ModItems.DIAMOND_SMALL_SHIELD.get() : ModItems.DIAMOND_SHIELD.get();
            case NETHERITE -> small ? ModItems.NETHERITE_SMALL_SHIELD.get() : ModItems.NETHERITE_SHIELD.get();
        };
    }

    private static Optional<ItemStack> findBase(List<ItemStack> stacks)
    {
        for (ItemStack stack : stacks)
        {
            if (isWoodenBase(stack))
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
            if (ArmorPlating.isArmorPlate(stack))
            {
                return Optional.of(stack);
            }
        }
        return Optional.empty();
    }
}
