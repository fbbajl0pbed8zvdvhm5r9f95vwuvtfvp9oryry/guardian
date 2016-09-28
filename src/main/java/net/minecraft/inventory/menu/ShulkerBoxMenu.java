package net.minecraft.inventory.menu;

import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.inventory.slot.ShulkerBoxSlot;
import net.minecraft.item.ItemStack;

public class ShulkerBoxMenu extends InventoryMenu {
    private final Inventory inventory;

    public ShulkerBoxMenu(PlayerInventory playerInventory, Inventory inventory, PlayerEntity playerEntity) {
        this.inventory = inventory;
        inventory.onOpen(playerEntity);
        int i = 3;
        int j = 9;

        for (int k = 0; k < 3; k++) {
            for (int l = 0; l < 9; l++) {
                this.addSlot(new ShulkerBoxSlot(inventory, l + k * 9, 8 + l * 18, (k + 1) * 18));
            }
        }

        for (int m = 0; m < 3; m++) {
            for (int n = 0; n < 9; n++) {
                this.addSlot(new InventorySlot(playerInventory, n + m * 9 + 9, 8 + n * 18, 84 + m * 18));
            }
        }

        for (int o = 0; o < 9; o++) {
            this.addSlot(new InventorySlot(playerInventory, o, 8 + o * 18, 142));
        }
    }

    @Override
    public boolean isValid(PlayerEntity playerEntity) {
        return this.inventory.isValid(playerEntity);
    }

    @Override
    public ItemStack quickMoveItem(PlayerEntity playerEntity, int i) {
        ItemStack itemStack = ItemStack.EMPTY;
        InventorySlot inventorySlot = this.slots.get(i);
        if (inventorySlot != null && inventorySlot.hasItem()) {
            ItemStack itemStack2 = inventorySlot.getItem();
            itemStack = itemStack2.copy();
            if (i < this.inventory.getSize()) {
                if (!this.moveItem(itemStack2, this.inventory.getSize(), this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItem(itemStack2, 0, this.inventory.getSize(), false)) {
                return ItemStack.EMPTY;
            }

            if (itemStack2.isEmpty()) {
                inventorySlot.setItem(ItemStack.EMPTY);
            } else {
                inventorySlot.markDirty();
            }
        }

        return itemStack;
    }

    @Override
    public void close(PlayerEntity playerEntity) {
        super.close(playerEntity);
        this.inventory.onClose(playerEntity);
    }
}

