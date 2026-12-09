package grgs.primalcraft.block;

import grgs.primalcraft.item.ChiselCrafting;
import grgs.primalcraft.item.ModItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;

/**
 * Improvised Work Station assembly rules (flint / copper only).
 * Iron+ tools are assembled on the {@link WorkStationBlock} with a hammer.
 */
public final class IwsCrafting
{
    public enum Material
    {
        FLINT, COPPER, GOLD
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

    private IwsCrafting()
    {
    }

    public static boolean isPlaceable(ItemStack stack)
    {
        if (stack.isEmpty())
        {
            return false;
        }
        Item item = stack.getItem();
        if (item == Items.STICK || item == ModItems.SMALL_STICK.get() || item == Items.FLINT)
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
        // IWS finishes copper chisels from heads; flint chisel is small stick + flint.
        if (is(item, ModItems.COPPER_CHISEL_HEAD))
        {
            return Optional.of(new Part(Material.COPPER, PartRole.CHISEL_HEAD));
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
        if (is(item, ModItems.COPPER_HAMMER_HEAD)) return Optional.of(new Part(Material.COPPER, PartRole.HAMMER_HEAD));
        if (is(item, ModItems.GOLDEN_HAMMER_HEAD)) return Optional.of(new Part(Material.GOLD, PartRole.HAMMER_HEAD));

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
        // Shears: two knife blades of the same material (copper only on IWS).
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

    /** Copper shears = two copper knife blades. */
    private static boolean isShearsPartial(List<Part> parts)
    {
        if (parts.isEmpty() || parts.size() > 2)
        {
            return false;
        }
        for (Part p : parts)
        {
            if (p.role() != PartRole.BLADE || p.material() != Material.COPPER)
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
        if (!leftover.isEmpty())
        {
            return false;
        }
        return roles.contains(PartRole.SMALL_STICK) || roles.contains(PartRole.BLADE);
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
        if (!leftover.isEmpty())
        {
            return false;
        }
        return roles.contains(PartRole.STICK) || roles.contains(PartRole.HAMMER_HEAD);
    }

    private static boolean isSwordPartial(EnumSet<PartRole> roles)
    {
        EnumSet<PartRole> leftover = EnumSet.copyOf(roles);
        leftover.remove(PartRole.SMALL_STICK);
        leftover.remove(PartRole.LONGBLADE);
        leftover.remove(PartRole.SWORD_SUPPORT);
        if (!leftover.isEmpty())
        {
            return false;
        }
        // Must include at least one sword-specific piece, or only small stick (shared with knife).
        return !roles.isEmpty()
                && (roles.contains(PartRole.LONGBLADE)
                || roles.contains(PartRole.SWORD_SUPPORT)
                || roles.contains(PartRole.SMALL_STICK));
    }

    public static boolean isFinishedTool(ItemStack stack)
    {
        Item item = stack.getItem();
        return item == ModItems.FLINT_PICKAXE.get()
                || item == ModItems.FLINT_AXE.get()
                || item == ModItems.FLINT_SHOVEL.get()
                || item == ModItems.FLINT_HOE.get()
                || item == ModItems.FLINT_SWORD.get()
                || item == ModItems.FLINT_KNIFE.get()
                || item == ModItems.COPPER_PICKAXE.get()
                || item == ModItems.COPPER_AXE.get()
                || item == ModItems.COPPER_SHOVEL.get()
                || item == ModItems.COPPER_HOE.get()
                || item == ModItems.COPPER_SWORD.get()
                || item == ModItems.COPPER_KNIFE.get()
                || item == ModItems.FLINT_CHISEL.get()
                || item == ModItems.COPPER_CHISEL.get()
                || item == ModItems.FLINT_HAMMER.get()
                || item == ModItems.COPPER_HAMMER.get()
                || item == ModItems.GOLDEN_HAMMER.get()
                || item == ModItems.COPPER_SHEARS.get();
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

        Material mat = lockedMaterial(parts);
        if (mat == null)
        {
            return Optional.empty();
        }

        if (parts.size() == 2 && roles.contains(PartRole.STICK) && roles.contains(PartRole.HAMMER_HEAD))
        {
            if (mat == Material.FLINT)
            {
                return Optional.of(new ItemStack(ModItems.FLINT_HAMMER.get()));
            }
            if (mat == Material.COPPER)
            {
                return Optional.of(new ItemStack(ModItems.COPPER_HAMMER.get()));
            }
            if (mat == Material.GOLD)
            {
                return Optional.of(new ItemStack(ModItems.GOLDEN_HAMMER.get()));
            }
            return Optional.empty();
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
        if (parts.size() == 2 && isShearsPartial(parts) && mat == Material.COPPER)
        {
            return Optional.of(new ItemStack(ModItems.COPPER_SHEARS.get()));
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

    /** Shears = two copper knife blades (finished with cord). */
    public static boolean isShearsAssembly(List<ItemStack> stacks)
    {
        List<Part> parts = new ArrayList<>();
        for (ItemStack stack : stacks)
        {
            Optional<Part> p = identify(stack);
            if (p.isEmpty())
            {
                return false;
            }
            parts.add(p.get());
        }
        return parts.size() == 2 && isShearsPartial(parts);
    }

    /** Knife = small stick + blade (finished with a small stone). */
    public static boolean isKnifeAssembly(List<ItemStack> stacks)
    {
        if (stacks.size() != 2)
        {
            return false;
        }
        EnumSet<PartRole> roles = EnumSet.noneOf(PartRole.class);
        for (ItemStack stack : stacks)
        {
            Optional<Part> p = identify(stack);
            if (p.isEmpty())
            {
                return false;
            }
            roles.add(p.get().role());
        }
        return roles.contains(PartRole.SMALL_STICK) && roles.contains(PartRole.BLADE);
    }

    /** Chisel = small stick + flint, or small stick + metal chisel head (finished with a small stone). */
    public static boolean isChiselAssembly(List<ItemStack> stacks)
    {
        if (stacks.size() != 2)
        {
            return false;
        }
        EnumSet<PartRole> roles = EnumSet.noneOf(PartRole.class);
        for (ItemStack stack : stacks)
        {
            Optional<Part> p = identify(stack);
            if (p.isEmpty())
            {
                return false;
            }
            roles.add(p.get().role());
        }
        return roles.contains(PartRole.SMALL_STICK)
                && (roles.contains(PartRole.FLINT) || roles.contains(PartRole.CHISEL_HEAD));
    }

    /** Flint/copper/gold hammer = stick + hammer head (finished with fiber / string). */
    public static boolean isHammerAssembly(List<ItemStack> stacks)
    {
        if (stacks.size() != 2)
        {
            return false;
        }
        EnumSet<PartRole> roles = EnumSet.noneOf(PartRole.class);
        for (ItemStack stack : stacks)
        {
            Optional<Part> p = identify(stack);
            if (p.isEmpty())
            {
                return false;
            }
            roles.add(p.get().role());
        }
        return roles.contains(PartRole.STICK) && roles.contains(PartRole.HAMMER_HEAD);
    }

    /** Cord (fiber/string) finishes tools, swords & copper hammer; stone finishes knives & chisels. */
    public static boolean isCordBinder(ItemStack stack)
    {
        return !stack.isEmpty()
                && (stack.is(Items.STRING) || stack.is(ModItems.NATURAL_FIBER.get()));
    }

    public static boolean isValidBinder(List<ItemStack> assembly, ItemStack binder)
    {
        if (tryCraft(assembly).isEmpty())
        {
            return false;
        }
        if (isKnifeAssembly(assembly) || isChiselAssembly(assembly))
        {
            return binder.is(ModItems.SMALL_STONE.get());
        }
        // Tools, swords, hammers, shears — cord (or hammer elsewhere).
        return isCordBinder(binder);
    }

    private static Item tool(Material mat, PartRole from)
    {
        return switch (from)
        {
            case PICKAXE_HEAD -> mat == Material.FLINT ? ModItems.FLINT_PICKAXE.get() : ModItems.COPPER_PICKAXE.get();
            case AXE_HEAD -> mat == Material.FLINT ? ModItems.FLINT_AXE.get() : ModItems.COPPER_AXE.get();
            case SHOVEL_HEAD -> mat == Material.FLINT ? ModItems.FLINT_SHOVEL.get() : ModItems.COPPER_SHOVEL.get();
            case HOE_HEAD -> mat == Material.FLINT ? ModItems.FLINT_HOE.get() : ModItems.COPPER_HOE.get();
            case BLADE -> mat == Material.FLINT ? ModItems.FLINT_KNIFE.get() : ModItems.COPPER_KNIFE.get();
            case LONGBLADE, SWORD_SUPPORT -> mat == Material.FLINT ? ModItems.FLINT_SWORD.get() : ModItems.COPPER_SWORD.get();
            case HAMMER_HEAD -> switch (mat)
            {
                case FLINT -> ModItems.FLINT_HAMMER.get();
                case GOLD -> ModItems.GOLDEN_HAMMER.get();
                default -> ModItems.COPPER_HAMMER.get();
            };
            default -> Items.AIR;
        };
    }
}
