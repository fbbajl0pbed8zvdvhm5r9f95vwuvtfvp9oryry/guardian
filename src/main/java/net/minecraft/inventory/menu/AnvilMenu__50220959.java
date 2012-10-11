package net.minecraft.inventory.menu;

import net.minecraft.inventory.SimpleInventory;

class AnvilMenu__50220959 extends SimpleInventory {
    AnvilMenu__50220959(AnvilMenu var1, String var2, int var3) {
        super(var2, var3);
        this.f_09000684 = var1;
    }

    @Override
    public int getMaxStackSize() {
        return 6;
    }

    @Override
    public void markDirty() {
        super.markDirty();
        this.f_09000684.onContentsChanged(this);
    }
}

