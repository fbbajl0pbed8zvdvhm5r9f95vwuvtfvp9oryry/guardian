package net.minecraft.inventory;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;

public class CraftingResultInventory implements Inventory {
    private ItemStack[] stacks = new ItemStack[1];

    @Override
    public int getInvSize() {
        return 1;
    }

    @Override
    public ItemStack getInvStack(int var1) {
        return this.stacks[var1];
    }

    @Override
    public String getInvName() {
        return "Result";
    }

    @Override
    public ItemStack takeInvStack(int var1, int var2) {
        if (this.stacks[var1] != null) {
            ItemStack var3 = this.stacks[var1];
            this.stacks[var1] = null;
            return var3;
        } else {
            return null;
        }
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
    public void setInvStack(int var1, ItemStack var2) {
        this.stacks[var1] = var2;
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
}

