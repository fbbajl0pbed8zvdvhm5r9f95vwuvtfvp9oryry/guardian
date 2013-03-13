package net.minecraft.inventory;

import net.minecraft.item.ItemStack;
import net.minecraft.screen.AnvilScreenHandler;

class AnvilInventory extends SimpleInventory {
    AnvilInventory(AnvilScreenHandler var1, String var2, boolean var3, int var4) {
        super(var2, var3, var4);
        this.screenHandler = var1;
    }

    @Override
    public void markDirty() {
        super.markDirty();
        this.screenHandler.onContentChanged(this);
    }

    @Override
    public boolean isValidInvStack(int var1, ItemStack var2) {
        return true;
    }
}

