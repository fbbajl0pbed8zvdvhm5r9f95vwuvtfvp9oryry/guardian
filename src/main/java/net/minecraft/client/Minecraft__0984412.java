package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.ConfirmationListener;

@Environment(EnvType.CLIENT)
class Minecraft__0984412 implements ConfirmationListener {
    Minecraft__0984412(Minecraft var1) {
        this.f_0964659 = var1;
    }

    @Override
    public void confirmResult(boolean var1, int var2) {
        if (var1) {
            this.f_0964659.getTwitchStream().start();
        }

        this.f_0964659.openScreen(null);
    }
}

