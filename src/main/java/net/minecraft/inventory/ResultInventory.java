package net.minecraft.inventory;

import javax.annotation.Nullable;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

public class ResultInventory implements Inventory {
    private final ItemStack[] items = new ItemStack[1];

    @Override
    public int getSize() {
        return 1;
    }

    @Nullable
    @Override
    public ItemStack getItem(int i) {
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

    @Nullable
    @Override
    public ItemStack removeItem(int i, int j) {
        return InventoryHelper.remove(this.items, 0);
    }

    @Nullable
    @Override
    public ItemStack removeItemQuietly(int i) {
        return InventoryHelper.remove(this.items, 0);
    }

    @Override
    public void setItem(int i, @Nullable ItemStack itemStack) {
        this.items[0] = itemStack;
    }

    @Override
    public int getMaxStackSize() {
        return 64;
    }

    @Override
    public void markDirty() {
    }

    @Override
    public boolean isValid(PlayerEntity playerEntity) {
        return true;
    }

    @Override
    public void onOpen(PlayerEntity playerEntity) {
    }

    @Override
    public void onClose(PlayerEntity playerEntity) {
    }

    @Override
    public boolean isItemAllowed(int i, ItemStack itemStack) {
        return true;
    }

    @Override
    public int getData(int i) {
        return 0;
    }

    @Override
    public void setData(int i, int j) {
    }

    @Override
    public int getDataSize() {
        return 0;
    }

    @Override
    public void clear() {
        for (int i = 0; i < this.items.length; i++) {
            this.items[i] = null;
        }
    }
}

