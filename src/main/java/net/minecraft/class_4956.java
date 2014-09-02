package net.minecraft;

import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelFutureListener;
import net.minecraft.server.network.ServerLoginNetworkHandler;

class class_4956 implements ChannelFutureListener {
    class_4956(ServerLoginNetworkHandler var1) {
        this.field_8962 = var1;
    }

    public void operationComplete(ChannelFuture var1) {
        this.field_8962.connection.setCompressionThreshold(ServerLoginNetworkHandler.method_8178(this.field_8962).getNetworkCompressionThreshold());
    }
}

