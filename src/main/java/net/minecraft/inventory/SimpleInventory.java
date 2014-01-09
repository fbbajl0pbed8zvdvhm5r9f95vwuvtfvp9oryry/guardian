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
    private List listeners;
    private boolean hasCustomName;

    public SimpleInventory(String var1, boolean var2, int var3) {
        this.name = var1;
        this.hasCustomName = var2;
        this.size = var3;
        this.items = new ItemStack[var3];
    }

    @Environment(EnvType.CLIENT)
    public SimpleInventory(Text var1, int var2) {
        this(var1.getString(), true, var2);
    }

    public void addListener(InventoryListener var1) {
        if (this.listeners == null) {
            this.listeners = Lists.newArrayList();
        }

        this.listeners.add(var1);
    }

    public void removeListener(InventoryListener var1) {
        this.listeners.remove(var1);
    }

    @Override
    public ItemStack getItem(int var1) {
        return this.items[var1];
    }

    @Override
    public ItemStack removeItem(int var1, int var2) {
        if (this.items[var1] != null) {
            if (this.items[var1].size <= var2) {
                ItemStack var4 = this.items[var1];
                this.items[var1] = null;
                this.markDirty();
                return var4;
            }

            ItemStack var3 = this.items[var1].split(var2);
            if (this.items[var1].size == 0) {
                this.items[var1] = null;
            }

            this.markDirty();
            return var3;
        } else {
            return null;
        }
    }

    @Override
    public ItemStack removeItemQuietly(int var1) {
        if (this.items[var1] != null) {
            ItemStack var2 = this.items[var1];
            this.items[var1] = null;
            return var2;
        } else {
            return null;
        }
    }

    @Override
    public void setItem(int var1, ItemStack var2) {
        this.items[var1] = var2;
        if (var2 != null && var2.size > this.getMaxStackSize()) {
            var2.size = this.getMaxStackSize();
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

    public void setCustomName(String var1) {
        this.hasCustomName = true;
        this.name = var1;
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
            for (int var1 = 0; var1 < this.listeners.size(); var1++) {
                ((InventoryListener)this.listeners.get(var1)).onInventoryChanged(this);
            }
        }
    }

    @Override
    public boolean isValid(PlayerEntity var1) {
        return true;
    }

    @Override
    public void onOpen() {
    }

    @Override
    public void onClose() {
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
}

