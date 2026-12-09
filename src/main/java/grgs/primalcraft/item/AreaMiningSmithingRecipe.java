package grgs.primalcraft.item;

import com.google.gson.JsonObject;
import grgs.primalcraft.block.ModRecipes;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.level.Level;

/**
 * Template + tool + matching netherite part → area upgrade.
 * Pickaxe/shovel/axe/hoe heads; shears→blade; sword→longblade.
 */
public final class AreaMiningSmithingRecipe implements SmithingRecipe
{
    private final ResourceLocation id;

    public AreaMiningSmithingRecipe(ResourceLocation id)
    {
        this.id = id;
    }

    @Override
    public boolean matches(Container container, Level level)
    {
        ItemStack template = container.getItem(0);
        ItemStack tool = container.getItem(1);
        ItemStack addition = container.getItem(2);
        return isTemplate(template)
                && AreaMining.isUpgradeableTool(tool)
                && !AreaMining.hasUpgrade(tool)
                && matchesPart(tool, addition);
    }

    @Override
    public ItemStack assemble(Container container, RegistryAccess access)
    {
        return AreaMining.apply(container.getItem(1));
    }

    @Override
    public ItemStack getResultItem(RegistryAccess access)
    {
        return ItemStack.EMPTY;
    }

    @Override
    public ResourceLocation getId()
    {
        return id;
    }

    @Override
    public RecipeSerializer<?> getSerializer()
    {
        return ModRecipes.AREA_MINING_SMITHING.get();
    }

    @Override
    public boolean isTemplateIngredient(ItemStack stack)
    {
        return isTemplate(stack);
    }

    @Override
    public boolean isBaseIngredient(ItemStack stack)
    {
        return AreaMining.isUpgradeableTool(stack) && !AreaMining.hasUpgrade(stack);
    }

    @Override
    public boolean isAdditionIngredient(ItemStack stack)
    {
        return isNetheriteUpgradePart(stack);
    }

    private static boolean isTemplate(ItemStack stack)
    {
        return !stack.isEmpty() && stack.is(ModItems.AREA_MINING_SMITHING_TEMPLATE.get());
    }

    static boolean matchesPart(ItemStack tool, ItemStack addition)
    {
        if (addition.isEmpty() || tool.isEmpty())
        {
            return false;
        }
        Item item = tool.getItem();
        if (item instanceof PickaxeItem && !(item instanceof HammerItem))
        {
            return addition.is(ModItems.NETHERITE_PICKAXE_HEAD.get());
        }
        if (item instanceof ShovelItem)
        {
            return addition.is(ModItems.NETHERITE_SHOVEL_HEAD.get());
        }
        if (item instanceof AxeItem)
        {
            return addition.is(ModItems.NETHERITE_AXE_HEAD.get());
        }
        if (item instanceof HoeItem)
        {
            return addition.is(ModItems.NETHERITE_HOE_HEAD.get());
        }
        if (item instanceof ShearsItem)
        {
            return addition.is(ModItems.NETHERITE_BLADE.get());
        }
        if (item instanceof SwordItem && !(item instanceof KnifeItem))
        {
            return addition.is(ModItems.NETHERITE_LONGBLADE.get());
        }
        return false;
    }

    private static boolean isNetheriteUpgradePart(ItemStack stack)
    {
        if (stack.isEmpty())
        {
            return false;
        }
        return stack.is(ModItems.NETHERITE_PICKAXE_HEAD.get())
                || stack.is(ModItems.NETHERITE_SHOVEL_HEAD.get())
                || stack.is(ModItems.NETHERITE_AXE_HEAD.get())
                || stack.is(ModItems.NETHERITE_HOE_HEAD.get())
                || stack.is(ModItems.NETHERITE_BLADE.get())
                || stack.is(ModItems.NETHERITE_LONGBLADE.get());
    }

    public static final class Serializer implements RecipeSerializer<AreaMiningSmithingRecipe>
    {
        @Override
        public AreaMiningSmithingRecipe fromJson(ResourceLocation id, JsonObject json)
        {
            return new AreaMiningSmithingRecipe(id);
        }

        @Override
        public AreaMiningSmithingRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf)
        {
            return new AreaMiningSmithingRecipe(id);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buf, AreaMiningSmithingRecipe recipe)
        {
        }
    }
}
