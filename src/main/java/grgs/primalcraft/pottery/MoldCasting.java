package grgs.primalcraft.pottery;

import grgs.primalcraft.PrimalCraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Optional;

/** Resolves a cast tool-part from molten metal + mold type. */
public final class MoldCasting
{
    private MoldCasting()
    {
    }

    public static Optional<ItemStack> partFor(JarMetal metal, ClayMoldType type)
    {
        if (metal == null || type == null)
        {
            return Optional.empty();
        }
        String path = metal.partPrefix() + "_" + type.partSuffix();
        Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(PrimalCraft.MODID, path));
        if (item == null)
        {
            return Optional.empty();
        }
        return Optional.of(new ItemStack(item));
    }
}
