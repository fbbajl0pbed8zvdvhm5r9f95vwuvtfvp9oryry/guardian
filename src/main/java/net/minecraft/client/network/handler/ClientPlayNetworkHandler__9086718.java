package net.minecraft.client.network.handler;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.packet.s2c.play.ChatMessageS2CPacket;

@Environment(EnvType.CLIENT)
class ClientPlayNetworkHandler__9086718 implements Callable {
    ClientPlayNetworkHandler__9086718(ClientPlayNetworkHandler var1, ChatMessageS2CPacket var2) {
        this.f_0426376 = var1;
        this.f_0696860 = var2;
    }

    public String call() {
        return this.f_0696860.getMessageJson();
    }
}

