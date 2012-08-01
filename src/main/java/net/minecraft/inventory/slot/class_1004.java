package net.minecraft.inventory.slot;

import net.minecraft.inventory.Inventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.BrewingScreenHandler;

class class_1004 extends Slot {
    public class_1004(BrewingScreenHandler var1, Inventory var2, int var3, int var4, int var5) {
        super(var2, var3, var4, var5);
        this.field_4095 = var1;
    }

    @Override
    public boolean canInsert(ItemStack var1) {
        return var1 != null ? Item.ITEMS[var1.id].hasStatusEffect() : false;
    }

    @Override
    public int getMaxStackAmount() {
        return 64;
    }
}

