package net.minecraft.inventory.menu;

import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.ItemStack;

public class HopperMenu extends InventoryMenu {
    private final Inventory inventory;

    public HopperMenu(PlayerInventory var1, Inventory var2, PlayerEntity var3) {
        this.inventory = var2;
        var2.onOpen(var3);
        byte var4 = 51;

        for (int var5 = 0; var5 < var2.getSize(); var5++) {
            this.addSlot(new InventorySlot(var2, var5, 44 + var5 * 18, 20));
        }

        for (int var7 = 0; var7 < 3; var7++) {
            for (int var6 = 0; var6 < 9; var6++) {
                this.addSlot(new InventorySlot(var1, var6 + var7 * 9 + 9, 8 + var6 * 18, var7 * 18 + var4));
            }
        }

        for (int var8 = 0; var8 < 9; var8++) {
            this.addSlot(new InventorySlot(var1, var8, 8 + var8 * 18, 58 + var4));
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
            if (var2 < this.inventory.getSize()) {
                if (!this.moveItem(var5, this.inventory.getSize(), this.slots.size(), true)) {
                    return null;
                }
            } else if (!this.moveItem(var5, 0, this.inventory.getSize(), false)) {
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
        this.inventory.onClose(var1);
    }
}

