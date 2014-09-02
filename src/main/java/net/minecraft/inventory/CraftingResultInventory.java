package net.minecraft.inventory;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

public class CraftingResultInventory implements Inventory {
    private ItemStack[] stacks = new ItemStack[1];

    @Override
    public int getInvSize() {
        return 1;
    }

    @Override
    public ItemStack getInvStack(int var1) {
        return this.stacks[0];
    }

    @Override
    public String getTranslationKey() {
        return "Result";
    }

    @Override
    public boolean hasCustomName() {
        return false;
    }

    @Override
    public Text getName() {
        return this.hasCustomName() ? new LiteralText(this.getTranslationKey()) : new TranslatableText(this.getTranslationKey());
    }

    @Override
    public ItemStack takeInvStack(int var1, int var2) {
        if (this.stacks[0] != null) {
            ItemStack var3 = this.stacks[0];
            this.stacks[0] = null;
            return var3;
        } else {
            return null;
        }
    }

    @Override
    public ItemStack removeInvStack(int var1) {
        if (this.stacks[0] != null) {
            ItemStack var2 = this.stacks[0];
            this.stacks[0] = null;
            return var2;
        } else {
            return null;
        }
    }

    @Override
    public void setInvStack(int var1, ItemStack var2) {
        this.stacks[0] = var2;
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
    public void onInvOpen(PlayerEntity var1) {
    }

    @Override
    public void onInvClose(PlayerEntity var1) {
    }

    @Override
    public boolean isValidInvStack(int var1, ItemStack var2) {
        return true;
    }

    @Override
    public int getProperty(int var1) {
        return 0;
    }

    @Override
    public void setProperty(int var1, int var2) {
    }

    @Override
    public int getProperties() {
        return 0;
    }

    @Override
    public void clear() {
        for (int var1 = 0; var1 < this.stacks.length; var1++) {
            this.stacks[var1] = null;
        }
    }
}

