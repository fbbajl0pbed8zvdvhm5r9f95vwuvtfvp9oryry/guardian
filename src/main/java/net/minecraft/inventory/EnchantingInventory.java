package net.minecraft.inventory;

import net.minecraft.screen.EnchantingScreenHandler;

class EnchantingInventory extends SimpleInventory {
    EnchantingInventory(EnchantingScreenHandler var1, String var2, int var3) {
        super(var2, var3);
        this.screenHandler = var1;
    }

    @Override
    public int getInvMaxStackAmount() {
        return 1;
    }

    @Override
    public void markDirty() {
        super.markDirty();
        this.screenHandler.onContentChanged(this);
    }
}

