package net.minecraft.server.network.handler;

import java.util.concurrent.Callable;
import net.minecraft.network.packet.Packet;

class ServerPlayNetworkHandler__25303311 implements Callable {
    ServerPlayNetworkHandler__25303311(ServerPlayNetworkHandler var1, Packet var2) {
        this.f_49361118 = var1;
        this.f_97824486 = var2;
    }

    public String call() {
        return this.f_97824486.getClass().getCanonicalName();
    }
}

