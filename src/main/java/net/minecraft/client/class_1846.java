package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.ServerResourcePackMode;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.option.ServerList;

@Environment(EnvType.CLIENT)
class class_1846 extends Screen {
    class_1846(ClientPlayNetworkHandler var1, String var2) {
        this.field_7923 = var1;
        this.field_7922 = var2;
    }

    @Override
    public void method_22355(boolean var1, int var2) {
        this.field_22534 = MinecraftClient.getInstance();
        if (this.field_22534.getCurrentServerEntry() != null) {
            this.field_22534.getCurrentServerEntry().method_6846(ServerResourcePackMode.ENABLED);
            ServerList.updateServerListEntry(this.field_22534.getCurrentServerEntry());
        }

        if (var1) {
            this.field_22534.getResourcePackLoader().method_7036(this.field_7922);
        }

        this.field_22534.setScreen(null);
    }
}

