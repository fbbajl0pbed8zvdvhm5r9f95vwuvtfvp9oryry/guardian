package net.minecraft.server.network;

import java.util.concurrent.Callable;
import net.minecraft.network.NetworkConnection;

class ConnectionListener__6004457 implements Callable {
    ConnectionListener__6004457(ConnectionListener var1, NetworkConnection var2) {
        this.f_1371114 = var1;
        this.f_4493675 = var2;
    }

    public String call() {
        return this.f_4493675.toString();
    }
}

