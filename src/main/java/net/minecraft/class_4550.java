package net.minecraft;

import net.minecraft.inventory.SimpleInventory;
import net.minecraft.screen.AnvilScreenHandler;

class class_4550 extends SimpleInventory {
    class_4550(AnvilScreenHandler var1, String var2, boolean var3, int var4) {
        super(var2, var3, var4);
        this.field_5423 = var1;
    }

    @Override
    public void markDirty() {
        super.markDirty();
        this.field_5423.onContentChanged(this);
    }
}

