package net.minecraft.inventory.menu;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.ItemStack;
import net.minecraft.unmapped.C_1533903;

public class ChestMenu extends InventoryMenu {
    private final Inventory f_1127305;
    private final int f_9972523;

    private ChestMenu(C_1533903<?> c_1533903, int i, PlayerInventory playerInventory, int j) {
        this(c_1533903, i, playerInventory, new SimpleInventory(9 * j), j);
    }

    public static ChestMenu m_5090616(int i, PlayerInventory playerInventory) {
        return new ChestMenu(C_1533903.f_9105100, i, playerInventory, 1);
    }

    public static ChestMenu m_8387680(int i, PlayerInventory playerInventory) {
        return new ChestMenu(C_1533903.f_6560232, i, playerInventory, 2);
    }

    public static ChestMenu m_3192124(int i, PlayerInventory playerInventory) {
        return new ChestMenu(C_1533903.f_9971792, i, playerInventory, 3);
    }

    public static ChestMenu m_2958477(int i, PlayerInventory playerInventory) {
        return new ChestMenu(C_1533903.f_4177482, i, playerInventory, 4);
    }

    public static ChestMenu m_8499286(int i, PlayerInventory playerInventory) {
        return new ChestMenu(C_1533903.f_5041386, i, playerInventory, 5);
    }

    public static ChestMenu m_5058694(int i, PlayerInventory playerInventory) {
        return new ChestMenu(C_1533903.f_4307313, i, playerInventory, 6);
    }

    public static ChestMenu m_5775406(int i, PlayerInventory playerInventory, Inventory inventory) {
        return new ChestMenu(C_1533903.f_9971792, i, playerInventory, inventory, 3);
    }

    public static ChestMenu m_5433857(int i, PlayerInventory playerInventory, Inventory inventory) {
        return new ChestMenu(C_1533903.f_4307313, i, playerInventory, inventory, 6);
    }

    public ChestMenu(C_1533903<?> c_1533903, int i, PlayerInventory playerInventory, Inventory inventory, int j) {
        super(c_1533903, i);
        m_0878875(inventory, j * 9);
        this.f_1127305 = inventory;
        this.f_9972523 = j;
        inventory.onOpen(playerInventory.player);
        int k = (this.f_9972523 - 4) * 18;

        for (int l = 0; l < this.f_9972523; l++) {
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
        return this.f_1127305.isValid(playerEntity);
    }

    @Override
    public ItemStack quickMoveItem(PlayerEntity playerEntity, int i) {
        ItemStack itemStack = ItemStack.EMPTY;
        InventorySlot inventorySlot = this.slots.get(i);
        if (inventorySlot != null && inventorySlot.hasItem()) {
            ItemStack itemStack2 = inventorySlot.getItem();
            itemStack = itemStack2.copy();
            if (i < this.f_9972523 * 9) {
                if (!this.moveItem(itemStack2, this.f_9972523 * 9, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItem(itemStack2, 0, this.f_9972523 * 9, false)) {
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
        this.f_1127305.onClose(playerEntity);
    }

    public Inventory getChest() {
        return this.f_1127305;
    }

    @Environment(EnvType.CLIENT)
    public int m_9097764() {
        return this.f_9972523;
    }
}

