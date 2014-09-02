package net.minecraft;

import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelFutureListener;
import io.netty.util.concurrent.GenericFutureListener;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.NetworkState;
import net.minecraft.network.Packet;

class class_4886 implements Runnable {
    class_4886(ClientConnection var1, NetworkState var2, NetworkState var3, Packet var4, GenericFutureListener[] var5) {
        this.field_11563 = var1;
        this.field_11559 = var2;
        this.field_11560 = var3;
        this.field_11561 = var4;
        this.field_11562 = var5;
    }

    @Override
    public void run() {
        if (this.field_11559 != this.field_11560) {
            this.field_11563.setState(this.field_11559);
        }

        ChannelFuture var1 = ClientConnection.method_7391(this.field_11563).writeAndFlush(this.field_11561);
        if (this.field_11562 != null) {
            var1.addListeners(this.field_11562);
        }

        var1.addListener(ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
    }
}

