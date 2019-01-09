package net.minecraft.inventory.menu;

import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.ItemStack;
import net.minecraft.unmapped.C_43668050;

public class DispenserMenu extends InventoryMenu {
    private final Inventory inventory;

    public DispenserMenu(int i, PlayerInventory playerInventory) {
        this(i, playerInventory, new SimpleInventory(9));
    }

    public DispenserMenu(int i, PlayerInventory playerInventory, Inventory inventory) {
        super(i);
        m_81676992(inventory, 9);
        this.inventory = inventory;
        inventory.onOpen(playerInventory.player);

        for (int j = 0; j < 3; j++) {
            for (int k = 0; k < 3; k++) {
                this.addSlot(new InventorySlot(inventory, k + j * 3, 62 + k * 18, 17 + j * 18));
            }
        }

        for (int l = 0; l < 3; l++) {
            for (int m = 0; m < 9; m++) {
                this.addSlot(new InventorySlot(playerInventory, m + l * 9 + 9, 8 + m * 18, 84 + l * 18));
            }
        }

        for (int n = 0; n < 9; n++) {
            this.addSlot(new InventorySlot(playerInventory, n, 8 + n * 18, 142));
        }
    }

    @Override
    public C_43668050<DispenserMenu> m_20734866() {
        return C_43668050.f_18762741;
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
            if (i < 9) {
                if (!this.moveItem(itemStack2, 9, 45, true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItem(itemStack2, 0, 9, false)) {
                return ItemStack.EMPTY;
            }

            if (itemStack2.isEmpty()) {
                inventorySlot.setItem(ItemStack.EMPTY);
            } else {
                inventorySlot.markDirty();
            }

            if (itemStack2.getSize() == itemStack.getSize()) {
                return ItemStack.EMPTY;
            }

            inventorySlot.onItemRemoved(playerEntity, itemStack2);
        }

        return itemStack;
    }

    @Override
    public void close(PlayerEntity playerEntity) {
        super.close(playerEntity);
        this.inventory.onClose(playerEntity);
    }
}

