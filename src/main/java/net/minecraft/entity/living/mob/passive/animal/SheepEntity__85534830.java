package net.minecraft.entity.living.mob.passive.animal;

import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.menu.InventoryMenu;

class SheepEntity__85534830 extends InventoryMenu {
    SheepEntity__85534830(SheepEntity var1) {
        this.sheep = var1;
    }

    @Override
    public boolean isValid(PlayerEntity var1) {
        return false;
    }
}

