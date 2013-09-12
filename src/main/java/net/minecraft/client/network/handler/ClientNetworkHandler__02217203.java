package net.minecraft.client.network.handler;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.packet.ChatMessagePacket;

@Environment(EnvType.CLIENT)
class ClientNetworkHandler__02217203 implements Callable {
    ClientNetworkHandler__02217203(ClientNetworkHandler var1, ChatMessagePacket var2) {
        this.f_12699588 = var1;
        this.f_71357506 = var2;
    }

    public String call() {
        return this.f_71357506.message;
    }
}

