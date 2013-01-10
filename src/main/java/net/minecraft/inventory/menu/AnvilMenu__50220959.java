package net.minecraft.inventory.menu;

import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;

class AnvilMenu__50220959 extends SimpleInventory {
    AnvilMenu__50220959(AnvilMenu var1, String var2, boolean var3, int var4) {
        super(var2, var3, var4);
        this.f_09000684 = var1;
    }

    @Override
    public void markDirty() {
        super.markDirty();
        this.f_09000684.onContentsChanged(this);
    }

    @Override
    public boolean isItemAllowed(int var1, ItemStack var2) {
        return true;
    }
}

