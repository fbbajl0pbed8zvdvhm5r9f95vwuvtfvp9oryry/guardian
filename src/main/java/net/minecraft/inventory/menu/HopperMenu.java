package net.minecraft.inventory.menu;

import javax.annotation.Nullable;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.ItemStack;

public class HopperMenu extends InventoryMenu {
    private final Inventory inventory;

    public HopperMenu(PlayerInventory playerInventory, Inventory inventory, PlayerEntity playerEntity) {
        this.inventory = inventory;
        inventory.onOpen(playerEntity);
        int i = 51;

        for (int j = 0; j < inventory.getSize(); j++) {
            this.addSlot(new InventorySlot(inventory, j, 44 + j * 18, 20));
        }

        for (int k = 0; k < 3; k++) {
            for (int l = 0; l < 9; l++) {
                this.addSlot(new InventorySlot(playerInventory, l + k * 9 + 9, 8 + l * 18, k * 18 + i));
            }
        }

        for (int m = 0; m < 9; m++) {
            this.addSlot(new InventorySlot(playerInventory, m, 8 + m * 18, 58 + i));
        }
    }

    @Override
    public boolean isValid(PlayerEntity playerEntity) {
        return this.inventory.isValid(playerEntity);
    }

    @Nullable
    @Override
    public ItemStack quickMoveItem(PlayerEntity playerEntity, int i) {
        ItemStack itemStack = null;
        InventorySlot inventorySlot = this.slots.get(i);
        if (inventorySlot != null && inventorySlot.hasItem()) {
            ItemStack itemStack2 = inventorySlot.getItem();
            itemStack = itemStack2.copy();
            if (i < this.inventory.getSize()) {
                if (!this.moveItem(itemStack2, this.inventory.getSize(), this.slots.size(), true)) {
                    return null;
                }
            } else if (!this.moveItem(itemStack2, 0, this.inventory.getSize(), false)) {
                return null;
            }

            if (itemStack2.size == 0) {
                inventorySlot.setItem(null);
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

