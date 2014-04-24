package net.minecraft.inventory.menu;

import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.DyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

class EnchantingTableMenu__11255427 extends InventorySlot {
    EnchantingTableMenu__11255427(EnchantingTableMenu var1, Inventory var2, int var3, int var4, int var5) {
        super(var2, var3, var4, var5);
        this.f_56534302 = var1;
    }

    @Override
    public boolean isItemAllowed(ItemStack var1) {
        return var1.getItem() == Items.DYE && DyeColor.byMetadata(var1.getMetadata()) == DyeColor.BLUE;
    }
}

