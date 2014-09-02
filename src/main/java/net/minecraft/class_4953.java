package net.minecraft;

import java.util.concurrent.Callable;
import net.minecraft.network.Packet;
import net.minecraft.server.network.ServerPlayNetworkHandler;

class class_4953 implements Callable {
    class_4953(ServerPlayNetworkHandler var1, Packet var2) {
        this.field_11778 = var1;
        this.field_11777 = var2;
    }

    public String call() {
        return this.field_11777.getClass().getCanonicalName();
    }
}

