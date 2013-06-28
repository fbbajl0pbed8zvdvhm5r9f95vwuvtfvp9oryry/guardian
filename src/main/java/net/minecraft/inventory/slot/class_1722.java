package net.minecraft.inventory.slot;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.passive.HorseBaseEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.HorseScreenHandler;

class class_1722 extends Slot {
    class_1722(HorseScreenHandler var1, Inventory var2, int var3, int var4, int var5, HorseBaseEntity var6) {
        super(var2, var3, var4, var5);
        this.field_6937 = var1;
        this.field_6936 = var6;
    }

    @Override
    public boolean canInsert(ItemStack var1) {
        return super.canInsert(var1) && this.field_6936.drawHoverEffect() && HorseBaseEntity.method_6300(var1.id) && !this.hasStack();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean doDrawHoveringEffect() {
        return this.field_6936.drawHoverEffect();
    }
}

