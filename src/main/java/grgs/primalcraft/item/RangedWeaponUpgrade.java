package grgs.primalcraft.item;

import grgs.primalcraft.block.WorkStationCrafting;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Work Station upgrades:
 * <ul>
 *   <li>vanilla bow/crossbow + matching {@code *_bow_limb} → material weapon (1 limb)</li>
 *   <li>vanilla trident + 3 same-material knife blades → material trident</li>
 * </ul>
 */
public final class RangedWeaponUpgrade
{
    public static final int TRIDENT_BLADES = 3;

    private RangedWeaponUpgrade()
    {
    }

    public static boolean isVanillaBow(ItemStack stack)
    {
        return !stack.isEmpty() && stack.is(Items.BOW);
    }

    public static boolean isVanillaCrossbow(ItemStack stack)
    {
        return !stack.isEmpty() && stack.is(Items.CROSSBOW);
    }

    public static boolean isVanillaTrident(ItemStack stack)
    {
        return !stack.isEmpty() && stack.is(Items.TRIDENT);
    }

    public static boolean isVanillaRangedBase(ItemStack stack)
    {
        return isVanillaBow(stack) || isVanillaCrossbow(stack) || isVanillaTrident(stack);
    }

    public static boolean isBowLimb(ItemStack stack)
    {
        return limbMaterialOf(stack).isPresent();
    }

    public static boolean isKnifeBlade(ItemStack stack)
    {
        return bladeMaterialOf(stack).isPresent();
    }

    public static Optional<RangedWeaponTier> limbMaterialOf(ItemStack stack)
    {
        if (stack.isEmpty())
        {
            return Optional.empty();
        }
        Item item = stack.getItem();
        if (item == ModItems.COPPER_BOW_LIMB.get()) return Optional.of(RangedWeaponTier.COPPER);
        if (item == ModItems.IRON_BOW_LIMB.get()) return Optional.of(RangedWeaponTier.IRON);
        if (item == ModItems.GOLDEN_BOW_LIMB.get()) return Optional.of(RangedWeaponTier.GOLD);
        if (item == ModItems.AMETHYST_BOW_LIMB.get()) return Optional.of(RangedWeaponTier.AMETHYST);
        if (item == ModItems.OBSIDIAN_BOW_LIMB.get()) return Optional.of(RangedWeaponTier.OBSIDIAN);
        if (item == ModItems.DIAMOND_BOW_LIMB.get()) return Optional.of(RangedWeaponTier.DIAMOND);
        if (item == ModItems.NETHERITE_BOW_LIMB.get()) return Optional.of(RangedWeaponTier.NETHERITE);
        return Optional.empty();
    }

    public static Optional<RangedWeaponTier> bladeMaterialOf(ItemStack stack)
    {
        if (stack.isEmpty())
        {
            return Optional.empty();
        }
        Item item = stack.getItem();
        if (item == ModItems.COPPER_BLADE.get()) return Optional.of(RangedWeaponTier.COPPER);
        if (item == ModItems.IRON_BLADE.get()) return Optional.of(RangedWeaponTier.IRON);
        if (item == ModItems.GOLDEN_BLADE.get()) return Optional.of(RangedWeaponTier.GOLD);
        if (item == ModItems.AMETHYST_BLADE.get()) return Optional.of(RangedWeaponTier.AMETHYST);
        if (item == ModItems.OBSIDIAN_BLADE.get()) return Optional.of(RangedWeaponTier.OBSIDIAN);
        if (item == ModItems.DIAMOND_BLADE.get()) return Optional.of(RangedWeaponTier.DIAMOND);
        if (item == ModItems.NETHERITE_BLADE.get()) return Optional.of(RangedWeaponTier.NETHERITE);
        return Optional.empty();
    }

    public static boolean isRangedAssembly(List<ItemStack> stacks)
    {
        return isBowAssembly(stacks) || isCrossbowAssembly(stacks) || isTridentAssembly(stacks);
    }

    public static boolean canAdd(List<ItemStack> current, ItemStack incoming)
    {
        if (incoming.isEmpty())
        {
            return false;
        }
        if (current.isEmpty())
        {
            return isVanillaRangedBase(incoming);
        }
        if (isBowAssembly(current) || (current.size() == 1 && isVanillaBow(current.get(0))))
        {
            return canAddLimb(current, incoming, true);
        }
        if (isCrossbowAssembly(current) || (current.size() == 1 && isVanillaCrossbow(current.get(0))))
        {
            return canAddLimb(current, incoming, false);
        }
        if (isTridentAssembly(current) || (current.size() == 1 && isVanillaTrident(current.get(0))))
        {
            return canAddBlade(current, incoming);
        }
        return false;
    }

    private static boolean canAddLimb(List<ItemStack> current, ItemStack incoming, boolean bow)
    {
        if (current.size() >= 2 || !isBowLimb(incoming))
        {
            return false;
        }
        if (current.size() == 1)
        {
            return bow ? isVanillaBow(current.get(0)) : isVanillaCrossbow(current.get(0));
        }
        return false;
    }

    private static boolean canAddBlade(List<ItemStack> current, ItemStack incoming)
    {
        if (!isKnifeBlade(incoming) || current.isEmpty() || !isVanillaTrident(current.get(0)))
        {
            return false;
        }
        long blades = current.stream().skip(1).count();
        if (blades >= TRIDENT_BLADES)
        {
            return false;
        }
        Optional<RangedWeaponTier> next = bladeMaterialOf(incoming);
        if (next.isEmpty())
        {
            return false;
        }
        for (int i = 1; i < current.size(); i++)
        {
            Optional<RangedWeaponTier> existing = bladeMaterialOf(current.get(i));
            if (existing.isEmpty() || existing.get() != next.get())
            {
                return false;
            }
        }
        return true;
    }

    public static boolean isBowAssembly(List<ItemStack> stacks)
    {
        if (stacks.size() == 1)
        {
            return isVanillaBow(stacks.get(0));
        }
        return stacks.size() == 2 && isVanillaBow(stacks.get(0)) && isBowLimb(stacks.get(1))
                || stacks.size() == 2 && isBowLimb(stacks.get(0)) && isVanillaBow(stacks.get(1));
    }

    public static boolean isCrossbowAssembly(List<ItemStack> stacks)
    {
        if (stacks.size() == 1)
        {
            return isVanillaCrossbow(stacks.get(0));
        }
        return stacks.size() == 2 && isVanillaCrossbow(stacks.get(0)) && isBowLimb(stacks.get(1))
                || stacks.size() == 2 && isBowLimb(stacks.get(0)) && isVanillaCrossbow(stacks.get(1));
    }

    public static boolean isTridentAssembly(List<ItemStack> stacks)
    {
        if (stacks.isEmpty() || stacks.size() > 1 + TRIDENT_BLADES)
        {
            return false;
        }
        if (!isVanillaTrident(stacks.get(0)))
        {
            return false;
        }
        if (stacks.size() == 1)
        {
            return true;
        }
        Optional<RangedWeaponTier> locked = Optional.empty();
        for (int i = 1; i < stacks.size(); i++)
        {
            Optional<RangedWeaponTier> mat = bladeMaterialOf(stacks.get(i));
            if (mat.isEmpty())
            {
                return false;
            }
            if (locked.isEmpty())
            {
                locked = mat;
            }
            else if (locked.get() != mat.get())
            {
                return false;
            }
        }
        return true;
    }

    public static boolean canFinishWithHammer(List<ItemStack> assembly, ItemStack hammer)
    {
        Optional<WorkStationCrafting.HammerTier> held = WorkStationCrafting.hammerTierOf(hammer);
        if (held.isEmpty())
        {
            return false;
        }
        Optional<RangedWeaponTier> mat = assemblyMaterial(assembly);
        return mat.isPresent()
                && isComplete(assembly)
                && held.get().meets(mat.get().minHammer());
    }

    public static boolean isComplete(List<ItemStack> assembly)
    {
        if (assembly.size() == 2 && (isBowAssembly(assembly) || isCrossbowAssembly(assembly)))
        {
            return findBase(assembly).isPresent() && findLimb(assembly).isPresent();
        }
        if (isTridentAssembly(assembly) && assembly.size() == 1 + TRIDENT_BLADES)
        {
            return true;
        }
        return false;
    }

    public static Optional<ItemStack> tryCraft(List<ItemStack> assembly)
    {
        if (!isComplete(assembly))
        {
            return Optional.empty();
        }
        Optional<RangedWeaponTier> matOpt = assemblyMaterial(assembly);
        if (matOpt.isEmpty())
        {
            return Optional.empty();
        }
        RangedWeaponTier mat = matOpt.get();

        Optional<ItemStack> base = findBase(assembly);
        if (base.isEmpty())
        {
            return Optional.empty();
        }
        ItemStack baseStack = base.get();
        Item finished;
        if (isVanillaBow(baseStack))
        {
            finished = bowFor(mat);
        }
        else if (isVanillaCrossbow(baseStack))
        {
            finished = crossbowFor(mat);
        }
        else if (isVanillaTrident(baseStack))
        {
            finished = tridentFor(mat);
        }
        else
        {
            return Optional.empty();
        }
        ItemStack result = new ItemStack(finished);
        EnchantmentHelper.setEnchantments(EnchantmentHelper.getEnchantments(baseStack), result);
        if (baseStack.hasCustomHoverName())
        {
            result.setHoverName(baseStack.getHoverName());
        }
        return Optional.of(result);
    }

    private static Optional<RangedWeaponTier> assemblyMaterial(List<ItemStack> assembly)
    {
        Optional<ItemStack> limb = findLimb(assembly);
        if (limb.isPresent())
        {
            return limbMaterialOf(limb.get());
        }
        List<RangedWeaponTier> blades = new ArrayList<>();
        for (ItemStack stack : assembly)
        {
            bladeMaterialOf(stack).ifPresent(blades::add);
        }
        if (blades.size() == TRIDENT_BLADES && blades.stream().allMatch(b -> b == blades.get(0)))
        {
            return Optional.of(blades.get(0));
        }
        return Optional.empty();
    }

    private static Optional<ItemStack> findBase(List<ItemStack> stacks)
    {
        for (ItemStack stack : stacks)
        {
            if (isVanillaRangedBase(stack))
            {
                return Optional.of(stack);
            }
        }
        return Optional.empty();
    }

    private static Optional<ItemStack> findLimb(List<ItemStack> stacks)
    {
        for (ItemStack stack : stacks)
        {
            if (isBowLimb(stack))
            {
                return Optional.of(stack);
            }
        }
        return Optional.empty();
    }

    private static Item bowFor(RangedWeaponTier mat)
    {
        return switch (mat)
        {
            case COPPER -> ModItems.COPPER_BOW.get();
            case GOLD -> ModItems.GOLDEN_BOW.get();
            case IRON -> ModItems.IRON_BOW.get();
            case AMETHYST -> ModItems.AMETHYST_BOW.get();
            case OBSIDIAN -> ModItems.OBSIDIAN_BOW.get();
            case DIAMOND -> ModItems.DIAMOND_BOW.get();
            case NETHERITE -> ModItems.NETHERITE_BOW.get();
        };
    }

    private static Item crossbowFor(RangedWeaponTier mat)
    {
        return switch (mat)
        {
            case COPPER -> ModItems.COPPER_CROSSBOW.get();
            case GOLD -> ModItems.GOLDEN_CROSSBOW.get();
            case IRON -> ModItems.IRON_CROSSBOW.get();
            case AMETHYST -> ModItems.AMETHYST_CROSSBOW.get();
            case OBSIDIAN -> ModItems.OBSIDIAN_CROSSBOW.get();
            case DIAMOND -> ModItems.DIAMOND_CROSSBOW.get();
            case NETHERITE -> ModItems.NETHERITE_CROSSBOW.get();
        };
    }

    private static Item tridentFor(RangedWeaponTier mat)
    {
        return switch (mat)
        {
            case COPPER -> ModItems.COPPER_TRIDENT.get();
            case GOLD -> ModItems.GOLDEN_TRIDENT.get();
            case IRON -> ModItems.IRON_TRIDENT.get();
            case AMETHYST -> ModItems.AMETHYST_TRIDENT.get();
            case OBSIDIAN -> ModItems.OBSIDIAN_TRIDENT.get();
            case DIAMOND -> ModItems.DIAMOND_TRIDENT.get();
            case NETHERITE -> ModItems.NETHERITE_TRIDENT.get();
        };
    }
}
