package net.minecraft;

import io.netty.util.concurrent.Future;
import io.netty.util.concurrent.GenericFutureListener;
import net.minecraft.server.network.ServerPlayNetworkHandler;
import net.minecraft.text.LiteralText;

class class_4951 implements GenericFutureListener {
    class_4951(ServerPlayNetworkHandler var1, LiteralText var2) {
        this.field_8946 = var1;
        this.field_8945 = var2;
    }

    @Override
    public void operationComplete(Future var1) {
        this.field_8946.connection.disconnect(this.field_8945);
    }
}

