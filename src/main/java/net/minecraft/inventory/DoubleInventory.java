package net.minecraft.inventory;

import javax.annotation.Nullable;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.menu.ChestMenu;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.menu.LockableMenuProvider;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

public class DoubleInventory implements LockableMenuProvider {
    private final Text name;
    private final LockableMenuProvider inventory1;
    private final LockableMenuProvider inventory2;

    public DoubleInventory(Text text, LockableMenuProvider lockableMenuProvider, LockableMenuProvider lockableMenuProvider2) {
        this.name = text;
        if (lockableMenuProvider == null) {
            lockableMenuProvider = lockableMenuProvider2;
        }

        if (lockableMenuProvider2 == null) {
            lockableMenuProvider2 = lockableMenuProvider;
        }

        this.inventory1 = lockableMenuProvider;
        this.inventory2 = lockableMenuProvider2;
        if (lockableMenuProvider.isLocked()) {
            lockableMenuProvider2.setLock(lockableMenuProvider.getLock());
        } else if (lockableMenuProvider2.isLocked()) {
            lockableMenuProvider.setLock(lockableMenuProvider2.getLock());
        }
    }

    @Override
    public int getSize() {
        return this.inventory1.getSize() + this.inventory2.getSize();
    }

    @Override
    public boolean isEmpty() {
        return this.inventory1.isEmpty() && this.inventory2.isEmpty();
    }

    public boolean contains(Inventory inventory) {
        return this.inventory1 == inventory || this.inventory2 == inventory;
    }

    @Override
    public Text getName() {
        if (this.inventory1.m_60429993()) {
            return this.inventory1.getName();
        } else {
            return this.inventory2.m_60429993() ? this.inventory2.getName() : this.name;
        }
    }

    @Override
    public boolean m_60429993() {
        return this.inventory1.m_60429993() || this.inventory2.m_60429993();
    }

    @Nullable
    @Override
    public Text getCustomName() {
        return this.inventory1.m_60429993() ? this.inventory1.getCustomName() : this.inventory2.getCustomName();
    }

    @Override
    public ItemStack getItem(int i) {
        return i >= this.inventory1.getSize() ? this.inventory2.getItem(i - this.inventory1.getSize()) : this.inventory1.getItem(i);
    }

    @Override
    public ItemStack removeItem(int i, int j) {
        return i >= this.inventory1.getSize() ? this.inventory2.removeItem(i - this.inventory1.getSize(), j) : this.inventory1.removeItem(i, j);
    }

    @Override
    public ItemStack removeItemQuietly(int i) {
        return i >= this.inventory1.getSize() ? this.inventory2.removeItemQuietly(i - this.inventory1.getSize()) : this.inventory1.removeItemQuietly(i);
    }

    @Override
    public void setItem(int i, ItemStack itemStack) {
        if (i >= this.inventory1.getSize()) {
            this.inventory2.setItem(i - this.inventory1.getSize(), itemStack);
        } else {
            this.inventory1.setItem(i, itemStack);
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
    public boolean isValid(PlayerEntity playerEntity) {
        return this.inventory1.isValid(playerEntity) && this.inventory2.isValid(playerEntity);
    }

    @Override
    public void onOpen(PlayerEntity playerEntity) {
        this.inventory1.onOpen(playerEntity);
        this.inventory2.onOpen(playerEntity);
    }

    @Override
    public void onClose(PlayerEntity playerEntity) {
        this.inventory1.onClose(playerEntity);
        this.inventory2.onClose(playerEntity);
    }

    @Override
    public boolean isItemAllowed(int i, ItemStack itemStack) {
        return i >= this.inventory1.getSize()
            ? this.inventory2.isItemAllowed(i - this.inventory1.getSize(), itemStack)
            : this.inventory1.isItemAllowed(i, itemStack);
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
    public boolean isLocked() {
        return this.inventory1.isLocked() || this.inventory2.isLocked();
    }

    @Override
    public void setLock(InventoryLock inventoryLock) {
        this.inventory1.setLock(inventoryLock);
        this.inventory2.setLock(inventoryLock);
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
    public InventoryMenu createMenu(PlayerInventory playerInventory, PlayerEntity playerEntity) {
        return new ChestMenu(playerInventory, this, playerEntity);
    }

    @Override
    public void clear() {
        this.inventory1.clear();
        this.inventory2.clear();
    }
}

