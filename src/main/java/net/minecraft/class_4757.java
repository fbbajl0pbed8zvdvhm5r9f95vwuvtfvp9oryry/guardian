package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
class class_4757 implements Runnable {
    class_4757(ClientPlayNetworkHandler var1, String var2, String var3) {
        this.field_10588 = var1;
        this.field_10586 = var2;
        this.field_10587 = var3;
    }

    @Override
    public void run() {
        ClientPlayNetworkHandler.method_6838(this.field_10588)
            .setScreen(
                new ConfirmScreen(new class_4758(this), I18n.translate("multiplayer.texturePrompt.line1"), I18n.translate("multiplayer.texturePrompt.line2"), 0)
            );
    }
}

