package net.minecraft.inventory.menu;

import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.ItemStack;
import net.minecraft.unmapped.C_43668050;

public class HopperMenu extends InventoryMenu {
    private final Inventory inventory;

    public HopperMenu(int i, PlayerInventory playerInventory) {
        this(i, playerInventory, new SimpleInventory(5));
    }

    public HopperMenu(int i, PlayerInventory playerInventory, Inventory inventory) {
        super(i);
        this.inventory = inventory;
        m_81676992(inventory, 5);
        inventory.onOpen(playerInventory.player);
        int j = 51;

        for (int k = 0; k < 5; k++) {
            this.addSlot(new InventorySlot(inventory, k, 44 + k * 18, 20));
        }

        for (int l = 0; l < 3; l++) {
            for (int m = 0; m < 9; m++) {
                this.addSlot(new InventorySlot(playerInventory, m + l * 9 + 9, 8 + m * 18, l * 18 + 51));
            }
        }

        for (int n = 0; n < 9; n++) {
            this.addSlot(new InventorySlot(playerInventory, n, 8 + n * 18, 109));
        }
    }

    @Override
    public C_43668050<HopperMenu> m_20734866() {
        return C_43668050.f_12105748;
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

