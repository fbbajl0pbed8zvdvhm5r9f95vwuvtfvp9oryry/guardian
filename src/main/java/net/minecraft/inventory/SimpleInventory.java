package net.minecraft.inventory;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.crafting.recipe.RecipeInputProvider;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.StackedContents;
import net.minecraft.util.DefaultedList;

public class SimpleInventory implements Inventory, RecipeInputProvider {
    private final int size;
    private final DefaultedList<ItemStack> items;
    private List<InventoryListener> listeners;

    public SimpleInventory(int i) {
        this.size = i;
        this.items = DefaultedList.of(i, ItemStack.EMPTY);
    }

    public SimpleInventory(ItemStack... itemStacks) {
        this.size = itemStacks.length;
        this.items = DefaultedList.of(ItemStack.EMPTY, itemStacks);
    }

    public void addListener(InventoryListener inventoryListener) {
        if (this.listeners == null) {
            this.listeners = Lists.newArrayList();
        }

        this.listeners.add(inventoryListener);
    }

    public void removeListener(InventoryListener inventoryListener) {
        this.listeners.remove(inventoryListener);
    }

    @Override
    public ItemStack getItem(int i) {
        return i >= 0 && i < this.items.size() ? this.items.get(i) : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItem(int i, int j) {
        ItemStack itemStack = InventoryHelper.split(this.items, i, j);
        if (!itemStack.isEmpty()) {
            this.markDirty();
        }

        return itemStack;
    }

    public ItemStack m_23664284(Item item, int i) {
        ItemStack itemStack = new ItemStack(item, 0);

        for (int j = this.size - 1; j >= 0; j--) {
            ItemStack itemStack2 = this.getItem(j);
            if (itemStack2.getItem().equals(item)) {
                int k = i - itemStack.getSize();
                ItemStack itemStack3 = itemStack2.split(k);
                itemStack.increase(itemStack3.getSize());
                if (itemStack.getSize() == i) {
                    break;
                }
            }
        }

        if (!itemStack.isEmpty()) {
            this.markDirty();
        }

        return itemStack;
    }

    public ItemStack addItem(ItemStack itemStack) {
        ItemStack itemStack2 = itemStack.copy();
        this.m_58837000(itemStack2);
        if (itemStack2.isEmpty()) {
            return ItemStack.EMPTY;
        }

        this.m_85615103(itemStack2);
        return itemStack2.isEmpty() ? ItemStack.EMPTY : itemStack2;
    }

    @Override
    public ItemStack removeItemQuietly(int i) {
        ItemStack itemStack = this.items.get(i);
        if (itemStack.isEmpty()) {
            return ItemStack.EMPTY;
        }

        this.items.set(i, ItemStack.EMPTY);
        return itemStack;
    }

    @Override
    public void setItem(int i, ItemStack itemStack) {
        this.items.set(i, itemStack);
        if (!itemStack.isEmpty() && itemStack.getSize() > this.getMaxStackSize()) {
            itemStack.setSize(this.getMaxStackSize());
        }

        this.markDirty();
    }

    @Override
    public int getSize() {
        return this.size;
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
    public void markDirty() {
        if (this.listeners != null) {
            for (InventoryListener inventoryListener : this.listeners) {
                inventoryListener.onInventoryChanged(this);
            }
        }
    }

    @Override
    public boolean isValid(PlayerEntity playerEntity) {
        return true;
    }

    @Override
    public void clear() {
        this.items.clear();
        this.markDirty();
    }

    @Override
    public void fill(StackedContents stackedContents) {
        for (ItemStack itemStack : this.items) {
            stackedContents.addInput(itemStack);
        }
    }

    @Override
    public String toString() {
        return this.items.stream().filter(itemStack -> !itemStack.isEmpty()).collect(Collectors.toList()).toString();
    }

    private void m_85615103(ItemStack itemStack) {
        for (int i = 0; i < this.size; i++) {
            ItemStack itemStack2 = this.getItem(i);
            if (itemStack2.isEmpty()) {
                this.setItem(i, itemStack.copy());
                itemStack.setSize(0);
                return;
            }
        }
    }

    private void m_58837000(ItemStack itemStack) {
        for (int i = 0; i < this.size; i++) {
            ItemStack itemStack2 = this.getItem(i);
            if (ItemStack.matchesItem(itemStack2, itemStack)) {
                this.m_35441170(itemStack, itemStack2);
                if (itemStack.isEmpty()) {
                    return;
                }
            }
        }
    }

    private void m_35441170(ItemStack itemStack, ItemStack itemStack2) {
        int i = Math.min(this.getMaxStackSize(), itemStack2.getMaxSize());
        int j = Math.min(itemStack.getSize(), i - itemStack2.getSize());
        if (j > 0) {
            itemStack2.increase(j);
            itemStack.decrease(j);
            this.markDirty();
        }
    }
}

