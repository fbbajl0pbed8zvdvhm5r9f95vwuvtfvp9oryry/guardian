package net.minecraft.inventory.slot;

import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.HorseScreenHandler;

class class_1721 extends Slot {
    class_1721(HorseScreenHandler var1, Inventory var2, int var3, int var4, int var5) {
        super(var2, var3, var4, var5);
        this.field_6935 = var1;
    }

    @Override
    public boolean canInsert(ItemStack var1) {
        return super.canInsert(var1) && var1.getItem() == Items.SADDLE && !this.hasStack();
    }
}

