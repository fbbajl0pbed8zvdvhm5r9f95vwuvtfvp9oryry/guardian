package net.minecraft.inventory.menu;

import java.util.List;
import net.minecraft.item.ItemStack;

public interface InventoryMenuListener {
    void onMenuChanged(InventoryMenu inventoryMenu, List list);

    void onSlotChanged(InventoryMenu inventoryMenu, int i, ItemStack itemStack);

    void onDataChanged(InventoryMenu inventoryMenu, int i, int j);
}

