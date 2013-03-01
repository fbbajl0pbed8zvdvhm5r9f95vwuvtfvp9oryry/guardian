package net.minecraft.server.network.handler;

import java.util.concurrent.Callable;
import net.minecraft.network.packet.Packet;

class ServerPlayNetworkHandler__9222712 implements Callable {
    ServerPlayNetworkHandler__9222712(ServerPlayNetworkHandler var1, Packet var2) {
        this.f_2092401 = var1;
        this.f_0698659 = var2;
    }

    public String call() {
        return this.f_0698659.getClass().getCanonicalName();
    }
}

