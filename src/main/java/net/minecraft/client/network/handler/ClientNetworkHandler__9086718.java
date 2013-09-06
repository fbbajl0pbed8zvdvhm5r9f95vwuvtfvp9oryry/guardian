package net.minecraft.client.network.handler;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.packet.ChatMessagePacket;

@Environment(EnvType.CLIENT)
class ClientNetworkHandler__9086718 implements Callable {
    ClientNetworkHandler__9086718(ClientNetworkHandler var1, ChatMessagePacket var2) {
        this.f_0426376 = var1;
        this.f_0696860 = var2;
    }

    public String call() {
        return this.f_0696860.message;
    }
}

