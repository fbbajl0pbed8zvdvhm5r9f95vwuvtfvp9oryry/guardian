package net.minecraft.inventory;

import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;

public class DoubleInventory implements Inventory {
    private String name;
    private Inventory inventory1;
    private Inventory inventory2;

    public DoubleInventory(String var1, Inventory var2, Inventory var3) {
        this.name = var1;
        if (var2 == null) {
            var2 = var3;
        }

        if (var3 == null) {
            var3 = var2;
        }

        this.inventory1 = var2;
        this.inventory2 = var3;
    }

    @Override
    public int getSize() {
        return this.inventory1.getSize() + this.inventory2.getSize();
    }

    public boolean contains(Inventory var1) {
        return this.inventory1 == var1 || this.inventory2 == var1;
    }

    @Override
    public String getInventoryName() {
        if (this.inventory1.hasCustomName()) {
            return this.inventory1.getInventoryName();
        } else {
            return this.inventory2.hasCustomName() ? this.inventory2.getInventoryName() : this.name;
        }
    }

    @Override
    public boolean hasCustomName() {
        return this.inventory1.hasCustomName() || this.inventory2.hasCustomName();
    }

    @Override
    public ItemStack getItem(int var1) {
        return var1 >= this.inventory1.getSize() ? this.inventory2.getItem(var1 - this.inventory1.getSize()) : this.inventory1.getItem(var1);
    }

    @Override
    public ItemStack removeItem(int var1, int var2) {
        return var1 >= this.inventory1.getSize() ? this.inventory2.removeItem(var1 - this.inventory1.getSize(), var2) : this.inventory1.removeItem(var1, var2);
    }

    @Override
    public ItemStack removeItemQuietly(int var1) {
        return var1 >= this.inventory1.getSize()
            ? this.inventory2.removeItemQuietly(var1 - this.inventory1.getSize())
            : this.inventory1.removeItemQuietly(var1);
    }

    @Override
    public void setItem(int var1, ItemStack var2) {
        if (var1 >= this.inventory1.getSize()) {
            this.inventory2.setItem(var1 - this.inventory1.getSize(), var2);
        } else {
            this.inventory1.setItem(var1, var2);
        }
    }

    @Override
    public int getMaxStackSize() {
        return this.inventory1.getMaxStackSize();
    }

    @Override
    public void markDirty() {
        this.inventory1.markDirty();
        this.inventory2.markDirty();
    }

    @Override
    public boolean isValid(PlayerEntity var1) {
        return this.inventory1.isValid(var1) && this.inventory2.isValid(var1);
    }

    @Override
    public void onOpen() {
        this.inventory1.onOpen();
        this.inventory2.onOpen();
    }

    @Override
    public void onClose() {
        this.inventory1.onClose();
        this.inventory2.onClose();
    }

    @Override
    public boolean isItemAllowed(int var1, ItemStack var2) {
        return true;
    }
}

