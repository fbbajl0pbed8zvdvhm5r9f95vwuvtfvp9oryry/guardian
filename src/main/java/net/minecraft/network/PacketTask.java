package net.minecraft.network;

import io.netty.channel.ChannelFutureListener;
import io.netty.util.concurrent.GenericFutureListener;

class PacketTask implements Runnable {
    PacketTask(ClientConnection var1, NetworkState var2, NetworkState var3, Packet var4, GenericFutureListener[] var5) {
        this.clientConnection = var1;
        this.packetState = var2;
        this.state = var3;
        this.packet = var4;
        this.listeners = var5;
    }

    @Override
    public void run() {
        if (this.packetState != this.state) {
            this.clientConnection.setState(this.packetState);
        }

        ClientConnection.method_7391(this.clientConnection)
            .writeAndFlush(this.packet)
            .addListeners(this.listeners)
            .addListener(ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
    }
}

