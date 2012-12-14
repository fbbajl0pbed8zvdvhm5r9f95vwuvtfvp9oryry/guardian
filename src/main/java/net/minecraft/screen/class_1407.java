package net.minecraft.screen;

import net.minecraft.entity.passive.SheepEntity;
import net.minecraft.entity.player.PlayerEntity;

class class_1407 extends ScreenHandler {
    class_1407(SheepEntity var1) {
        this.sheep = var1;
    }

    @Override
    public boolean canUse(PlayerEntity var1) {
        return false;
    }
}

