package net.minecraft.inventory.menu;

import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;

class AnvilMenu__7201699 extends SimpleInventory {
    AnvilMenu__7201699(AnvilMenu var1, String var2, int var3) {
        super(var2, var3);
        this.f_7343730 = var1;
    }

    @Override
    public void markDirty() {
        super.markDirty();
        this.f_7343730.onContentsChanged(this);
    }

    @Override
    public boolean isItemAllowed(int var1, ItemStack var2) {
        return true;
    }
}

