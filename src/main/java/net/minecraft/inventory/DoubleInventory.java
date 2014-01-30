package net.minecraft.inventory;

import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.menu.ChestMenu;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.menu.LockableMenuProvider;
import net.minecraft.item.ItemStack;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

public class DoubleInventory implements LockableMenuProvider {
    private String name;
    private LockableMenuProvider inventory1;
    private LockableMenuProvider inventory2;

    public DoubleInventory(String var1, LockableMenuProvider var2, LockableMenuProvider var3) {
        this.name = var1;
        if (var2 == null) {
            var2 = var3;
        }

        if (var3 == null) {
            var3 = var2;
        }

        this.inventory1 = var2;
        this.inventory2 = var3;
        if (var2.isLocked()) {
            var3.setLock(var2.getLock());
        } else if (var3.isLocked()) {
            var2.setLock(var3.getLock());
        }
    }

    @Override
    public int getSize() {
        return this.inventory1.getSize() + this.inventory2.getSize();
    }

    public boolean contains(Inventory var1) {
        return this.inventory1 == var1 || this.inventory2 == var1;
    }

    @Override
    public String getName() {
        if (this.inventory1.hasCustomName()) {
            return this.inventory1.getName();
        } else {
            return this.inventory2.hasCustomName() ? this.inventory2.getName() : this.name;
        }
    }

    @Override
    public boolean hasCustomName() {
        return this.inventory1.hasCustomName() || this.inventory2.hasCustomName();
    }

    @Override
    public Text getDisplayName() {
        return this.hasCustomName() ? new LiteralText(this.getName()) : new TranslatableText(this.getName());
    }

    @Override
    public ItemStack getItem(int var1) {
        return var1 >= this.inventory1.getSize() ? this.inventory2.getItem(var1 - this.inventory1.getSize()) : this.inventory1.getItem(var1);
    }

    @Override
    public ItemStack removeItem(int var1, int var2) {
        return var1 >= this.inventory1.getSize() ? this.inventory2.removeItem(var1 - this.inventory1.getSize(), var2) : this.inventory1.removeItem(var1, var2);
    }

    @Override
    public ItemStack removeItemQuietly(int var1) {
        return var1 >= this.inventory1.getSize()
            ? this.inventory2.removeItemQuietly(var1 - this.inventory1.getSize())
            : this.inventory1.removeItemQuietly(var1);
    }

    @Override
    public void setItem(int var1, ItemStack var2) {
        if (var1 >= this.inventory1.getSize()) {
            this.inventory2.setItem(var1 - this.inventory1.getSize(), var2);
        } else {
            this.inventory1.setItem(var1, var2);
        }
    }

    @Override
    public int getMaxStackSize() {
        return this.inventory1.getMaxStackSize();
    }

    @Override
    public void markDirty() {
        this.inventory1.markDirty();
        this.inventory2.markDirty();
    }

    @Override
    public boolean isValid(PlayerEntity var1) {
        return this.inventory1.isValid(var1) && this.inventory2.isValid(var1);
    }

    @Override
    public void onOpen(PlayerEntity var1) {
        this.inventory1.onOpen(var1);
        this.inventory2.onOpen(var1);
    }

    @Override
    public void onClose(PlayerEntity var1) {
        this.inventory1.onClose(var1);
        this.inventory2.onClose(var1);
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
    public boolean isLocked() {
        return this.inventory1.isLocked() || this.inventory2.isLocked();
    }

    @Override
    public void setLock(InventoryLock var1) {
        this.inventory1.setLock(var1);
        this.inventory2.setLock(var1);
    }

    @Override
    public InventoryLock getLock() {
        return this.inventory1.getLock();
    }

    @Override
    public String getMenuType() {
        return this.inventory1.getMenuType();
    }

    @Override
    public InventoryMenu createMenu(PlayerInventory var1, PlayerEntity var2) {
        return new ChestMenu(var1, this, var2);
    }

    @Override
    public void clear() {
        this.inventory1.clear();
        this.inventory2.clear();
    }
}

