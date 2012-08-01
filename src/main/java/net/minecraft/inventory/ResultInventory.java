package net.minecraft.inventory;

import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.item.ItemStack;

public class ResultInventory implements Inventory {
    private ItemStack[] items = new ItemStack[1];

    @Override
    public int getSize() {
        return 1;
    }

    @Override
    public ItemStack getItem(int var1) {
        return this.items[var1];
    }

    @Override
    public String getInventoryName() {
        return "Result";
    }

    @Override
    public ItemStack removeItem(int var1, int var2) {
        if (this.items[var1] != null) {
            ItemStack var3 = this.items[var1];
            this.items[var1] = null;
            return var3;
        } else {
            return null;
        }
    }

    @Override
    public ItemStack removeItemQuietly(int var1) {
        if (this.items[var1] != null) {
            ItemStack var2 = this.items[var1];
            this.items[var1] = null;
            return var2;
        } else {
            return null;
        }
    }

    @Override
    public void setItem(int var1, ItemStack var2) {
        this.items[var1] = var2;
    }

    @Override
    public int getMaxStackSize() {
        return 64;
    }

    @Override
    public void markDirty() {
    }

    @Override
    public boolean isValid(PlayerEntity var1) {
        return true;
    }

    @Override
    public void onOpen() {
    }

    @Override
    public void onClose() {
    }
}

