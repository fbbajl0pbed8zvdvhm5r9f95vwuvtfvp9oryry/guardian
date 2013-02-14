package net.minecraft.client.network.handler.ClientNetworkHandler$net.minecraft.client.network.handler;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.network.handler.ClientNetworkHandler;
import net.minecraft.client.options.ServerList;

@Environment(EnvType.CLIENT)
class ClientNetworkHandler__1 extends Screen {
    ClientNetworkHandler__1(ClientNetworkHandler var1, String var2) {
        this.f_4652503 = var1;
        this.f_2051332 = var2;
    }

    @Override
    public void confirmResult(boolean var1, int var2) {
        this.minecraft = Minecraft.getInstance();
        if (this.minecraft.getCurrentServerEntry() != null) {
            this.minecraft.getCurrentServerEntry().setAcceptsTextures(var1);
            ServerList.updateAndSave(this.minecraft.getCurrentServerEntry());
        }

        if (var1) {
            this.minecraft.texturePacks.selectServerPack(this.f_2051332);
        }

        this.minecraft.openScreen(null);
    }
}

