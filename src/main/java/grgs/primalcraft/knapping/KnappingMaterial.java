package grgs.primalcraft.knapping;

import grgs.primalcraft.PrimalCraft;
import grgs.primalcraft.item.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Locale;
import java.util.Optional;

/** Which plate is being knapped on the IWS. */
public enum KnappingMaterial
{
    FLINT,
    OBSIDIAN;

    public ItemStack plateItem(PixelGrid pixels)
    {
        if (this == OBSIDIAN)
        {
            return grgs.primalcraft.item.ObsidianShardItem.withPixels(pixels);
        }
        ItemStack stack = new ItemStack(ModItems.FLINT_PLATE.get());
        net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
        tag.put(PixelGrid.TAG_PIXELS, pixels.save());
        net.minecraft.world.item.BlockItem.setBlockEntityData(stack,
                grgs.primalcraft.block.entity.ModBlockEntities.FLINT_PLATE.get(), tag);
        return stack;
    }

    /**
     * Remaps a flint knapping result to this material
     * ({@code flint_pickaxe_head} → {@code obsidian_pickaxe_head}).
     */
    public Optional<ItemStack> remapResult(ItemStack flintResult)
    {
        if (flintResult.isEmpty() || this == FLINT)
        {
            return Optional.of(flintResult);
        }
        ResourceLocation key = ForgeRegistries.ITEMS.getKey(flintResult.getItem());
        if (key == null || !key.getPath().startsWith("flint_"))
        {
            return Optional.empty();
        }
        String path = "obsidian_" + key.getPath().substring("flint_".length());
        Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(PrimalCraft.MODID, path));
        if (item == null)
        {
            return Optional.empty();
        }
        return Optional.of(new ItemStack(item));
    }

    public static KnappingMaterial byId(String id)
    {
        if (id == null || id.isEmpty())
        {
            return FLINT;
        }
        try
        {
            return valueOf(id.toUpperCase(Locale.ROOT));
        }
        catch (IllegalArgumentException e)
        {
            return FLINT;
        }
    }
}
