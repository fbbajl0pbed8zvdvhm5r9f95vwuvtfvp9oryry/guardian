package net.minecraft.inventory.slot;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;

public class Slot {
    private final int invSlot;
    public final Inventory inventory;
    public int id;
    public int x;
    public int y;

    public Slot(Inventory var1, int var2, int var3, int var4) {
        this.inventory = var1;
        this.invSlot = var2;
        this.x = var3;
        this.y = var4;
    }

    public void onStackChanged(ItemStack var1, ItemStack var2) {
        if (var1 != null && var2 != null) {
            if (var1.getItem() == var2.getItem()) {
                int var3 = var2.count - var1.count;
                if (var3 > 0) {
                    this.onCrafted(var1, var3);
                }
            }
        }
    }

    protected void onCrafted(ItemStack var1, int var2) {
    }

    protected void onCrafted(ItemStack var1) {
    }

    public void onTakeItem(PlayerEntity var1, ItemStack var2) {
        this.markDirty();
    }

    public boolean canInsert(ItemStack var1) {
        return true;
    }

    public ItemStack getStack() {
        return this.inventory.getInvStack(this.invSlot);
    }

    public boolean hasStack() {
        return this.getStack() != null;
    }

    public void setStack(ItemStack var1) {
        this.inventory.setInvStack(this.invSlot, var1);
        this.markDirty();
    }

    public void markDirty() {
        this.inventory.markDirty();
    }

    public int getMaxStackAmount() {
        return this.inventory.getInvMaxStackAmount();
    }

    public int getMaxStackAmount(ItemStack var1) {
        return this.getMaxStackAmount();
    }

    @Environment(EnvType.CLIENT)
    public String getBackgroundSprite() {
        return null;
    }

    public ItemStack takeStack(int var1) {
        return this.inventory.takeInvStack(this.invSlot, var1);
    }

    public boolean equals(Inventory var1, int var2) {
        return var1 == this.inventory && var2 == this.invSlot;
    }

    public boolean canTakeItems(PlayerEntity var1) {
        return true;
    }

    @Environment(EnvType.CLIENT)
    public boolean doDrawHoveringEffect() {
        return true;
    }
}

