package grgs.primalcraft.inventory;

import grgs.primalcraft.block.GemCutterRecipes;
import grgs.primalcraft.block.entity.GemCutterBlockEntity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** Stonecutter-style: one gem input, recipe list, one result. */
public class GemCutterMenu extends AbstractContainerMenu
{
    private final GemCutterBlockEntity cutter;

    public GemCutterMenu(int id, Inventory playerInventory, GemCutterBlockEntity cutter)
    {
        super(ModMenus.GEM_CUTTER.get(), id);
        this.cutter = cutter;
        checkContainerSize(cutter, GemCutterBlockEntity.SLOT_COUNT);
        cutter.startOpen(playerInventory.player);

        // Match vanilla stonecutter input / result slot positions.
        this.addSlot(new Slot(cutter, GemCutterBlockEntity.SLOT_GEM, 20, 33)
        {
            @Override
            public boolean mayPlace(ItemStack stack)
            {
                return GemCutterRecipes.isGem(stack);
            }
        });
        this.addSlot(new Slot(cutter, GemCutterBlockEntity.SLOT_RESULT, 143, 33)
        {
            @Override
            public boolean mayPlace(ItemStack stack)
            {
                return false;
            }
        });

        for (int row = 0; row < 3; row++)
        {
            for (int col = 0; col < 9; col++)
            {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++)
        {
            this.addSlot(new Slot(playerInventory, col, 8 + col * 18, 142));
        }
    }

    public static GemCutterMenu fromNetwork(int id, Inventory playerInventory, FriendlyByteBuf buf)
    {
        return new GemCutterMenu(id, playerInventory,
                (GemCutterBlockEntity) playerInventory.player.level().getBlockEntity(buf.readBlockPos()));
    }

    public GemCutterBlockEntity getCutter()
    {
        return cutter;
    }

    public List<GemCutterRecipes.Recipe> recipes()
    {
        return cutter.availableRecipes();
    }

    public int selectedIndex()
    {
        return cutter.getSelectedRecipe();
    }

    @Override
    public boolean stillValid(Player player)
    {
        return cutter.stillValid(player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index)
    {
        ItemStack original = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem())
        {
            ItemStack stack = slot.getItem();
            original = stack.copy();
            if (index < GemCutterBlockEntity.SLOT_COUNT)
            {
                if (!this.moveItemStackTo(stack, GemCutterBlockEntity.SLOT_COUNT, this.slots.size(), true))
                {
                    return ItemStack.EMPTY;
                }
            }
            else if (GemCutterRecipes.isGem(stack))
            {
                if (!this.moveItemStackTo(stack, GemCutterBlockEntity.SLOT_GEM,
                        GemCutterBlockEntity.SLOT_GEM + 1, false))
                {
                    return ItemStack.EMPTY;
                }
            }
            else
            {
                return ItemStack.EMPTY;
            }

            if (stack.isEmpty())
            {
                slot.set(ItemStack.EMPTY);
            }
            else
            {
                slot.setChanged();
            }
        }
        return original;
    }

    @Override
    public void removed(Player player)
    {
        super.removed(player);
        this.cutter.stopOpen(player);
    }
}
