package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.slot.Slot;
import net.minecraft.item.ItemStack;

@Environment(EnvType.CLIENT)
class CreativeSlot extends Slot {
    private final Slot slot;

    public CreativeSlot(CreativeInventoryScreen var1, Slot var2, int var3) {
        super(var2.inventory, var3, 0, 0);
        this.screen = var1;
        this.slot = var2;
    }

    @Override
    public void onTakeItem(PlayerEntity var1, ItemStack var2) {
        this.slot.onTakeItem(var1, var2);
    }

    @Override
    public boolean canInsert(ItemStack var1) {
        return this.slot.canInsert(var1);
    }

    @Override
    public ItemStack getStack() {
        return this.slot.getStack();
    }

    @Override
    public boolean hasStack() {
        return this.slot.hasStack();
    }

    @Override
    public void setStack(ItemStack var1) {
        this.slot.setStack(var1);
    }

    @Override
    public void markDirty() {
        this.slot.markDirty();
    }

    @Override
    public int getMaxStackAmount() {
        return this.slot.getMaxStackAmount();
    }

    @Override
    public int getMaxStackAmount(ItemStack var1) {
        return this.slot.getMaxStackAmount(var1);
    }

    @Override
    public String getBackgroundSprite() {
        return this.slot.getBackgroundSprite();
    }

    @Override
    public ItemStack takeStack(int var1) {
        return this.slot.takeStack(var1);
    }

    @Override
    public boolean equals(Inventory var1, int var2) {
        return this.slot.equals(var1, var2);
    }
}

