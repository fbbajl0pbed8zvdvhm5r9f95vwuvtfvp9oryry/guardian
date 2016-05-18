package net.minecraft.inventory.menu;

import javax.annotation.Nullable;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.ItemStack;

public class ChestMenu extends InventoryMenu {
    private final Inventory inventory;
    private final int rows;

    public ChestMenu(Inventory inventory, Inventory inventory2, PlayerEntity playerEntity) {
        this.inventory = inventory2;
        this.rows = inventory2.getSize() / 9;
        inventory2.onOpen(playerEntity);
        int i = (this.rows - 4) * 18;

        for (int j = 0; j < this.rows; j++) {
            for (int k = 0; k < 9; k++) {
                this.addSlot(new InventorySlot(inventory2, k + j * 9, 8 + k * 18, 18 + j * 18));
            }
        }

        for (int l = 0; l < 3; l++) {
            for (int m = 0; m < 9; m++) {
                this.addSlot(new InventorySlot(inventory, m + l * 9 + 9, 8 + m * 18, 103 + l * 18 + i));
            }
        }

        for (int n = 0; n < 9; n++) {
            this.addSlot(new InventorySlot(inventory, n, 8 + n * 18, 161 + i));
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
            if (i < this.rows * 9) {
                if (!this.moveItem(itemStack2, this.rows * 9, this.slots.size(), true)) {
                    return null;
                }
            } else if (!this.moveItem(itemStack2, 0, this.rows * 9, false)) {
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

    public Inventory getChest() {
        return this.inventory;
    }
}

