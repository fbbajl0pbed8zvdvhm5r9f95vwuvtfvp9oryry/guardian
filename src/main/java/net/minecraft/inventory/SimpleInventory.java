package net.minecraft.inventory;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.DefaultedList;

public class SimpleInventory implements Inventory {
    private String name;
    private final int size;
    private final DefaultedList<ItemStack> items;
    private List<InventoryListener> listeners;
    private boolean hasCustomName;

    public SimpleInventory(String string, boolean bl, int i) {
        this.name = string;
        this.hasCustomName = bl;
        this.size = i;
        this.items = DefaultedList.of(i, ItemStack.EMPTY);
    }

    @Environment(EnvType.CLIENT)
    public SimpleInventory(Text text, int i) {
        this(text.getString(), true, i);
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

    public ItemStack addItem(ItemStack itemStack) {
        ItemStack itemStack2 = itemStack.copy();

        for (int i = 0; i < this.size; i++) {
            ItemStack itemStack3 = this.getItem(i);
            if (itemStack3.isEmpty()) {
                this.setItem(i, itemStack2);
                this.markDirty();
                return ItemStack.EMPTY;
            }

            if (ItemStack.matchesItem(itemStack3, itemStack2)) {
                int j = Math.min(this.getMaxStackSize(), itemStack3.getMaxSize());
                int k = Math.min(itemStack2.getSize(), j - itemStack3.getSize());
                if (k > 0) {
                    itemStack3.increase(k);
                    itemStack2.decrease(k);
                    if (itemStack2.isEmpty()) {
                        this.markDirty();
                        return ItemStack.EMPTY;
                    }
                }
            }
        }

        if (itemStack2.getSize() != itemStack.getSize()) {
            this.markDirty();
        }

        return itemStack2;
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
    public String getName() {
        return this.name;
    }

    @Override
    public boolean hasCustomName() {
        return this.hasCustomName;
    }

    public void setCustomName(String string) {
        this.hasCustomName = true;
        this.name = string;
    }

    @Override
    public Text getDisplayName() {
        return this.hasCustomName() ? new LiteralText(this.getName()) : new TranslatableText(this.getName());
    }

    @Override
    public int getMaxStackSize() {
        return 64;
    }

    @Override
    public void markDirty() {
        if (this.listeners != null) {
            for (int i = 0; i < this.listeners.size(); i++) {
                this.listeners.get(i).onInventoryChanged(this);
            }
        }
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
}

