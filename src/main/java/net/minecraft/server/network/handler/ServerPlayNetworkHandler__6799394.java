package net.minecraft.server.network.handler;

import java.util.concurrent.Callable;
import net.minecraft.network.packet.Packet;

class ServerPlayNetworkHandler__6799394 implements Callable {
    ServerPlayNetworkHandler__6799394(ServerPlayNetworkHandler var1, Packet var2) {
        this.f_5965949 = var1;
        this.f_2207046 = var2;
    }

    public String call() {
        return String.valueOf(this.f_2207046.getId());
    }
}

