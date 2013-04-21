package net.minecraft.inventory.menu;

import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.ItemStack;

public class ChestMenu extends InventoryMenu {
    private Inventory inventory;
    private int rows;

    public ChestMenu(Inventory var1, Inventory var2) {
        this.inventory = var2;
        this.rows = var2.getSize() / 9;
        var2.onOpen();
        int var3 = (this.rows - 4) * 18;

        for (int var4 = 0; var4 < this.rows; var4++) {
            for (int var5 = 0; var5 < 9; var5++) {
                this.addSlot(new InventorySlot(var2, var5 + var4 * 9, 8 + var5 * 18, 18 + var4 * 18));
            }
        }

        for (int var6 = 0; var6 < 3; var6++) {
            for (int var8 = 0; var8 < 9; var8++) {
                this.addSlot(new InventorySlot(var1, var8 + var6 * 9 + 9, 8 + var8 * 18, 103 + var6 * 18 + var3));
            }
        }

        for (int var7 = 0; var7 < 9; var7++) {
            this.addSlot(new InventorySlot(var1, var7, 8 + var7 * 18, 161 + var3));
        }
    }

    @Override
    public boolean isValid(PlayerEntity var1) {
        return this.inventory.isValid(var1);
    }

    @Override
    public ItemStack quickMoveItem(PlayerEntity var1, int var2) {
        ItemStack var3 = null;
        InventorySlot var4 = (InventorySlot)this.slots.get(var2);
        if (var4 != null && var4.hasItem()) {
            ItemStack var5 = var4.getItem();
            var3 = var5.copy();
            if (var2 < this.rows * 9) {
                if (!this.moveItem(var5, this.rows * 9, this.slots.size(), true)) {
                    return null;
                }
            } else if (!this.moveItem(var5, 0, this.rows * 9, false)) {
                return null;
            }

            if (var5.size == 0) {
                var4.setItem(null);
            } else {
                var4.markDirty();
            }
        }

        return var3;
    }

    @Override
    public void close(PlayerEntity var1) {
        super.close(var1);
        this.inventory.onClose();
    }

    public Inventory getChest() {
        return this.inventory;
    }
}

