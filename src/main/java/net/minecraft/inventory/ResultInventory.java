package net.minecraft.inventory;

import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

public class ResultInventory implements Inventory {
    private ItemStack[] items = new ItemStack[1];

    @Override
    public int getSize() {
        return 1;
    }

    @Override
    public ItemStack getItem(int var1) {
        return this.items[0];
    }

    @Override
    public String getName() {
        return "Result";
    }

    @Override
    public boolean hasCustomName() {
        return false;
    }

    @Override
    public Text getDisplayName() {
        return this.hasCustomName() ? new LiteralText(this.getName()) : new TranslatableText(this.getName());
    }

    @Override
    public ItemStack removeItem(int var1, int var2) {
        if (this.items[0] != null) {
            ItemStack var3 = this.items[0];
            this.items[0] = null;
            return var3;
        } else {
            return null;
        }
    }

    @Override
    public ItemStack removeItemQuietly(int var1) {
        if (this.items[0] != null) {
            ItemStack var2 = this.items[0];
            this.items[0] = null;
            return var2;
        } else {
            return null;
        }
    }

    @Override
    public void setItem(int var1, ItemStack var2) {
        this.items[0] = var2;
    }

    @Override
    public int getMaxStackSize() {
        return 64;
    }

    @Override
    public void markDirty() {
    }

    @Override
    public boolean isValid(PlayerEntity var1) {
        return true;
    }

    @Override
    public void onOpen(PlayerEntity var1) {
    }

    @Override
    public void onClose(PlayerEntity var1) {
    }

    @Override
    public boolean isItemAllowed(int var1, ItemStack var2) {
        return true;
    }

    @Override
    public int getData(int var1) {
        return 0;
    }

    @Override
    public void setData(int var1, int var2) {
    }

    @Override
    public int getDataSize() {
        return 0;
    }

    @Override
    public void clear() {
        for (int var1 = 0; var1 < this.items.length; var1++) {
            this.items[var1] = null;
        }
    }
}

