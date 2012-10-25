package net.minecraft.inventory;

import net.minecraft.screen.AnvilScreenHandler;

class AnvilInventory extends SimpleInventory {
    AnvilInventory(AnvilScreenHandler var1, String var2, int var3) {
        super(var2, var3);
        this.screenHandler = var1;
    }

    @Override
    public void markDirty() {
        super.markDirty();
        this.screenHandler.onContentChanged(this);
    }
}

