package net.minecraft.inventory;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.item.ItemStack;
import net.minecraft.item.StackedContents;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.DefaultedList;

public class CraftingInventory implements Inventory {
    private final DefaultedList<ItemStack> items;
    private final int size;
    private final int height;
    private final InventoryMenu menu;

    public CraftingInventory(InventoryMenu inventoryMenu, int i, int j) {
        this.items = DefaultedList.of(i * j, ItemStack.EMPTY);
        this.menu = inventoryMenu;
        this.size = i;
        this.height = j;
    }

    @Override
    public int getSize() {
        return this.items.size();
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack itemStack : this.items) {
            if (!itemStack.isEmpty()) {
                return false;
            }
        }

        return true;
    }

    @Override
    public ItemStack getItem(int i) {
        return i >= this.getSize() ? ItemStack.EMPTY : this.items.get(i);
    }

    public ItemStack getItem(int i, int j) {
        return i >= 0 && i < this.size && j >= 0 && j <= this.height ? this.getItem(i + j * this.size) : ItemStack.EMPTY;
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

    @Override
    public ItemStack removeItemQuietly(int i) {
        return InventoryHelper.remove(this.items, i);
    }

    @Override
    public ItemStack removeItem(int i, int j) {
        ItemStack itemStack = InventoryHelper.split(this.items, i, j);
        if (!itemStack.isEmpty()) {
            this.menu.onContentsChanged(this);
        }

        return itemStack;
    }

    @Override
    public void setItem(int i, ItemStack itemStack) {
        this.items.set(i, itemStack);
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
        this.items.clear();
    }

    public int getHeight() {
        return this.height;
    }

    public int getWidth() {
        return this.size;
    }

    @Environment(EnvType.CLIENT)
    public void fill(StackedContents stackedContents) {
        for (ItemStack itemStack : this.items) {
            stackedContents.addUnenchantedInput(itemStack);
        }
    }
}

