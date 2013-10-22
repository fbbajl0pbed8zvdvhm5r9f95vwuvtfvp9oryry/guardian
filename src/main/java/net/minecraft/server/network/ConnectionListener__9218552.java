package net.minecraft.server.network;

import io.netty.util.concurrent.Future;
import io.netty.util.concurrent.GenericFutureListener;
import net.minecraft.network.Connection;
import net.minecraft.text.LiteralText;

class ConnectionListener__9218552 implements GenericFutureListener {
    ConnectionListener__9218552(ConnectionListener var1, Connection var2, LiteralText var3) {
        this.f_3395138 = var1;
        this.f_1938650 = var2;
        this.f_5408762 = var3;
    }

    @Override
    public void operationComplete(Future var1) {
        this.f_1938650.disconnect(this.f_5408762);
    }
}

