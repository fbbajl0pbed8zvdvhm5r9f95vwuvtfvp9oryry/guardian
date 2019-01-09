package net.minecraft.inventory.menu;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.ItemStack;
import net.minecraft.unmapped.C_43668050;

public abstract class ChestMenu<T extends ChestMenu<T>> extends InventoryMenu {
    private final Inventory inventory;
    private final int rows;

    public ChestMenu(int i, PlayerInventory playerInventory, int j) {
        this(i, playerInventory, new SimpleInventory(9 * j), j);
    }

    public ChestMenu(int i, PlayerInventory playerInventory, Inventory inventory, int j) {
        super(i);
        m_81676992(inventory, j * 9);
        this.inventory = inventory;
        this.rows = j;
        inventory.onOpen(playerInventory.player);
        int k = (this.rows - 4) * 18;

        for (int l = 0; l < this.rows; l++) {
            for (int m = 0; m < 9; m++) {
                this.addSlot(new InventorySlot(inventory, m + l * 9, 8 + m * 18, 18 + l * 18));
            }
        }

        for (int n = 0; n < 3; n++) {
            for (int o = 0; o < 9; o++) {
                this.addSlot(new InventorySlot(playerInventory, o + n * 9 + 9, 8 + o * 18, 103 + n * 18 + k));
            }
        }

        for (int p = 0; p < 9; p++) {
            this.addSlot(new InventorySlot(playerInventory, p, 8 + p * 18, 161 + k));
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
            if (i < this.rows * 9) {
                if (!this.moveItem(itemStack2, this.rows * 9, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItem(itemStack2, 0, this.rows * 9, false)) {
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

    public Inventory getChest() {
        return this.inventory;
    }

    @Environment(EnvType.CLIENT)
    public int m_28228264() {
        return this.rows;
    }

    public static class C_25569353 extends ChestMenu<ChestMenu.C_25569353> {
        public C_25569353(int i, PlayerInventory playerInventory) {
            super(i, playerInventory, 6);
        }

        public C_25569353(int i, PlayerInventory playerInventory, Inventory inventory) {
            super(i, playerInventory, inventory, 6);
        }

        @Override
        public C_43668050<ChestMenu.C_25569353> m_20734866() {
            return C_43668050.f_72526479;
        }
    }

    public static class C_57900379 extends ChestMenu<ChestMenu.C_57900379> {
        public C_57900379(int i, PlayerInventory playerInventory) {
            super(i, playerInventory, 3);
        }

        public C_57900379(int i, PlayerInventory playerInventory, Inventory inventory) {
            super(i, playerInventory, inventory, 3);
        }

        @Override
        public C_43668050<ChestMenu.C_57900379> m_20734866() {
            return C_43668050.f_91508518;
        }
    }
}

