package net.minecraft.network;

import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelFutureListener;
import io.netty.util.concurrent.GenericFutureListener;
import net.minecraft.network.packet.Packet;

class Connection__99940410 implements Runnable {
    Connection__99940410(Connection var1, NetworkProtocol var2, NetworkProtocol var3, Packet var4, GenericFutureListener[] var5) {
        this.f_83824960 = var1;
        this.f_99671936 = var2;
        this.f_34034012 = var3;
        this.f_81336731 = var4;
        this.f_71198002 = var5;
    }

    @Override
    public void run() {
        if (this.f_99671936 != this.f_34034012) {
            this.f_83824960.setProtocol(this.f_99671936);
        }

        ChannelFuture var1 = Connection.getChannel(this.f_83824960).writeAndFlush(this.f_81336731);
        if (this.f_71198002 != null) {
            var1.addListeners(this.f_71198002);
        }

        var1.addListener(ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
    }
}

