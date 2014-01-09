package net.minecraft.inventory.menu;

import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.ItemStack;

class EnchantingTableMenu__7199680 extends InventorySlot {
    EnchantingTableMenu__7199680(EnchantingTableMenu var1, Inventory var2, int var3, int var4, int var5) {
        super(var2, var3, var4, var5);
        this.f_4644346 = var1;
    }

    @Override
    public boolean isItemAllowed(ItemStack var1) {
        return true;
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }
}

