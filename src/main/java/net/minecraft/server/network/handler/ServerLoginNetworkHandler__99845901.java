package net.minecraft.server.network.handler;

import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelFutureListener;

class ServerLoginNetworkHandler__99845901 implements ChannelFutureListener {
    ServerLoginNetworkHandler__99845901(ServerLoginNetworkHandler var1) {
        this.f_91853167 = var1;
    }

    public void operationComplete(ChannelFuture var1) {
        this.f_91853167.connection.setCompressionThreshold(ServerLoginNetworkHandler.m_60634586(this.f_91853167).getNetworkCompressionThreshold());
    }
}

