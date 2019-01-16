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

public abstract class ChestMenu extends InventoryMenu {
    private final Inventory f_98809689;
    private final int f_00986362;

    public ChestMenu(C_43668050<?> c_43668050, int i, PlayerInventory playerInventory, int j) {
        this(c_43668050, i, playerInventory, new SimpleInventory(9 * j), j);
    }

    public ChestMenu(C_43668050<?> c_43668050, int i, PlayerInventory playerInventory, Inventory inventory, int j) {
        super(c_43668050, i);
        m_81676992(inventory, j * 9);
        this.f_98809689 = inventory;
        this.f_00986362 = j;
        inventory.onOpen(playerInventory.player);
        int k = (this.f_00986362 - 4) * 18;

        for (int l = 0; l < this.f_00986362; l++) {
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
        return this.f_98809689.isValid(playerEntity);
    }

    @Override
    public ItemStack quickMoveItem(PlayerEntity playerEntity, int i) {
        ItemStack itemStack = ItemStack.EMPTY;
        InventorySlot inventorySlot = this.slots.get(i);
        if (inventorySlot != null && inventorySlot.hasItem()) {
            ItemStack itemStack2 = inventorySlot.getItem();
            itemStack = itemStack2.copy();
            if (i < this.f_00986362 * 9) {
                if (!this.moveItem(itemStack2, this.f_00986362 * 9, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItem(itemStack2, 0, this.f_00986362 * 9, false)) {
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
        this.f_98809689.onClose(playerEntity);
    }

    public Inventory getChest() {
        return this.f_98809689;
    }

    @Environment(EnvType.CLIENT)
    public int m_28228264() {
        return this.f_00986362;
    }

    public static class C_25569353 extends ChestMenu {
        public C_25569353(int i, PlayerInventory playerInventory) {
            super(C_43668050.f_72526479, i, playerInventory, 6);
        }

        public C_25569353(int i, PlayerInventory playerInventory, Inventory inventory) {
            super(C_43668050.f_72526479, i, playerInventory, inventory, 6);
        }
    }

    public static class C_57900379 extends ChestMenu {
        public C_57900379(int i, PlayerInventory playerInventory) {
            super(C_43668050.f_91508518, i, playerInventory, 3);
        }

        public C_57900379(int i, PlayerInventory playerInventory, Inventory inventory) {
            super(C_43668050.f_91508518, i, playerInventory, inventory, 3);
        }
    }
}

