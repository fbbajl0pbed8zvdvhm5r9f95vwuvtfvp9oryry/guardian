package net.minecraft.inventory.menu;

import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DefaultedList;

public interface InventoryMenuListener {
    void onMenuChanged(InventoryMenu inventoryMenu, DefaultedList<ItemStack> defaultedList);

    void onSlotChanged(InventoryMenu inventoryMenu, int i, ItemStack itemStack);

    void onDataChanged(InventoryMenu inventoryMenu, int i, int j);

    void updateData(InventoryMenu inventoryMenu, Inventory inventory);
}

