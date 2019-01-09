package net.minecraft.inventory.menu;

import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.inventory.slot.ShulkerBoxSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.unmapped.C_43668050;

public class ShulkerBoxMenu extends InventoryMenu {
    private final Inventory inventory;

    public ShulkerBoxMenu(int i, PlayerInventory playerInventory) {
        this(i, playerInventory, new SimpleInventory(27));
    }

    public ShulkerBoxMenu(int i, PlayerInventory playerInventory, Inventory inventory) {
        super(i);
        m_81676992(inventory, 27);
        this.inventory = inventory;
        inventory.onOpen(playerInventory.player);
        int j = 3;
        int k = 9;

        for (int l = 0; l < 3; l++) {
            for (int m = 0; m < 9; m++) {
                this.addSlot(new ShulkerBoxSlot(inventory, m + l * 9, 8 + m * 18, 18 + l * 18));
            }
        }

        for (int n = 0; n < 3; n++) {
            for (int o = 0; o < 9; o++) {
                this.addSlot(new InventorySlot(playerInventory, o + n * 9 + 9, 8 + o * 18, 84 + n * 18));
            }
        }

        for (int p = 0; p < 9; p++) {
            this.addSlot(new InventorySlot(playerInventory, p, 8 + p * 18, 142));
        }
    }

    @Override
    public C_43668050<ShulkerBoxMenu> m_20734866() {
        return C_43668050.f_66655799;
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

