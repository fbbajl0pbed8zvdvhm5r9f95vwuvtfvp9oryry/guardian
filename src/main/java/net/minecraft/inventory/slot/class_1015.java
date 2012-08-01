package net.minecraft.inventory.slot;

import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.EnchantingScreenHandler;

class class_1015 extends Slot {
    class_1015(EnchantingScreenHandler var1, Inventory var2, int var3, int var4, int var5) {
        super(var2, var3, var4, var5);
        this.field_4121 = var1;
    }

    @Override
    public boolean canInsert(ItemStack var1) {
        return true;
    }
}

