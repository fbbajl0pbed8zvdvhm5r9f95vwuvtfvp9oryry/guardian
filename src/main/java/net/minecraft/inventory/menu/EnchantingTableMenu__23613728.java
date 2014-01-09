package net.minecraft.inventory.menu;

import net.minecraft.inventory.SimpleInventory;

class EnchantingTableMenu__23613728 extends SimpleInventory {
    EnchantingTableMenu__23613728(EnchantingTableMenu var1, String var2, boolean var3, int var4) {
        super(var2, var3, var4);
        this.f_15806864 = var1;
    }

    @Override
    public int getMaxStackSize() {
        return 64;
    }

    @Override
    public void markDirty() {
        super.markDirty();
        this.f_15806864.onContentsChanged(this);
    }
}

