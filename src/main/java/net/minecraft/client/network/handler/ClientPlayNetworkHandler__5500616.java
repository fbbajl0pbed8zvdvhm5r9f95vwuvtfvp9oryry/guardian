package net.minecraft.client.network.handler;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
class ClientPlayNetworkHandler__5500616 implements Runnable {
    ClientPlayNetworkHandler__5500616(ClientPlayNetworkHandler var1, String var2, String var3) {
        this.f_4534087 = var1;
        this.f_6463613 = var2;
        this.f_8176466 = var3;
    }

    @Override
    public void run() {
        ClientPlayNetworkHandler.m_9975823(this.f_4534087)
            .openScreen(
                new ConfirmScreen(
                    new ClientPlayNetworkHandler__10912577__5205632(this),
                    I18n.translate("multiplayer.texturePrompt.line1"),
                    I18n.translate("multiplayer.texturePrompt.line2"),
                    0
                )
            );
    }
}

