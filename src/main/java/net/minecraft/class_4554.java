package net.minecraft;

import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.slot.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.EnchantingScreenHandler;
import net.minecraft.util.DyeColor;

class class_4554 extends Slot {
    class_4554(EnchantingScreenHandler var1, Inventory var2, int var3, int var4, int var5) {
        super(var2, var3, var4, var5);
        this.field_12148 = var1;
    }

    @Override
    public boolean canInsert(ItemStack var1) {
        return var1.getItem() == Items.DYE && DyeColor.getById(var1.getData()) == DyeColor.BLUE;
    }
}

