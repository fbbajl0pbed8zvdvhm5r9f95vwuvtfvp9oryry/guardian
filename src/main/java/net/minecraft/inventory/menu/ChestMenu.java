package net.minecraft.inventory.menu;

import net.minecraft.entity.mob.player.PlayerEntity;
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
    public ItemStack quickMoveItem(int var1) {
        ItemStack var2 = null;
        InventorySlot var3 = (InventorySlot)this.slots.get(var1);
        if (var3 != null && var3.hasItem()) {
            ItemStack var4 = var3.getItem();
            var2 = var4.copy();
            if (var1 < this.rows * 9) {
                if (!this.moveItem(var4, this.rows * 9, this.slots.size(), true)) {
                    return null;
                }
            } else if (!this.moveItem(var4, 0, this.rows * 9, false)) {
                return null;
            }

            if (var4.size == 0) {
                var3.setItem(null);
            } else {
                var3.markDirty();
            }
        }

        return var2;
    }

    @Override
    public void close(PlayerEntity var1) {
        super.close(var1);
        this.inventory.onClose();
    }
}

