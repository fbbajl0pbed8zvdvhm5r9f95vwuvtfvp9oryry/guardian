package net.minecraft.inventory.menu;

import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.InventoryLock;

public interface LockableMenuProvider extends MenuProvider, Inventory {
    boolean isLocked();

    void setLock(InventoryLock inventoryLock);

    InventoryLock getLock();
}

