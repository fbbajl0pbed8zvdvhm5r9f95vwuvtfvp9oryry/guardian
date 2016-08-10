package net.minecraft.inventory.slot;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;

public class InventorySlot {
    private final int id;
    public final Inventory inventory;
    public int index;
    public int x;
    public int y;

    public InventorySlot(Inventory inventory, int i, int j, int k) {
        this.inventory = inventory;
        this.id = i;
        this.x = j;
        this.y = k;
    }

    public void onQuickMoved(ItemStack itemStack, ItemStack itemStack2) {
        if (!itemStack.isEmpty() && !itemStack2.isEmpty()) {
            if (itemStack.getItem() == itemStack2.getItem()) {
                int i = itemStack2.getSize() - itemStack.getSize();
                if (i > 0) {
                    this.onQuickMoved(itemStack, i);
                }
            }
        }
    }

    protected void onQuickMoved(ItemStack itemStack, int i) {
    }

    protected void checkAchievements(ItemStack itemStack) {
    }

    public ItemStack onItemRemoved(PlayerEntity playerEntity, ItemStack itemStack) {
        this.markDirty();
        return itemStack;
    }

    public boolean isItemAllowed(ItemStack itemStack) {
        return true;
    }

    public ItemStack getItem() {
        return this.inventory.getItem(this.id);
    }

    public boolean hasItem() {
        return !this.getItem().isEmpty();
    }

    public void setItem(ItemStack itemStack) {
        this.inventory.setItem(this.id, itemStack);
        this.markDirty();
    }

    public void markDirty() {
        this.inventory.markDirty();
    }

    public int getMaxStackSize() {
        return this.inventory.getMaxStackSize();
    }

    public int getMaxStackSize(ItemStack itemStack) {
        return this.getMaxStackSize();
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public String getTexture() {
        return null;
    }

    public ItemStack removeItem(int i) {
        return this.inventory.removeItem(this.id, i);
    }

    public boolean equals(Inventory inventory, int i) {
        return inventory == this.inventory && i == this.id;
    }

    public boolean canPickUp(PlayerEntity playerEntity) {
        return true;
    }

    @Environment(EnvType.CLIENT)
    public boolean isActive() {
        return true;
    }
}

