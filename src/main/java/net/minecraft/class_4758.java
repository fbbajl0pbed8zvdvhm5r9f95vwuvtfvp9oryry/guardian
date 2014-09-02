package net.minecraft;

import com.google.common.util.concurrent.Futures;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.multiplayer.ServerResourcePackMode;
import net.minecraft.client.gui.widget.IdentifiableBooleanConsumer;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.option.ServerList;
import net.minecraft.network.packet.c2s.play.ResourcePackStatusC2SPacket;

@Environment(EnvType.CLIENT)
class class_4758 implements IdentifiableBooleanConsumer {
    class_4758(class_4757 var1) {
        this.field_10589 = var1;
    }

    @Override
    public void confirmResult(boolean var1, int var2) {
        ClientPlayNetworkHandler.method_9653(this.field_10589.field_10588, MinecraftClient.getInstance());
        if (var1) {
            if (ClientPlayNetworkHandler.method_6838(this.field_10589.field_10588).getCurrentServerEntry() != null) {
                ClientPlayNetworkHandler.method_6838(this.field_10589.field_10588).getCurrentServerEntry().method_6846(ServerResourcePackMode.ENABLED);
            }

            ClientPlayNetworkHandler.method_9652(this.field_10589.field_10588)
                .send(new ResourcePackStatusC2SPacket(this.field_10589.field_10586, class_2592.ACCEPTED));
            Futures.addCallback(
                ClientPlayNetworkHandler.method_6838(this.field_10589.field_10588)
                    .getResourcePackLoader()
                    .downloadResourcePack(this.field_10589.field_10587, this.field_10589.field_10586),
                new class_4759(this)
            );
        } else {
            if (ClientPlayNetworkHandler.method_6838(this.field_10589.field_10588).getCurrentServerEntry() != null) {
                ClientPlayNetworkHandler.method_6838(this.field_10589.field_10588).getCurrentServerEntry().method_6846(ServerResourcePackMode.DISABLED);
            }

            ClientPlayNetworkHandler.method_9652(this.field_10589.field_10588)
                .send(new ResourcePackStatusC2SPacket(this.field_10589.field_10586, class_2592.DECLINED));
        }

        ServerList.updateServerListEntry(ClientPlayNetworkHandler.method_6838(this.field_10589.field_10588).getCurrentServerEntry());
        ClientPlayNetworkHandler.method_6838(this.field_10589.field_10588).setScreen(null);
    }
}

