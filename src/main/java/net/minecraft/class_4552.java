package net.minecraft;

import net.minecraft.inventory.SimpleInventory;
import net.minecraft.screen.EnchantingScreenHandler;

class class_4552 extends SimpleInventory {
    class_4552(EnchantingScreenHandler var1, String var2, boolean var3, int var4) {
        super(var2, var3, var4);
        this.field_4120 = var1;
    }

    @Override
    public int getInvMaxStackAmount() {
        return 64;
    }

    @Override
    public void markDirty() {
        super.markDirty();
        this.field_4120.onContentChanged(this);
    }
}

