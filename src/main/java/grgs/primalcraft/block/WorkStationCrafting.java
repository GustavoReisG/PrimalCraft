package grgs.primalcraft.block;

import grgs.primalcraft.item.ArmorPlating;
import grgs.primalcraft.item.ChiselCrafting;
import grgs.primalcraft.item.HammerItem;
import grgs.primalcraft.item.ModBowItem;
import grgs.primalcraft.item.ModCrossbowItem;
import grgs.primalcraft.item.ModItems;
import grgs.primalcraft.item.ModTridentItem;
import grgs.primalcraft.item.RangedWeaponUpgrade;
import grgs.primalcraft.item.ShieldPlating;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;

/**
 * Work Station assembly for flint → netherite tools (incl. copper).
 * Finished by striking with a hammer of sufficient tier.
 * Netherite parts come from smithing (diamond part + netherite ingot), then assemble here.
 */
public final class WorkStationCrafting
{
    public enum Material
    {
        FLINT(HammerTier.COPPER),
        COPPER(HammerTier.COPPER),
        GOLD(HammerTier.COPPER),
        IRON(HammerTier.COPPER),
        AMETHYST(HammerTier.IRON),
        OBSIDIAN(HammerTier.AMETHYST),
        DIAMOND(HammerTier.OBSIDIAN),
        NETHERITE(HammerTier.DIAMOND);

        private final HammerTier minHammer;

        Material(HammerTier minHammer)
        {
            this.minHammer = minHammer;
        }

        public HammerTier minHammer()
        {
            return minHammer;
        }
    }

    /** Hammer strength for assembly gates (higher ordinal can do lower jobs). */
    public enum HammerTier
    {
        COPPER,
        IRON,
        AMETHYST,
        OBSIDIAN,
        DIAMOND,
        NETHERITE;

        public boolean meets(HammerTier required)
        {
            return ordinal() >= required.ordinal();
        }
    }

    public enum PartRole
    {
        STICK,
        SMALL_STICK,
        FLINT,
        PICKAXE_HEAD,
        AXE_HEAD,
        SHOVEL_HEAD,
        HOE_HEAD,
        BLADE,
        LONGBLADE,
        SWORD_SUPPORT,
        CHISEL_HEAD,
        HAMMER_HEAD
    }

    public record Part(Material material, PartRole role)
    {
    }

    private WorkStationCrafting()
    {
    }

    public static boolean isPlaceable(ItemStack stack)
    {
        if (stack.isEmpty())
        {
            return false;
        }
        if (ArmorPlating.isLeatherArmor(stack) || ArmorPlating.isArmorPlate(stack)
                || ShieldPlating.isWoodenBase(stack)
                || RangedWeaponUpgrade.isVanillaRangedBase(stack)
                || RangedWeaponUpgrade.isBowLimb(stack))
        {
            return true;
        }
        if (IwsCrafting.isPlaceable(stack))
        {
            return true;
        }
        if (stack.is(Items.FLINT) || stack.is(Items.STICK) || stack.is(ModItems.SMALL_STICK.get()))
        {
            return true;
        }
        return identify(stack).isPresent();
    }

    public static Optional<Part> identify(ItemStack stack)
    {
        if (stack.isEmpty())
        {
            return Optional.empty();
        }
        Item item = stack.getItem();
        if (item == Items.STICK)
        {
            return Optional.of(new Part(null, PartRole.STICK));
        }
        if (item == ModItems.SMALL_STICK.get())
        {
            return Optional.of(new Part(null, PartRole.SMALL_STICK));
        }
        if (item == Items.FLINT)
        {
            return Optional.of(new Part(Material.FLINT, PartRole.FLINT));
        }
        return matchMaterialPart(item);
    }

    private static Optional<Part> matchMaterialPart(Item item)
    {
        if (is(item, ModItems.FLINT_PICKAXE_HEAD)) return Optional.of(new Part(Material.FLINT, PartRole.PICKAXE_HEAD));
        if (is(item, ModItems.FLINT_AXE_HEAD)) return Optional.of(new Part(Material.FLINT, PartRole.AXE_HEAD));
        if (is(item, ModItems.FLINT_SHOVEL_HEAD)) return Optional.of(new Part(Material.FLINT, PartRole.SHOVEL_HEAD));
        if (is(item, ModItems.FLINT_HOE_HEAD)) return Optional.of(new Part(Material.FLINT, PartRole.HOE_HEAD));
        if (is(item, ModItems.FLINT_BLADE)) return Optional.of(new Part(Material.FLINT, PartRole.BLADE));
        if (is(item, ModItems.FLINT_LONGBLADE)) return Optional.of(new Part(Material.FLINT, PartRole.LONGBLADE));
        if (is(item, ModItems.FLINT_SWORD_SUPPORT)) return Optional.of(new Part(Material.FLINT, PartRole.SWORD_SUPPORT));
        if (is(item, ModItems.FLINT_HAMMER_HEAD)) return Optional.of(new Part(Material.FLINT, PartRole.HAMMER_HEAD));

        if (is(item, ModItems.COPPER_PICKAXE_HEAD)) return Optional.of(new Part(Material.COPPER, PartRole.PICKAXE_HEAD));
        if (is(item, ModItems.COPPER_AXE_HEAD)) return Optional.of(new Part(Material.COPPER, PartRole.AXE_HEAD));
        if (is(item, ModItems.COPPER_SHOVEL_HEAD)) return Optional.of(new Part(Material.COPPER, PartRole.SHOVEL_HEAD));
        if (is(item, ModItems.COPPER_HOE_HEAD)) return Optional.of(new Part(Material.COPPER, PartRole.HOE_HEAD));
        if (is(item, ModItems.COPPER_BLADE)) return Optional.of(new Part(Material.COPPER, PartRole.BLADE));
        if (is(item, ModItems.COPPER_LONGBLADE)) return Optional.of(new Part(Material.COPPER, PartRole.LONGBLADE));
        if (is(item, ModItems.COPPER_SWORD_SUPPORT)) return Optional.of(new Part(Material.COPPER, PartRole.SWORD_SUPPORT));
        if (is(item, ModItems.COPPER_CHISEL_HEAD)) return Optional.of(new Part(Material.COPPER, PartRole.CHISEL_HEAD));
        if (is(item, ModItems.COPPER_HAMMER_HEAD)) return Optional.of(new Part(Material.COPPER, PartRole.HAMMER_HEAD));
        if (is(item, ModItems.GOLDEN_HAMMER_HEAD)) return Optional.of(new Part(Material.GOLD, PartRole.HAMMER_HEAD));
        if (is(item, ModItems.GOLDEN_BLADE)) return Optional.of(new Part(Material.GOLD, PartRole.BLADE));
        if (is(item, ModItems.GOLDEN_LONGBLADE)) return Optional.of(new Part(Material.GOLD, PartRole.LONGBLADE));
        if (is(item, ModItems.GOLDEN_SWORD_SUPPORT)) return Optional.of(new Part(Material.GOLD, PartRole.SWORD_SUPPORT));
        if (is(item, ModItems.GOLDEN_PICKAXE_HEAD)) return Optional.of(new Part(Material.GOLD, PartRole.PICKAXE_HEAD));
        if (is(item, ModItems.GOLDEN_AXE_HEAD)) return Optional.of(new Part(Material.GOLD, PartRole.AXE_HEAD));
        if (is(item, ModItems.GOLDEN_SHOVEL_HEAD)) return Optional.of(new Part(Material.GOLD, PartRole.SHOVEL_HEAD));
        if (is(item, ModItems.GOLDEN_HOE_HEAD)) return Optional.of(new Part(Material.GOLD, PartRole.HOE_HEAD));
        if (is(item, ModItems.GOLDEN_CHISEL_HEAD)) return Optional.of(new Part(Material.GOLD, PartRole.CHISEL_HEAD));

        if (is(item, ModItems.IRON_PICKAXE_HEAD)) return Optional.of(new Part(Material.IRON, PartRole.PICKAXE_HEAD));
        if (is(item, ModItems.IRON_AXE_HEAD)) return Optional.of(new Part(Material.IRON, PartRole.AXE_HEAD));
        if (is(item, ModItems.IRON_SHOVEL_HEAD)) return Optional.of(new Part(Material.IRON, PartRole.SHOVEL_HEAD));
        if (is(item, ModItems.IRON_HOE_HEAD)) return Optional.of(new Part(Material.IRON, PartRole.HOE_HEAD));
        if (is(item, ModItems.IRON_BLADE)) return Optional.of(new Part(Material.IRON, PartRole.BLADE));
        if (is(item, ModItems.IRON_LONGBLADE)) return Optional.of(new Part(Material.IRON, PartRole.LONGBLADE));
        if (is(item, ModItems.IRON_SWORD_SUPPORT)) return Optional.of(new Part(Material.IRON, PartRole.SWORD_SUPPORT));
        if (is(item, ModItems.IRON_CHISEL_HEAD)) return Optional.of(new Part(Material.IRON, PartRole.CHISEL_HEAD));
        if (is(item, ModItems.IRON_HAMMER_HEAD)) return Optional.of(new Part(Material.IRON, PartRole.HAMMER_HEAD));

        if (is(item, ModItems.AMETHYST_PICKAXE_HEAD)) return Optional.of(new Part(Material.AMETHYST, PartRole.PICKAXE_HEAD));
        if (is(item, ModItems.AMETHYST_AXE_HEAD)) return Optional.of(new Part(Material.AMETHYST, PartRole.AXE_HEAD));
        if (is(item, ModItems.AMETHYST_SHOVEL_HEAD)) return Optional.of(new Part(Material.AMETHYST, PartRole.SHOVEL_HEAD));
        if (is(item, ModItems.AMETHYST_HOE_HEAD)) return Optional.of(new Part(Material.AMETHYST, PartRole.HOE_HEAD));
        if (is(item, ModItems.AMETHYST_BLADE)) return Optional.of(new Part(Material.AMETHYST, PartRole.BLADE));
        if (is(item, ModItems.AMETHYST_LONGBLADE)) return Optional.of(new Part(Material.AMETHYST, PartRole.LONGBLADE));
        if (is(item, ModItems.AMETHYST_SWORD_SUPPORT)) return Optional.of(new Part(Material.AMETHYST, PartRole.SWORD_SUPPORT));
        if (is(item, ModItems.AMETHYST_CHISEL_HEAD)) return Optional.of(new Part(Material.AMETHYST, PartRole.CHISEL_HEAD));
        if (is(item, ModItems.AMETHYST_HAMMER_HEAD)) return Optional.of(new Part(Material.AMETHYST, PartRole.HAMMER_HEAD));

        if (is(item, ModItems.OBSIDIAN_PICKAXE_HEAD)) return Optional.of(new Part(Material.OBSIDIAN, PartRole.PICKAXE_HEAD));
        if (is(item, ModItems.OBSIDIAN_AXE_HEAD)) return Optional.of(new Part(Material.OBSIDIAN, PartRole.AXE_HEAD));
        if (is(item, ModItems.OBSIDIAN_SHOVEL_HEAD)) return Optional.of(new Part(Material.OBSIDIAN, PartRole.SHOVEL_HEAD));
        if (is(item, ModItems.OBSIDIAN_HOE_HEAD)) return Optional.of(new Part(Material.OBSIDIAN, PartRole.HOE_HEAD));
        if (is(item, ModItems.OBSIDIAN_BLADE)) return Optional.of(new Part(Material.OBSIDIAN, PartRole.BLADE));
        if (is(item, ModItems.OBSIDIAN_LONGBLADE)) return Optional.of(new Part(Material.OBSIDIAN, PartRole.LONGBLADE));
        if (is(item, ModItems.OBSIDIAN_SWORD_SUPPORT)) return Optional.of(new Part(Material.OBSIDIAN, PartRole.SWORD_SUPPORT));
        if (is(item, ModItems.OBSIDIAN_CHISEL_HEAD)) return Optional.of(new Part(Material.OBSIDIAN, PartRole.CHISEL_HEAD));
        if (is(item, ModItems.OBSIDIAN_HAMMER_HEAD)) return Optional.of(new Part(Material.OBSIDIAN, PartRole.HAMMER_HEAD));

        if (is(item, ModItems.DIAMOND_PICKAXE_HEAD)) return Optional.of(new Part(Material.DIAMOND, PartRole.PICKAXE_HEAD));
        if (is(item, ModItems.DIAMOND_AXE_HEAD)) return Optional.of(new Part(Material.DIAMOND, PartRole.AXE_HEAD));
        if (is(item, ModItems.DIAMOND_SHOVEL_HEAD)) return Optional.of(new Part(Material.DIAMOND, PartRole.SHOVEL_HEAD));
        if (is(item, ModItems.DIAMOND_HOE_HEAD)) return Optional.of(new Part(Material.DIAMOND, PartRole.HOE_HEAD));
        if (is(item, ModItems.DIAMOND_BLADE)) return Optional.of(new Part(Material.DIAMOND, PartRole.BLADE));
        if (is(item, ModItems.DIAMOND_LONGBLADE)) return Optional.of(new Part(Material.DIAMOND, PartRole.LONGBLADE));
        if (is(item, ModItems.DIAMOND_SWORD_SUPPORT)) return Optional.of(new Part(Material.DIAMOND, PartRole.SWORD_SUPPORT));
        if (is(item, ModItems.DIAMOND_CHISEL_HEAD)) return Optional.of(new Part(Material.DIAMOND, PartRole.CHISEL_HEAD));
        if (is(item, ModItems.DIAMOND_HAMMER_HEAD)) return Optional.of(new Part(Material.DIAMOND, PartRole.HAMMER_HEAD));

        if (is(item, ModItems.NETHERITE_PICKAXE_HEAD)) return Optional.of(new Part(Material.NETHERITE, PartRole.PICKAXE_HEAD));
        if (is(item, ModItems.NETHERITE_AXE_HEAD)) return Optional.of(new Part(Material.NETHERITE, PartRole.AXE_HEAD));
        if (is(item, ModItems.NETHERITE_SHOVEL_HEAD)) return Optional.of(new Part(Material.NETHERITE, PartRole.SHOVEL_HEAD));
        if (is(item, ModItems.NETHERITE_HOE_HEAD)) return Optional.of(new Part(Material.NETHERITE, PartRole.HOE_HEAD));
        if (is(item, ModItems.NETHERITE_BLADE)) return Optional.of(new Part(Material.NETHERITE, PartRole.BLADE));
        if (is(item, ModItems.NETHERITE_LONGBLADE)) return Optional.of(new Part(Material.NETHERITE, PartRole.LONGBLADE));
        if (is(item, ModItems.NETHERITE_SWORD_SUPPORT)) return Optional.of(new Part(Material.NETHERITE, PartRole.SWORD_SUPPORT));
        if (is(item, ModItems.NETHERITE_CHISEL_HEAD)) return Optional.of(new Part(Material.NETHERITE, PartRole.CHISEL_HEAD));
        if (is(item, ModItems.NETHERITE_HAMMER_HEAD)) return Optional.of(new Part(Material.NETHERITE, PartRole.HAMMER_HEAD));

        return Optional.empty();
    }

    private static boolean is(Item item, RegistryObject<Item> reg)
    {
        return item == reg.get();
    }

    public static boolean canAdd(List<ItemStack> current, ItemStack incoming)
    {
        if (!isPlaceable(incoming))
        {
            return false;
        }
        if (ArmorPlating.canAdd(current, incoming) || ShieldPlating.canAdd(current, incoming)
                || RangedWeaponUpgrade.canAdd(current, incoming))
        {
            return true;
        }
        // Do not mix plating / ranged upgrades with tool-part assembly.
        if (ArmorPlating.isArmorAssembly(current)
                || ShieldPlating.isShieldAssembly(current)
                || RangedWeaponUpgrade.isRangedAssembly(current)
                || ArmorPlating.isLeatherArmor(incoming)
                || ShieldPlating.isWoodenBase(incoming)
                || ArmorPlating.isArmorPlate(incoming)
                || RangedWeaponUpgrade.isVanillaRangedBase(incoming)
                || RangedWeaponUpgrade.isBowLimb(incoming))
        {
            return false;
        }
        // All Improvised Work Station assemblies are also valid here.
        if (IwsCrafting.canAdd(current, incoming))
        {
            return true;
        }
        if (current.isEmpty())
        {
            return true;
        }
        if (current.size() == 1 && isFinishedTool(current.get(0)))
        {
            return false;
        }

        List<Part> parts = new ArrayList<>();
        for (ItemStack stack : current)
        {
            Optional<Part> p = identify(stack);
            if (p.isEmpty())
            {
                return false;
            }
            parts.add(p.get());
        }
        Optional<Part> nextOpt = identify(incoming);
        if (nextOpt.isEmpty())
        {
            return false;
        }
        Part add = nextOpt.get();
        Material locked = lockedMaterial(parts);
        if (add.material() != null && locked != null && add.material() != locked)
        {
            return false;
        }
        // Shears (WS): two knife blades of the same non-copper / non-flint material.
        if (add.role() == PartRole.BLADE && parts.stream().allMatch(p -> p.role() == PartRole.BLADE))
        {
            List<Part> combined = new ArrayList<>(parts);
            combined.add(add);
            return isShearsPartial(combined);
        }
        if (parts.stream().anyMatch(p -> p.role() == add.role()))
        {
            return false;
        }

        List<Part> combined = new ArrayList<>(parts);
        combined.add(add);
        return isValidPartial(combined);
    }

    private static Material lockedMaterial(List<Part> parts)
    {
        for (Part p : parts)
        {
            if (p.material() != null)
            {
                return p.material();
            }
        }
        return null;
    }

    private static boolean isValidPartial(List<Part> parts)
    {
        EnumSet<PartRole> roles = EnumSet.noneOf(PartRole.class);
        for (Part p : parts)
        {
            if (!roles.add(p.role()))
            {
                return false;
            }
        }
        return isToolPartial(roles) || isKnifePartial(roles) || isChiselPartial(roles)
                || isSwordPartial(roles) || isHammerPartial(roles) || isShearsPartial(parts);
    }

    /**
     * Shears on WS: two blades, same material.
     * Flint/copper use IWS; iron shears replace vanilla and have no craft.
     */
    private static boolean isShearsPartial(List<Part> parts)
    {
        if (parts.isEmpty() || parts.size() > 2)
        {
            return false;
        }
        Material mat = null;
        for (Part p : parts)
        {
            if (p.role() != PartRole.BLADE || p.material() == null)
            {
                return false;
            }
            if (p.material() == Material.FLINT || p.material() == Material.COPPER
                    || p.material() == Material.IRON)
            {
                return false;
            }
            if (mat == null)
            {
                mat = p.material();
            }
            else if (mat != p.material())
            {
                return false;
            }
        }
        return true;
    }

    private static boolean isToolPartial(EnumSet<PartRole> roles)
    {
        EnumSet<PartRole> heads = EnumSet.of(
                PartRole.PICKAXE_HEAD, PartRole.AXE_HEAD, PartRole.SHOVEL_HEAD, PartRole.HOE_HEAD);
        int headCount = 0;
        PartRole head = null;
        for (PartRole h : heads)
        {
            if (roles.contains(h))
            {
                headCount++;
                head = h;
            }
        }
        if (headCount > 1)
        {
            return false;
        }
        EnumSet<PartRole> leftover = EnumSet.copyOf(roles);
        leftover.remove(PartRole.STICK);
        if (head != null)
        {
            leftover.remove(head);
        }
        if (!leftover.isEmpty())
        {
            return false;
        }
        return roles.contains(PartRole.STICK) || headCount == 1;
    }

    private static boolean isKnifePartial(EnumSet<PartRole> roles)
    {
        EnumSet<PartRole> leftover = EnumSet.copyOf(roles);
        leftover.remove(PartRole.SMALL_STICK);
        leftover.remove(PartRole.BLADE);
        return leftover.isEmpty()
                && (roles.contains(PartRole.SMALL_STICK) || roles.contains(PartRole.BLADE));
    }

    private static boolean isChiselPartial(EnumSet<PartRole> roles)
    {
        EnumSet<PartRole> leftover = EnumSet.copyOf(roles);
        leftover.remove(PartRole.SMALL_STICK);
        leftover.remove(PartRole.CHISEL_HEAD);
        leftover.remove(PartRole.FLINT);
        if (!leftover.isEmpty())
        {
            return false;
        }
        if (roles.contains(PartRole.CHISEL_HEAD) && roles.contains(PartRole.FLINT))
        {
            return false;
        }
        return roles.contains(PartRole.SMALL_STICK)
                || roles.contains(PartRole.CHISEL_HEAD)
                || roles.contains(PartRole.FLINT);
    }

    private static boolean isHammerPartial(EnumSet<PartRole> roles)
    {
        EnumSet<PartRole> leftover = EnumSet.copyOf(roles);
        leftover.remove(PartRole.STICK);
        leftover.remove(PartRole.HAMMER_HEAD);
        return leftover.isEmpty()
                && (roles.contains(PartRole.STICK) || roles.contains(PartRole.HAMMER_HEAD));
    }

    private static boolean isSwordPartial(EnumSet<PartRole> roles)
    {
        EnumSet<PartRole> leftover = EnumSet.copyOf(roles);
        leftover.remove(PartRole.SMALL_STICK);
        leftover.remove(PartRole.LONGBLADE);
        leftover.remove(PartRole.SWORD_SUPPORT);
        return leftover.isEmpty()
                && !roles.isEmpty()
                && (roles.contains(PartRole.LONGBLADE)
                || roles.contains(PartRole.SWORD_SUPPORT)
                || roles.contains(PartRole.SMALL_STICK));
    }

    public static boolean isFinishedTool(ItemStack stack)
    {
        Item item = stack.getItem();
        return item == ModItems.FLINT_PICKAXE.get() || item == ModItems.FLINT_AXE.get()
                || item == ModItems.FLINT_SHOVEL.get() || item == ModItems.FLINT_HOE.get()
                || item == ModItems.FLINT_SWORD.get() || item == ModItems.FLINT_KNIFE.get()
                || item == ModItems.FLINT_CHISEL.get() || item == ModItems.FLINT_HAMMER.get()
                || item == ModItems.COPPER_PICKAXE.get() || item == ModItems.COPPER_AXE.get()
                || item == ModItems.COPPER_SHOVEL.get() || item == ModItems.COPPER_HOE.get()
                || item == ModItems.COPPER_SWORD.get() || item == ModItems.COPPER_KNIFE.get()
                || item == ModItems.COPPER_CHISEL.get() || item == ModItems.COPPER_HAMMER.get()
                || item == ModItems.GOLDEN_HAMMER.get()
                || item == Items.IRON_PICKAXE || item == Items.IRON_AXE || item == Items.IRON_SHOVEL
                || item == Items.IRON_HOE || item == Items.IRON_SWORD
                || item == ModItems.IRON_KNIFE.get() || item == ModItems.IRON_CHISEL.get()
                || item == ModItems.IRON_HAMMER.get()
                || item == ModItems.AMETHYST_PICKAXE.get() || item == ModItems.AMETHYST_AXE.get()
                || item == ModItems.AMETHYST_SHOVEL.get() || item == ModItems.AMETHYST_HOE.get()
                || item == ModItems.AMETHYST_SWORD.get() || item == ModItems.AMETHYST_KNIFE.get()
                || item == ModItems.AMETHYST_CHISEL.get() || item == ModItems.AMETHYST_HAMMER.get()
                || item == ModItems.OBSIDIAN_PICKAXE.get() || item == ModItems.OBSIDIAN_AXE.get()
                || item == ModItems.OBSIDIAN_SHOVEL.get() || item == ModItems.OBSIDIAN_HOE.get()
                || item == ModItems.OBSIDIAN_SWORD.get() || item == ModItems.OBSIDIAN_KNIFE.get()
                || item == ModItems.OBSIDIAN_CHISEL.get() || item == ModItems.OBSIDIAN_HAMMER.get()
                || item == Items.DIAMOND_PICKAXE || item == Items.DIAMOND_AXE || item == Items.DIAMOND_SHOVEL
                || item == Items.DIAMOND_HOE || item == Items.DIAMOND_SWORD
                || item == ModItems.DIAMOND_KNIFE.get() || item == ModItems.DIAMOND_CHISEL.get()
                || item == ModItems.DIAMOND_HAMMER.get()
                || item == Items.NETHERITE_PICKAXE || item == Items.NETHERITE_AXE || item == Items.NETHERITE_SHOVEL
                || item == Items.NETHERITE_HOE || item == Items.NETHERITE_SWORD
                || item == ModItems.NETHERITE_KNIFE.get() || item == ModItems.NETHERITE_CHISEL.get()
                || item == ModItems.NETHERITE_HAMMER.get()
                || item == ModItems.GOLDEN_SHEARS.get() || item == ModItems.IRON_SHEARS.get()
                || item == ModItems.AMETHYST_SHEARS.get() || item == ModItems.OBSIDIAN_SHEARS.get()
                || item == ModItems.DIAMOND_SHEARS.get() || item == ModItems.NETHERITE_SHEARS.get()
                || item instanceof ModBowItem || item instanceof ModCrossbowItem
                || item instanceof ModTridentItem;
    }

    public static Optional<ItemStack> tryCraft(List<ItemStack> stacks)
    {
        List<Part> parts = new ArrayList<>();
        for (ItemStack stack : stacks)
        {
            Optional<Part> p = identify(stack);
            if (p.isEmpty())
            {
                return Optional.empty();
            }
            parts.add(p.get());
        }

        EnumSet<PartRole> roles = EnumSet.noneOf(PartRole.class);
        for (Part p : parts)
        {
            roles.add(p.role());
        }

        Material mat = lockedMaterial(parts);
        if (mat == null)
        {
            return Optional.empty();
        }

        if (parts.size() == 2 && roles.contains(PartRole.SMALL_STICK) && roles.contains(PartRole.FLINT))
        {
            return Optional.of(new ItemStack(ModItems.FLINT_CHISEL.get()));
        }
        if (parts.size() == 2 && roles.contains(PartRole.SMALL_STICK) && roles.contains(PartRole.CHISEL_HEAD))
        {
            for (ItemStack stack : stacks)
            {
                Optional<ItemStack> chisel = ChiselCrafting.chiselFor(stack);
                if (chisel.isPresent())
                {
                    return chisel;
                }
            }
            return Optional.empty();
        }

        if (parts.size() == 2 && roles.contains(PartRole.STICK) && roles.contains(PartRole.HAMMER_HEAD))
        {
            Item hammer = hammerTool(mat);
            if (hammer == Items.AIR)
            {
                return Optional.empty();
            }
            return Optional.of(new ItemStack(hammer));
        }
        if (parts.size() == 2 && roles.contains(PartRole.STICK) && roles.contains(PartRole.PICKAXE_HEAD))
        {
            return Optional.of(new ItemStack(tool(mat, PartRole.PICKAXE_HEAD)));
        }
        if (parts.size() == 2 && roles.contains(PartRole.STICK) && roles.contains(PartRole.AXE_HEAD))
        {
            return Optional.of(new ItemStack(tool(mat, PartRole.AXE_HEAD)));
        }
        if (parts.size() == 2 && roles.contains(PartRole.STICK) && roles.contains(PartRole.SHOVEL_HEAD))
        {
            return Optional.of(new ItemStack(tool(mat, PartRole.SHOVEL_HEAD)));
        }
        if (parts.size() == 2 && roles.contains(PartRole.STICK) && roles.contains(PartRole.HOE_HEAD))
        {
            return Optional.of(new ItemStack(tool(mat, PartRole.HOE_HEAD)));
        }
        if (parts.size() == 2 && roles.contains(PartRole.SMALL_STICK) && roles.contains(PartRole.BLADE))
        {
            return Optional.of(new ItemStack(tool(mat, PartRole.BLADE)));
        }
        if (parts.size() == 2 && isShearsPartial(parts))
        {
            Item shears = shearsFor(mat);
            return shears == Items.AIR ? Optional.empty() : Optional.of(new ItemStack(shears));
        }
        if (parts.size() == 3
                && roles.contains(PartRole.SMALL_STICK)
                && roles.contains(PartRole.LONGBLADE)
                && roles.contains(PartRole.SWORD_SUPPORT))
        {
            return Optional.of(new ItemStack(tool(mat, PartRole.LONGBLADE)));
        }
        return Optional.empty();
    }

    private static Item shearsFor(Material mat)
    {
        return switch (mat)
        {
            case GOLD -> ModItems.GOLDEN_SHEARS.get();
            case AMETHYST -> ModItems.AMETHYST_SHEARS.get();
            case OBSIDIAN -> ModItems.OBSIDIAN_SHEARS.get();
            case DIAMOND -> ModItems.DIAMOND_SHEARS.get();
            case NETHERITE -> ModItems.NETHERITE_SHEARS.get();
            default -> Items.AIR; // flint/copper → IWS; iron → no craft (replaces vanilla)
        };
    }

    public static Optional<HammerTier> requiredHammer(List<ItemStack> assembly)
    {
        if (tryCraft(assembly).isEmpty())
        {
            return Optional.empty();
        }
        Material mat = null;
        for (ItemStack stack : assembly)
        {
            Optional<Part> p = identify(stack);
            if (p.isPresent() && p.get().material() != null)
            {
                mat = p.get().material();
                break;
            }
        }
        return mat == null ? Optional.empty() : Optional.of(mat.minHammer());
    }

    public static Optional<HammerTier> hammerTierOf(ItemStack stack)
    {
        if (stack.isEmpty() || !(stack.getItem() instanceof HammerItem))
        {
            return Optional.empty();
        }
        Item item = stack.getItem();
        if (item == ModItems.COPPER_HAMMER.get()) return Optional.of(HammerTier.COPPER);
        if (item == ModItems.GOLDEN_HAMMER.get()) return Optional.of(HammerTier.COPPER);
        if (item == ModItems.IRON_HAMMER.get()) return Optional.of(HammerTier.IRON);
        if (item == ModItems.AMETHYST_HAMMER.get()) return Optional.of(HammerTier.AMETHYST);
        if (item == ModItems.OBSIDIAN_HAMMER.get()) return Optional.of(HammerTier.OBSIDIAN);
        if (item == ModItems.DIAMOND_HAMMER.get()) return Optional.of(HammerTier.DIAMOND);
        if (item == ModItems.NETHERITE_HAMMER.get()) return Optional.of(HammerTier.NETHERITE);
        return Optional.empty();
    }

    public static boolean canFinishWithHammer(List<ItemStack> assembly, ItemStack hammer)
    {
        if (ArmorPlating.canFinishWithHammer(assembly, hammer)
                || ShieldPlating.canFinishWithHammer(assembly, hammer)
                || RangedWeaponUpgrade.canFinishWithHammer(assembly, hammer))
        {
            return true;
        }
        Optional<HammerTier> required = requiredHammer(assembly);
        Optional<HammerTier> held = hammerTierOf(hammer);
        if (required.isPresent() && held.isPresent() && held.get().meets(required.get()))
        {
            return true;
        }
        // IWS-tier crafts (flint/copper) can also be finished with any hammer on the WS.
        return held.isPresent() && IwsCrafting.tryCraft(assembly).isPresent();
    }

    /** Stone finishes the same knife/chisel crafts as on the Improvised Work Station. */
    public static boolean canFinishWithStone(List<ItemStack> assembly, ItemStack stone)
    {
        return !stone.isEmpty()
                && stone.is(ModItems.SMALL_STONE.get())
                && IwsCrafting.isValidBinder(assembly, stone);
    }

    public static boolean canFinishWithCord(List<ItemStack> assembly, ItemStack cord)
    {
        return IwsCrafting.isCordBinder(cord) && IwsCrafting.isValidBinder(assembly, cord);
    }

    private static Item hammerTool(Material mat)
    {
        return switch (mat)
        {
            case COPPER -> ModItems.COPPER_HAMMER.get();
            case GOLD -> ModItems.GOLDEN_HAMMER.get();
            case IRON -> ModItems.IRON_HAMMER.get();
            case AMETHYST -> ModItems.AMETHYST_HAMMER.get();
            case OBSIDIAN -> ModItems.OBSIDIAN_HAMMER.get();
            case DIAMOND -> ModItems.DIAMOND_HAMMER.get();
            case NETHERITE -> ModItems.NETHERITE_HAMMER.get();
            case FLINT -> ModItems.FLINT_HAMMER.get();
        };
    }

    private static Item tool(Material mat, PartRole from)
    {
        return switch (from)
        {
            case PICKAXE_HEAD -> switch (mat)
            {
                case FLINT -> ModItems.FLINT_PICKAXE.get();
                case COPPER -> ModItems.COPPER_PICKAXE.get();
                case GOLD -> Items.GOLDEN_PICKAXE;
                case IRON -> Items.IRON_PICKAXE;
                case AMETHYST -> ModItems.AMETHYST_PICKAXE.get();
                case OBSIDIAN -> ModItems.OBSIDIAN_PICKAXE.get();
                case DIAMOND -> Items.DIAMOND_PICKAXE;
                case NETHERITE -> Items.NETHERITE_PICKAXE;
            };
            case AXE_HEAD -> switch (mat)
            {
                case FLINT -> ModItems.FLINT_AXE.get();
                case COPPER -> ModItems.COPPER_AXE.get();
                case GOLD -> Items.GOLDEN_AXE;
                case IRON -> Items.IRON_AXE;
                case AMETHYST -> ModItems.AMETHYST_AXE.get();
                case OBSIDIAN -> ModItems.OBSIDIAN_AXE.get();
                case DIAMOND -> Items.DIAMOND_AXE;
                case NETHERITE -> Items.NETHERITE_AXE;
            };
            case SHOVEL_HEAD -> switch (mat)
            {
                case FLINT -> ModItems.FLINT_SHOVEL.get();
                case COPPER -> ModItems.COPPER_SHOVEL.get();
                case GOLD -> Items.GOLDEN_SHOVEL;
                case IRON -> Items.IRON_SHOVEL;
                case AMETHYST -> ModItems.AMETHYST_SHOVEL.get();
                case OBSIDIAN -> ModItems.OBSIDIAN_SHOVEL.get();
                case DIAMOND -> Items.DIAMOND_SHOVEL;
                case NETHERITE -> Items.NETHERITE_SHOVEL;
            };
            case HOE_HEAD -> switch (mat)
            {
                case FLINT -> ModItems.FLINT_HOE.get();
                case COPPER -> ModItems.COPPER_HOE.get();
                case GOLD -> Items.GOLDEN_HOE;
                case IRON -> Items.IRON_HOE;
                case AMETHYST -> ModItems.AMETHYST_HOE.get();
                case OBSIDIAN -> ModItems.OBSIDIAN_HOE.get();
                case DIAMOND -> Items.DIAMOND_HOE;
                case NETHERITE -> Items.NETHERITE_HOE;
            };
            case BLADE -> switch (mat)
            {
                case FLINT -> ModItems.FLINT_KNIFE.get();
                case COPPER -> ModItems.COPPER_KNIFE.get();
                case GOLD -> ModItems.GOLDEN_KNIFE.get();
                case IRON -> ModItems.IRON_KNIFE.get();
                case AMETHYST -> ModItems.AMETHYST_KNIFE.get();
                case OBSIDIAN -> ModItems.OBSIDIAN_KNIFE.get();
                case DIAMOND -> ModItems.DIAMOND_KNIFE.get();
                case NETHERITE -> ModItems.NETHERITE_KNIFE.get();
            };
            case LONGBLADE, SWORD_SUPPORT -> switch (mat)
            {
                case FLINT -> ModItems.FLINT_SWORD.get();
                case COPPER -> ModItems.COPPER_SWORD.get();
                case GOLD -> Items.GOLDEN_SWORD;
                case IRON -> Items.IRON_SWORD;
                case AMETHYST -> ModItems.AMETHYST_SWORD.get();
                case OBSIDIAN -> ModItems.OBSIDIAN_SWORD.get();
                case DIAMOND -> Items.DIAMOND_SWORD;
                case NETHERITE -> Items.NETHERITE_SWORD;
            };
            case HAMMER_HEAD -> hammerTool(mat);
            default -> Items.AIR;
        };
    }
}
