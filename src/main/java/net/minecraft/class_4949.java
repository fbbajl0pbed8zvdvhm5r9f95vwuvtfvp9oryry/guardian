package net.minecraft;

import java.util.concurrent.Callable;
import net.minecraft.network.ClientConnection;
import net.minecraft.server.ServerNetworkIo;

class class_4949 implements Callable {
    class_4949(ServerNetworkIo var1, ClientConnection var2) {
        this.field_11772 = var1;
        this.field_11771 = var2;
    }

    public String call() {
        return this.field_11771.toString();
    }
}

