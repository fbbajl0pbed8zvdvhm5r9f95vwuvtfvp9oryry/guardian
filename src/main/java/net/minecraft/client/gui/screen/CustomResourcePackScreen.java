package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.ClientLoopbackPlayNetworkHandler;
import net.minecraft.client.option.ServerList;

@Environment(EnvType.CLIENT)
class CustomResourcePackScreen extends Screen {
    CustomResourcePackScreen(ClientLoopbackPlayNetworkHandler var1, String var2) {
        this.networkHandler = var1;
        this.resourcePackURL = var2;
    }

    @Override
    public void confirmResult(boolean var1, int var2) {
        this.mc = Minecraft.getMinecraft();
        if (this.mc.getCurrentServerEntryInfo() != null) {
            this.mc.getCurrentServerEntryInfo().method_1270(var1);
            ServerList.method_1280(this.mc.getCurrentServerEntryInfo());
        }

        if (var1) {
            this.mc.texturePackManager.loadFromURL(this.resourcePackURL);
        }

        this.mc.openScreen(null);
    }
}

