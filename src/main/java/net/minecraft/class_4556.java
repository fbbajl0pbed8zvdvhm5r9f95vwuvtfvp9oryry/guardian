package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.passive.HorseBaseEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.slot.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.HorseScreenHandler;

class class_4556 extends Slot {
    class_4556(HorseScreenHandler var1, Inventory var2, int var3, int var4, int var5, HorseBaseEntity var6) {
        super(var2, var3, var4, var5);
        this.field_6937 = var1;
        this.field_6936 = var6;
    }

    @Override
    public boolean canInsert(ItemStack var1) {
        return super.canInsert(var1) && this.field_6936.drawHoverEffect() && HorseBaseEntity.isHorseArmor(var1.getItem());
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean doDrawHoveringEffect() {
        return this.field_6936.drawHoverEffect();
    }
}

