package net.minecraft;

import io.netty.util.concurrent.Future;
import io.netty.util.concurrent.GenericFutureListener;
import net.minecraft.network.ClientConnection;
import net.minecraft.server.ServerNetworkIo;
import net.minecraft.text.LiteralText;

class class_2106 implements GenericFutureListener {
    class_2106(ServerNetworkIo var1, ClientConnection var2, LiteralText var3) {
        this.field_8926 = var1;
        this.field_8924 = var2;
        this.field_8925 = var3;
    }

    @Override
    public void operationComplete(Future var1) {
        this.field_8924.disconnect(this.field_8925);
    }
}

