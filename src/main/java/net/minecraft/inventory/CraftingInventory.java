package net.minecraft.inventory;

import net.minecraft.crafting.recipe.RecipeInputProvider;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.item.ItemStack;
import net.minecraft.item.StackedContents;
import net.minecraft.util.DefaultedList;

public class CraftingInventory implements Inventory, RecipeInputProvider {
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
    public void markDirty() {
    }

    @Override
    public boolean isValid(PlayerEntity playerEntity) {
        return true;
    }

    @Override
    public void clear() {
        this.items.clear();
    }

    public int m_67861874() {
        return this.height;
    }

    public int m_20993384() {
        return this.size;
    }

    @Override
    public void fill(StackedContents stackedContents) {
        for (ItemStack itemStack : this.items) {
            stackedContents.addUnenchantedInput(itemStack);
        }
    }
}

