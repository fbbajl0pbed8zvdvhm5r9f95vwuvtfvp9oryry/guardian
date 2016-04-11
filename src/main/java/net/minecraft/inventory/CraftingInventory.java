package net.minecraft.inventory;

import javax.annotation.Nullable;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.item.ItemStack;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

public class CraftingInventory implements Inventory {
    private final ItemStack[] items;
    private final int size;
    private final int height;
    private final InventoryMenu menu;

    public CraftingInventory(InventoryMenu inventoryMenu, int i, int j) {
        int k = i * j;
        this.items = new ItemStack[k];
        this.menu = inventoryMenu;
        this.size = i;
        this.height = j;
    }

    @Override
    public int getSize() {
        return this.items.length;
    }

    @Nullable
    @Override
    public ItemStack getItem(int i) {
        return i >= this.getSize() ? null : this.items[i];
    }

    @Nullable
    public ItemStack getItem(int i, int j) {
        return i >= 0 && i < this.size && j >= 0 && j <= this.height ? this.getItem(i + j * this.size) : null;
    }

    @Override
    public String getName() {
        return "container.crafting";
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
    public ItemStack removeItemQuietly(int i) {
        return InventoryHelper.remove(this.items, i);
    }

    @Nullable
    @Override
    public ItemStack removeItem(int i, int j) {
        ItemStack itemStack = InventoryHelper.split(this.items, i, j);
        if (itemStack != null) {
            this.menu.onContentsChanged(this);
        }

        return itemStack;
    }

    @Override
    public void setItem(int i, @Nullable ItemStack itemStack) {
        this.items[i] = itemStack;
        this.menu.onContentsChanged(this);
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

    public int getHeight() {
        return this.height;
    }

    public int getWidth() {
        return this.size;
    }
}

