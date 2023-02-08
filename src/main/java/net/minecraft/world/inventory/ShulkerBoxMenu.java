package net.minecraft.world.inventory;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class ShulkerBoxMenu extends AbstractContainerMenu {
    private static final int CONTAINER_SIZE = 27;
    private final Container container;

    public ShulkerBoxMenu(int i, Inventory inventory) {
        this(i, inventory, new SimpleContainer(27));
    }

    public ShulkerBoxMenu(int i, Inventory inventory, Container container) {
        super(MenuType.SHULKER_BOX, i);
        checkContainerSize(container, 27);
        this.container = container;
        container.startOpen(inventory.player);
        int j = true;
        int k = true;

        int p;
        int o;
        for(p = 0; p < 3; ++p) {
            for(o = 0; o < 9; ++o) {
                this.addSlot(new ShulkerBoxSlot(container, o + p * 9, 8 + o * 18, 18 + p * 18));
            }
        }

        for(p = 0; p < 3; ++p) {
            for(o = 0; o < 9; ++o) {
                this.addSlot(new Slot(inventory, o + p * 9 + 9, 8 + o * 18, 84 + p * 18));
            }
        }

        for(p = 0; p < 9; ++p) {
            this.addSlot(new Slot(inventory, p, 8 + p * 18, 142));
        }

    }

    public boolean stillValid(Player player) {
        return this.container.stillValid(player);
    }

    public ItemStack quickMoveStack(Player player, int i) {
        ItemStack itemStack = ItemStack.EMPTY;
        Slot slot = (Slot)this.slots.get(i);
        if (slot != null && slot.hasItem()) {
            ItemStack itemStack2 = slot.getItem();
            itemStack = itemStack2.copy();
            if (i < this.container.getContainerSize()) {
                if (!this.moveItemStackTo(itemStack2, this.container.getContainerSize(), this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(itemStack2, 0, this.container.getContainerSize(), false)) {
                return ItemStack.EMPTY;
            }

            if (itemStack2.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }

        return itemStack;
    }

    public void removed(Player player) {
        super.removed(player);
        this.container.stopOpen(player);
    }
}

