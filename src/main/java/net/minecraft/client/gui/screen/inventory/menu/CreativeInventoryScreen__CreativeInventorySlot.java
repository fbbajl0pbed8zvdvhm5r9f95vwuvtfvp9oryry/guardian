package net.minecraft.client.gui.screen.inventory.menu;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.ItemStack;

@Environment(EnvType.CLIENT)
class CreativeInventoryScreen__CreativeInventorySlot extends InventorySlot {
    private final InventorySlot slot;

    public CreativeInventoryScreen__CreativeInventorySlot(CreativeInventoryScreen var1, InventorySlot var2, int var3) {
        super(var2.inventory, var3, 0, 0);
        this.inventoryScreen = var1;
        this.slot = var2;
    }

    @Override
    public void onItemRemoved(PlayerEntity var1, ItemStack var2) {
        this.slot.onItemRemoved(var1, var2);
    }

    @Override
    public boolean isItemAllowed(ItemStack var1) {
        return this.slot.isItemAllowed(var1);
    }

    @Override
    public ItemStack getItem() {
        return this.slot.getItem();
    }

    @Override
    public boolean hasItem() {
        return this.slot.hasItem();
    }

    @Override
    public void setItem(ItemStack var1) {
        this.slot.setItem(var1);
    }

    @Override
    public void markDirty() {
        this.slot.markDirty();
    }

    @Override
    public int getMaxStackSize() {
        return this.slot.getMaxStackSize();
    }

    @Override
    public int getMaxStackSize(ItemStack var1) {
        return this.slot.getMaxStackSize(var1);
    }

    @Override
    public String getTexture() {
        return this.slot.getTexture();
    }

    @Override
    public ItemStack removeItem(int var1) {
        return this.slot.removeItem(var1);
    }

    @Override
    public boolean equals(Inventory var1, int var2) {
        return this.slot.equals(var1, var2);
    }
}

