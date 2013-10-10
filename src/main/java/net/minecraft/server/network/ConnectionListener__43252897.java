package net.minecraft.server.network;

import java.util.concurrent.Callable;
import net.minecraft.network.NetworkConnection;

class ConnectionListener__43252897 implements Callable {
    ConnectionListener__43252897(ConnectionListener var1, NetworkConnection var2) {
        this.f_53911480 = var1;
        this.f_70988031 = var2;
    }

    public String call() {
        return this.f_70988031.toString();
    }
}

