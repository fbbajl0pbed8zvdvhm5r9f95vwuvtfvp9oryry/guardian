package net.minecraft.inventory.menu;

import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

class HorseMenu__76514197 extends InventorySlot {
    HorseMenu__76514197(HorseMenu var1, Inventory var2, int var3, int var4, int var5) {
        super(var2, var3, var4, var5);
        this.parent = var1;
    }

    @Override
    public boolean isItemAllowed(ItemStack var1) {
        return super.isItemAllowed(var1) && var1.getItem() == Items.SADDLE && !this.hasItem();
    }
}

