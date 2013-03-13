package net.minecraft.inventory;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;

public class DoubleInventory implements Inventory {
    private String translationKey;
    private Inventory field_3110;
    private Inventory field_3111;

    public DoubleInventory(String var1, Inventory var2, Inventory var3) {
        this.translationKey = var1;
        if (var2 == null) {
            var2 = var3;
        }

        if (var3 == null) {
            var3 = var2;
        }

        this.field_3110 = var2;
        this.field_3111 = var3;
    }

    @Override
    public int getInvSize() {
        return this.field_3110.getInvSize() + this.field_3111.getInvSize();
    }

    public boolean isPart(Inventory var1) {
        return this.field_3110 == var1 || this.field_3111 == var1;
    }

    @Override
    public String getInvName() {
        if (this.field_3110.hasCustomName()) {
            return this.field_3110.getInvName();
        } else {
            return this.field_3111.hasCustomName() ? this.field_3111.getInvName() : this.translationKey;
        }
    }

    @Override
    public boolean hasCustomName() {
        return this.field_3110.hasCustomName() || this.field_3111.hasCustomName();
    }

    @Override
    public ItemStack getInvStack(int var1) {
        return var1 >= this.field_3110.getInvSize() ? this.field_3111.getInvStack(var1 - this.field_3110.getInvSize()) : this.field_3110.getInvStack(var1);
    }

    @Override
    public ItemStack takeInvStack(int var1, int var2) {
        return var1 >= this.field_3110.getInvSize()
            ? this.field_3111.takeInvStack(var1 - this.field_3110.getInvSize(), var2)
            : this.field_3110.takeInvStack(var1, var2);
    }

    @Override
    public ItemStack removeInvStack(int var1) {
        return var1 >= this.field_3110.getInvSize()
            ? this.field_3111.removeInvStack(var1 - this.field_3110.getInvSize())
            : this.field_3110.removeInvStack(var1);
    }

    @Override
    public void setInvStack(int var1, ItemStack var2) {
        if (var1 >= this.field_3110.getInvSize()) {
            this.field_3111.setInvStack(var1 - this.field_3110.getInvSize(), var2);
        } else {
            this.field_3110.setInvStack(var1, var2);
        }
    }

    @Override
    public int getInvMaxStackAmount() {
        return this.field_3110.getInvMaxStackAmount();
    }

    @Override
    public void markDirty() {
        this.field_3110.markDirty();
        this.field_3111.markDirty();
    }

    @Override
    public boolean canPlayerUseInv(PlayerEntity var1) {
        return this.field_3110.canPlayerUseInv(var1) && this.field_3111.canPlayerUseInv(var1);
    }

    @Override
    public void method_2390() {
        this.field_3110.method_2390();
        this.field_3111.method_2390();
    }

    @Override
    public void method_2387() {
        this.field_3110.method_2387();
        this.field_3111.method_2387();
    }

    @Override
    public boolean isValidInvStack(int var1, ItemStack var2) {
        return true;
    }
}

