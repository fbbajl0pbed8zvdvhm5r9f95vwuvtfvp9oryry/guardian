package net.minecraft.server.network.handler;

import java.util.concurrent.Callable;
import net.minecraft.network.packet.Packet;

class ServerPlayNetworkHandler__67711341 implements Callable {
    ServerPlayNetworkHandler__67711341(ServerPlayNetworkHandler var1, Packet var2) {
        this.f_92726748 = var1;
        this.f_17765873 = var2;
    }

    public String call() {
        return String.valueOf(this.f_17765873.getId());
    }
}

