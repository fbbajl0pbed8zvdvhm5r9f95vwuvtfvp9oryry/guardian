package net.minecraft.util.crash.provider;

import java.util.concurrent.Callable;
import net.minecraft.network.Packet;
import net.minecraft.server.network.ServerPlayNetworkHandler;

class PacketClassProvider implements Callable {
    PacketClassProvider(ServerPlayNetworkHandler var1, Packet var2) {
        this.field_6088 = var1;
        this.packet = var2;
    }

    public String call() {
        return this.packet.getClass().getCanonicalName();
    }
}

