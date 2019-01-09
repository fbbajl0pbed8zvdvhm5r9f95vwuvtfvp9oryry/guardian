package net.minecraft.inventory;

import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;

public class DoubleInventory implements Inventory {
    private final Inventory inventory1;
    private final Inventory inventory2;

    public DoubleInventory(Inventory inventory, Inventory inventory2) {
        if (inventory == null) {
            inventory = inventory2;
        }

        if (inventory2 == null) {
            inventory2 = inventory;
        }

        this.inventory1 = inventory;
        this.inventory2 = inventory2;
    }

    @Override
    public int getSize() {
        return this.inventory1.getSize() + this.inventory2.getSize();
    }

    @Override
    public boolean isEmpty() {
        return this.inventory1.isEmpty() && this.inventory2.isEmpty();
    }

    public boolean contains(Inventory inventory) {
        return this.inventory1 == inventory || this.inventory2 == inventory;
    }

    @Override
    public ItemStack getItem(int i) {
        return i >= this.inventory1.getSize() ? this.inventory2.getItem(i - this.inventory1.getSize()) : this.inventory1.getItem(i);
    }

    @Override
    public ItemStack removeItem(int i, int j) {
        return i >= this.inventory1.getSize() ? this.inventory2.removeItem(i - this.inventory1.getSize(), j) : this.inventory1.removeItem(i, j);
    }

    @Override
    public ItemStack removeItemQuietly(int i) {
        return i >= this.inventory1.getSize() ? this.inventory2.removeItemQuietly(i - this.inventory1.getSize()) : this.inventory1.removeItemQuietly(i);
    }

    @Override
    public void setItem(int i, ItemStack itemStack) {
        if (i >= this.inventory1.getSize()) {
            this.inventory2.setItem(i - this.inventory1.getSize(), itemStack);
        } else {
            this.inventory1.setItem(i, itemStack);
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
    public boolean isValid(PlayerEntity playerEntity) {
        return this.inventory1.isValid(playerEntity) && this.inventory2.isValid(playerEntity);
    }

    @Override
    public void onOpen(PlayerEntity playerEntity) {
        this.inventory1.onOpen(playerEntity);
        this.inventory2.onOpen(playerEntity);
    }

    @Override
    public void onClose(PlayerEntity playerEntity) {
        this.inventory1.onClose(playerEntity);
        this.inventory2.onClose(playerEntity);
    }

    @Override
    public boolean isItemAllowed(int i, ItemStack itemStack) {
        return i >= this.inventory1.getSize()
            ? this.inventory2.isItemAllowed(i - this.inventory1.getSize(), itemStack)
            : this.inventory1.isItemAllowed(i, itemStack);
    }

    @Override
    public void clear() {
        this.inventory1.clear();
        this.inventory2.clear();
    }
}

