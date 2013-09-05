package net.minecraft.inventory.menu;

import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

class BeaconMenu__PaymentSlot extends InventorySlot {
    public BeaconMenu__PaymentSlot(BeaconMenu var1, Inventory var2, int var3, int var4, int var5) {
        super(var2, var3, var4, var5);
        this.parent = var1;
    }

    @Override
    public boolean isItemAllowed(ItemStack var1) {
        return var1 == null
            ? false
            : var1.getItem() == Items.EMERALD || var1.getItem() == Items.DIAMOND || var1.getItem() == Items.GOLD_INGOT || var1.getItem() == Items.IRON_INGOT;
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }
}

