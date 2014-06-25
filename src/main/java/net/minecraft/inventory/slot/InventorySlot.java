package net.minecraft.inventory.slot;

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

    public InventorySlot(Inventory var1, int var2, int var3, int var4) {
        this.inventory = var1;
        this.id = var2;
        this.x = var3;
        this.y = var4;
    }

    public void onQuickMoved(ItemStack var1, ItemStack var2) {
        if (var1 != null && var2 != null) {
            if (var1.getItem() == var2.getItem()) {
                int var3 = var2.size - var1.size;
                if (var3 > 0) {
                    this.onQuickMoved(var1, var3);
                }
            }
        }
    }

    protected void onQuickMoved(ItemStack var1, int var2) {
    }

    protected void checkAchievements(ItemStack var1) {
    }

    public void onItemRemoved(PlayerEntity var1, ItemStack var2) {
        this.markDirty();
    }

    public boolean isItemAllowed(ItemStack var1) {
        return true;
    }

    public ItemStack getItem() {
        return this.inventory.getItem(this.id);
    }

    public boolean hasItem() {
        return this.getItem() != null;
    }

    public void setItem(ItemStack var1) {
        this.inventory.setItem(this.id, var1);
        this.markDirty();
    }

    public void markDirty() {
        this.inventory.markDirty();
    }

    public int getMaxStackSize() {
        return this.inventory.getMaxStackSize();
    }

    public int getMaxStackSize(ItemStack var1) {
        return this.getMaxStackSize();
    }

    @Environment(EnvType.CLIENT)
    public String getTexture() {
        return null;
    }

    public ItemStack removeItem(int var1) {
        return this.inventory.removeItem(this.id, var1);
    }

    public boolean equals(Inventory var1, int var2) {
        return var1 == this.inventory && var2 == this.id;
    }

    public boolean canPickUp(PlayerEntity var1) {
        return true;
    }

    @Environment(EnvType.CLIENT)
    public boolean isActive() {
        return true;
    }
}

