package net.minecraft.client.network.handler;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.options.ServerList;

@Environment(EnvType.CLIENT)
class ClientPlayNetworkHandler__42536472 extends Screen {
    ClientPlayNetworkHandler__42536472(ClientPlayNetworkHandler var1, String var2) {
        this.f_68590807 = var1;
        this.f_95810938 = var2;
    }

    @Override
    public void confirmResult(boolean var1, int var2) {
        this.minecraft = Minecraft.getInstance();
        if (this.minecraft.getCurrentServerEntry() != null) {
            this.minecraft.getCurrentServerEntry().setAcceptsTextures(var1);
            ServerList.update(this.minecraft.getCurrentServerEntry());
        }

        if (var1) {
            this.minecraft.getResourcePacks().downloadServerPack(this.f_95810938);
        }

        this.minecraft.openScreen(null);
    }
}

