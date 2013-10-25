package net.minecraft.inventory.slot;

import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.BeaconScreenHandler;

class class_1420 extends Slot {
    public class_1420(BeaconScreenHandler var1, Inventory var2, int var3, int var4, int var5) {
        super(var2, var3, var4, var5);
        this.field_5411 = var1;
    }

    @Override
    public boolean canInsert(ItemStack var1) {
        return var1 == null
            ? false
            : var1.getItem() == Items.EMERALD || var1.getItem() == Items.DIAMOND || var1.getItem() == Items.GOLD_INGOT || var1.getItem() == Items.IRON_INGOT;
    }

    @Override
    public int getMaxStackAmount() {
        return 1;
    }
}

