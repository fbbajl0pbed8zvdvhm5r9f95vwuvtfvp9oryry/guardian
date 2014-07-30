package net.minecraft.client.network.handler;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
class ClientPlayNetworkHandler__10912577 implements Runnable {
    ClientPlayNetworkHandler__10912577(ClientPlayNetworkHandler var1, String var2, String var3) {
        this.f_65203392 = var1;
        this.f_82810248 = var2;
        this.f_61943186 = var3;
    }

    @Override
    public void run() {
        ClientPlayNetworkHandler.m_68124937(this.f_65203392)
            .openScreen(
                new ConfirmScreen(
                    new ClientPlayNetworkHandler__10912577__95801570(this),
                    I18n.translate("multiplayer.texturePrompt.line1"),
                    I18n.translate("multiplayer.texturePrompt.line2"),
                    0
                )
            );
    }
}

