package net.minecraft.server.network.handler;

import io.netty.util.concurrent.Future;
import io.netty.util.concurrent.GenericFutureListener;
import net.minecraft.text.LiteralText;

class ServerPlayNetworkHandler__0438740 implements GenericFutureListener {
    ServerPlayNetworkHandler__0438740(ServerPlayNetworkHandler var1, LiteralText var2) {
        this.f_9566684 = var1;
        this.f_0416840 = var2;
    }

    @Override
    public void operationComplete(Future var1) {
        this.f_9566684.connection.disconnect(this.f_0416840);
    }
}

