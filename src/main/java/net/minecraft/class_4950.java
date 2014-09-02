package net.minecraft;

import io.netty.util.concurrent.Future;
import io.netty.util.concurrent.GenericFutureListener;
import net.minecraft.network.ClientConnection;
import net.minecraft.server.ServerNetworkIo;
import net.minecraft.text.LiteralText;

class class_4950 implements GenericFutureListener {
    class_4950(ServerNetworkIo var1, ClientConnection var2, LiteralText var3) {
        this.field_11775 = var1;
        this.field_11773 = var2;
        this.field_11774 = var3;
    }

    @Override
    public void operationComplete(Future var1) {
        this.field_11773.disconnect(this.field_11774);
    }
}

