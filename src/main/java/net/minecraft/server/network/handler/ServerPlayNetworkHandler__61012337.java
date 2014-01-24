package net.minecraft.server.network.handler;

import io.netty.util.concurrent.Future;
import io.netty.util.concurrent.GenericFutureListener;
import net.minecraft.text.LiteralText;

class ServerPlayNetworkHandler__61012337 implements GenericFutureListener {
    ServerPlayNetworkHandler__61012337(ServerPlayNetworkHandler var1, LiteralText var2) {
        this.f_42920480 = var1;
        this.f_23683853 = var2;
    }

    @Override
    public void operationComplete(Future var1) {
        this.f_42920480.connection.disconnect(this.f_23683853);
    }
}

