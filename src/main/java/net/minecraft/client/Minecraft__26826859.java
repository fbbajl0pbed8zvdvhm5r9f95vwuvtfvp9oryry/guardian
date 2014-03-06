package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.ConfirmationListener;

@Environment(EnvType.CLIENT)
class Minecraft__26826859 implements ConfirmationListener {
    Minecraft__26826859(Minecraft var1) {
        this.f_51284774 = var1;
    }

    @Override
    public void confirmResult(boolean var1, int var2) {
        if (var1) {
            this.f_51284774.getTwitchStream().start();
        }

        this.f_51284774.openScreen(null);
    }
}

