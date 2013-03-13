package net.minecraft.inventory;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;

public class CraftingInventory implements Inventory {
    private ItemStack[] stacks;
    private int width;
    private ScreenHandler screenHandler;

    public CraftingInventory(ScreenHandler var1, int var2, int var3) {
        int var4 = var2 * var3;
        this.stacks = new ItemStack[var4];
        this.screenHandler = var1;
        this.width = var2;
    }

    @Override
    public int getInvSize() {
        return this.stacks.length;
    }

    @Override
    public ItemStack getInvStack(int var1) {
        return var1 >= this.getInvSize() ? null : this.stacks[var1];
    }

    public ItemStack getStackAt(int var1, int var2) {
        if (var1 >= 0 && var1 < this.width) {
            int var3 = var1 + var2 * this.width;
            return this.getInvStack(var3);
        } else {
            return null;
        }
    }

    @Override
    public String getInvName() {
        return "container.crafting";
    }

    @Override
    public boolean hasCustomName() {
        return false;
    }

    @Override
    public ItemStack removeInvStack(int var1) {
        if (this.stacks[var1] != null) {
            ItemStack var2 = this.stacks[var1];
            this.stacks[var1] = null;
            return var2;
        } else {
            return null;
        }
    }

    @Override
    public ItemStack takeInvStack(int var1, int var2) {
        if (this.stacks[var1] != null) {
            if (this.stacks[var1].count <= var2) {
                ItemStack var4 = this.stacks[var1];
                this.stacks[var1] = null;
                this.screenHandler.onContentChanged(this);
                return var4;
            }

            ItemStack var3 = this.stacks[var1].split(var2);
            if (this.stacks[var1].count == 0) {
                this.stacks[var1] = null;
            }

            this.screenHandler.onContentChanged(this);
            return var3;
        } else {
            return null;
        }
    }

    @Override
    public void setInvStack(int var1, ItemStack var2) {
        this.stacks[var1] = var2;
        this.screenHandler.onContentChanged(this);
    }

    @Override
    public int getInvMaxStackAmount() {
        return 64;
    }

    @Override
    public void markDirty() {
    }

    @Override
    public boolean canPlayerUseInv(PlayerEntity var1) {
        return true;
    }

    @Override
    public void method_2390() {
    }

    @Override
    public void method_2387() {
    }

    @Override
    public boolean isValidInvStack(int var1, ItemStack var2) {
        return true;
    }
}

