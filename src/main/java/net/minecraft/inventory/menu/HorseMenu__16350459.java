package net.minecraft.inventory.menu;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.mob.passive.animal.HorseBaseEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.ItemStack;

class HorseMenu__16350459 extends InventorySlot {
    HorseMenu__16350459(HorseMenu var1, Inventory var2, int var3, int var4, int var5, HorseBaseEntity var6) {
        super(var2, var3, var4, var5);
        this.parent = var1;
        this.parentEntity = var6;
    }

    @Override
    public boolean isItemAllowed(ItemStack var1) {
        return super.isItemAllowed(var1) && this.parentEntity.canHaveArmor() && HorseBaseEntity.isHorseArmor(var1.id) && !this.hasItem();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isActive() {
        return this.parentEntity.canHaveArmor();
    }
}

