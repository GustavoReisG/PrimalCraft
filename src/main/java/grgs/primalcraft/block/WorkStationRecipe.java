package grgs.primalcraft.block;

import grgs.primalcraft.item.WorkStationBlockItem;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

/**
 * 3 smooth stone slabs + 4 identical logs (any mod) → work station of that wood.
 */
public class WorkStationRecipe extends CustomRecipe
{
    public static final SimpleCraftingRecipeSerializer<WorkStationRecipe> SERIALIZER =
            new SimpleCraftingRecipeSerializer<>(WorkStationRecipe::new);

    public WorkStationRecipe(ResourceLocation id, CraftingBookCategory category)
    {
        super(id, category);
    }

    @Override
    public boolean matches(CraftingContainer container, Level level)
    {
        return findLog(container) != null;
    }

    @Override
    public ItemStack assemble(CraftingContainer container, RegistryAccess access)
    {
        Block log = findLog(container);
        return log == null ? ItemStack.EMPTY : WorkStationBlockItem.create(log);
    }

    @Override
    public boolean canCraftInDimensions(int width, int height)
    {
        return width * height >= 7;
    }

    @Override
    public RecipeSerializer<?> getSerializer()
    {
        return SERIALIZER;
    }

    /** @return the log block if recipe matches, else null */
    private static Block findLog(CraftingContainer container)
    {
        int slabs = 0;
        int logs = 0;
        Block logType = null;
        for (int i = 0; i < container.getContainerSize(); i++)
        {
            ItemStack stack = container.getItem(i);
            if (stack.isEmpty())
            {
                continue;
            }
            if (stack.is(Items.SMOOTH_STONE_SLAB))
            {
                slabs++;
                continue;
            }
            Block block = Block.byItem(stack.getItem());
            if (!WorkStationLogs.isLog(block))
            {
                return null;
            }
            if (logType == null)
            {
                logType = block;
            }
            else if (logType != block)
            {
                return null;
            }
            logs++;
        }
        return slabs == 3 && logs == 4 ? logType : null;
    }
}
