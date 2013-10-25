package net.minecraft.util.crash.provider;

import java.util.concurrent.Callable;
import net.minecraft.network.ClientConnection;
import net.minecraft.server.ServerNetworkIo;

class ConnectionProvider implements Callable {
    ConnectionProvider(ServerNetworkIo var1, ClientConnection var2) {
        this.field_6735 = var1;
        this.field_6734 = var2;
    }

    public String call() {
        return this.field_6734.toString();
    }
}

