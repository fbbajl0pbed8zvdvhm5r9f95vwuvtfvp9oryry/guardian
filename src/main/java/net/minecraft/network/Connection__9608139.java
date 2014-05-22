package net.minecraft.network;

import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelFutureListener;
import io.netty.util.concurrent.GenericFutureListener;
import net.minecraft.network.packet.Packet;

class Connection__9608139 implements Runnable {
    Connection__9608139(Connection var1, NetworkProtocol var2, NetworkProtocol var3, Packet var4, GenericFutureListener[] var5) {
        this.f_1130282 = var1;
        this.f_5965395 = var2;
        this.f_9896181 = var3;
        this.f_1535140 = var4;
        this.f_3913716 = var5;
    }

    @Override
    public void run() {
        if (this.f_5965395 != this.f_9896181) {
            this.f_1130282.setProtocol(this.f_5965395);
        }

        ChannelFuture var1 = Connection.getChannel(this.f_1130282).writeAndFlush(this.f_1535140);
        if (this.f_3913716 != null) {
            var1.addListeners(this.f_3913716);
        }

        var1.addListener(ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
    }
}

