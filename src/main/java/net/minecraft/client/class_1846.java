package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.multiplayer.ServerResourcePackMode;
import net.minecraft.client.gui.widget.IdentifiableBooleanConsumer;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.option.ServerList;

@Environment(EnvType.CLIENT)
class class_1846 implements IdentifiableBooleanConsumer {
    class_1846(ClientPlayNetworkHandler var1, String var2) {
        this.field_7923 = var1;
        this.field_7922 = var2;
    }

    @Override
    public void confirmResult(boolean var1, int var2) {
        ClientPlayNetworkHandler.method_6839(this.field_7923, MinecraftClient.getInstance());
        if (ClientPlayNetworkHandler.method_6838(this.field_7923).getCurrentServerEntry() != null) {
            ClientPlayNetworkHandler.method_6838(this.field_7923).getCurrentServerEntry().method_6846(ServerResourcePackMode.ENABLED);
            ServerList.updateServerListEntry(ClientPlayNetworkHandler.method_6838(this.field_7923).getCurrentServerEntry());
        }

        if (var1) {
            ClientPlayNetworkHandler.method_6838(this.field_7923).getResourcePackLoader().method_7036(this.field_7922);
        }

        ClientPlayNetworkHandler.method_6838(this.field_7923).setScreen(null);
    }
}

