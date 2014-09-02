package net.minecraft;

import net.minecraft.entity.passive.SheepEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.ScreenHandler;

class class_4535 extends ScreenHandler {
    class_4535(SheepEntity var1) {
        this.field_5370 = var1;
    }

    @Override
    public boolean canUse(PlayerEntity var1) {
        return false;
    }
}

