package net.minecraft.server.network;

import io.netty.util.concurrent.Future;
import io.netty.util.concurrent.GenericFutureListener;
import net.minecraft.network.Connection;
import net.minecraft.text.LiteralText;

class ConnectionListener__59430194 implements GenericFutureListener {
    ConnectionListener__59430194(ConnectionListener var1, Connection var2, LiteralText var3) {
        this.f_53672308 = var1;
        this.f_83225811 = var2;
        this.f_84982513 = var3;
    }

    @Override
    public void operationComplete(Future var1) {
        this.f_83225811.disconnect(this.f_84982513);
    }
}

