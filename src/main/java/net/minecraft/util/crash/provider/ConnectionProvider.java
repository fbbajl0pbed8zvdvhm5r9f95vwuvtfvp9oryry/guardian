package net.minecraft.util.crash.provider;

import java.util.concurrent.Callable;
import net.minecraft.server.ServerPacketListener;
import net.minecraft.server.network.PacketListenerManager;

class ConnectionProvider implements Callable {
    ConnectionProvider(PacketListenerManager var1, ServerPacketListener var2) {
        this.field_6735 = var1;
        this.field_6734 = var2;
    }

    public String call() {
        return this.field_6734.toString();
    }
}

