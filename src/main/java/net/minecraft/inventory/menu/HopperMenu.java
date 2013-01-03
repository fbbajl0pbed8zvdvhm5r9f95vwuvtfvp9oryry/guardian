package net.minecraft.inventory.menu;

import net.minecraft.block.entity.HopperBlockEntity;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.entity.mob.player.PlayerInventory;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.ItemStack;

public class HopperMenu extends InventoryMenu {
    private final HopperBlockEntity inventory;

    public HopperMenu(PlayerInventory var1, HopperBlockEntity var2) {
        this.inventory = var2;
        var2.onOpen();
        byte var3 = 51;

        for (int var4 = 0; var4 < var2.getSize(); var4++) {
            this.addSlot(new InventorySlot(var2, var4, 44 + var4 * 18, 20));
        }

        for (int var6 = 0; var6 < 3; var6++) {
            for (int var5 = 0; var5 < 9; var5++) {
                this.addSlot(new InventorySlot(var1, var5 + var6 * 9 + 9, 8 + var5 * 18, var6 * 18 + var3));
            }
        }

        for (int var7 = 0; var7 < 9; var7++) {
            this.addSlot(new InventorySlot(var1, var7, 8 + var7 * 18, 58 + var3));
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
        this.inventory.onClose();
    }
}

