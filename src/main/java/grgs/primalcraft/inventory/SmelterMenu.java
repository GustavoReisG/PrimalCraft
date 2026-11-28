package grgs.primalcraft.inventory;

import grgs.primalcraft.block.SmelterFuel;
import grgs.primalcraft.block.entity.SmelterBlockEntity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Hopper layout: five fuel slots, then the player inventory. */
public class SmelterMenu extends AbstractContainerMenu
{
    private final Container smelter;

    public SmelterMenu(int id, Inventory playerInventory, Container smelter)
    {
        super(ModMenus.SMELTER.get(), id);
        this.smelter = smelter;
        checkContainerSize(smelter, SmelterBlockEntity.SLOT_COUNT);
        smelter.startOpen(playerInventory.player);

        for (int i = 0; i < SmelterBlockEntity.SLOT_COUNT; i++)
        {
            this.addSlot(new Slot(smelter, i, 44 + i * 18, 20)
            {
                @Override
                public boolean mayPlace(ItemStack stack)
                {
                    return SmelterFuel.isAccepted(stack);
                }
            });
        }

        for (int row = 0; row < 3; row++)
        {
            for (int col = 0; col < 9; col++)
            {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, row * 18 + 51));
            }
        }
        for (int col = 0; col < 9; col++)
        {
            this.addSlot(new Slot(playerInventory, col, 8 + col * 18, 109));
        }
    }

    public static SmelterMenu fromNetwork(int id, Inventory playerInventory, FriendlyByteBuf buf)
    {
        return new SmelterMenu(id, playerInventory,
                (Container) playerInventory.player.level().getBlockEntity(buf.readBlockPos()));
    }

    @Override
    public boolean stillValid(Player player)
    {
        return this.smelter.stillValid(player);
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
            if (index < SmelterBlockEntity.SLOT_COUNT)
            {
                if (!this.moveItemStackTo(stack, SmelterBlockEntity.SLOT_COUNT, this.slots.size(), true))
                {
                    return ItemStack.EMPTY;
                }
            }
            else if (!this.moveItemStackTo(stack, 0, SmelterBlockEntity.SLOT_COUNT, false))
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
        this.smelter.stopOpen(player);
    }
}
