package grgs.primalcraft.block;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;

/** Coal, charcoal, coal block, and charcoal block. */
public final class SmelterFuel
{
    private SmelterFuel()
    {
    }

    public static boolean isAccepted(ItemStack stack)
    {
        if (stack.isEmpty())
        {
            return false;
        }
        if (stack.is(Items.COAL) || stack.is(Items.CHARCOAL) || stack.is(Items.COAL_BLOCK))
        {
            return true;
        }
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(stack.getItem());
        return id != null && id.getPath().equals("charcoal_block");
    }

    /** Vanilla furnace times: coal and charcoal 1600 ticks, blocks 16000. */
    public static int burnTicks(ItemStack stack)
    {
        if (!isAccepted(stack))
        {
            return 0;
        }
        if (stack.is(Items.COAL_BLOCK) || isCharcoalBlock(stack))
        {
            return 16000;
        }
        return 1600;
    }

    private static boolean isCharcoalBlock(ItemStack stack)
    {
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(stack.getItem());
        return id != null && id.getPath().equals("charcoal_block");
    }
}
