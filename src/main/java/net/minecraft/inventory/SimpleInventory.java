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

public class SimpleInventory implements Inventory {
    private String name;
    private int size;
    private ItemStack[] items;
    private List<InventoryListener> listeners;
    private boolean hasCustomName;

    public SimpleInventory(String string, boolean bl, int i) {
        this.name = string;
        this.hasCustomName = bl;
        this.size = i;
        this.items = new ItemStack[i];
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
        return i >= 0 && i < this.items.length ? this.items[i] : null;
    }

    @Override
    public ItemStack removeItem(int i, int j) {
        if (this.items[i] != null) {
            if (this.items[i].size <= j) {
                ItemStack itemStack = this.items[i];
                this.items[i] = null;
                this.markDirty();
                return itemStack;
            }

            ItemStack itemStack2 = this.items[i].split(j);
            if (this.items[i].size == 0) {
                this.items[i] = null;
            }

            this.markDirty();
            return itemStack2;
        } else {
            return null;
        }
    }

    public ItemStack addItem(ItemStack itemStack) {
        ItemStack itemStack2 = itemStack.copy();

        for (int i = 0; i < this.size; i++) {
            ItemStack itemStack3 = this.getItem(i);
            if (itemStack3 == null) {
                this.setItem(i, itemStack2);
                this.markDirty();
                return null;
            }

            if (ItemStack.matchesItem(itemStack3, itemStack2)) {
                int j = Math.min(this.getMaxStackSize(), itemStack3.getMaxSize());
                int k = Math.min(itemStack2.size, j - itemStack3.size);
                if (k > 0) {
                    itemStack3.size += k;
                    itemStack2.size -= k;
                    if (itemStack2.size <= 0) {
                        this.markDirty();
                        return null;
                    }
                }
            }
        }

        if (itemStack2.size != itemStack.size) {
            this.markDirty();
        }

        return itemStack2;
    }

    @Override
    public ItemStack removeItemQuietly(int i) {
        if (this.items[i] != null) {
            ItemStack itemStack = this.items[i];
            this.items[i] = null;
            return itemStack;
        } else {
            return null;
        }
    }

    @Override
    public void setItem(int i, ItemStack itemStack) {
        this.items[i] = itemStack;
        if (itemStack != null && itemStack.size > this.getMaxStackSize()) {
            itemStack.size = this.getMaxStackSize();
        }

        this.markDirty();
    }

    @Override
    public int getSize() {
        return this.size;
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
        for (int i = 0; i < this.items.length; i++) {
            this.items[i] = null;
        }
    }
}

