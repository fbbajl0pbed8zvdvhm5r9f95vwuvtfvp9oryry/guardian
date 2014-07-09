package net.minecraft.server.network.handler;

import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelFutureListener;

class ServerLoginNetworkHandler__0027322 implements ChannelFutureListener {
    ServerLoginNetworkHandler__0027322(ServerLoginNetworkHandler var1) {
        this.f_5734859 = var1;
    }

    public void operationComplete(ChannelFuture var1) {
        this.f_5734859.connection.setCompressionThreshold(ServerLoginNetworkHandler.m_2811029(this.f_5734859).getNetworkCompressionThreshold());
    }
}

