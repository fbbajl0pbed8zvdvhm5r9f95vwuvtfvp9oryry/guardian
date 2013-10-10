package net.minecraft.network;

import io.netty.channel.ChannelFutureListener;
import net.minecraft.network.packet.Packet;

class Connection__99940410 implements Runnable {
    Connection__99940410(Connection var1, NetworkProtocol var2, NetworkProtocol var3, Packet var4) {
        this.f_83824960 = var1;
        this.f_99671936 = var2;
        this.f_34034012 = var3;
        this.f_81336731 = var4;
    }

    @Override
    public void run() {
        if (this.f_99671936 != this.f_34034012) {
            this.f_83824960.setProtocol(this.f_99671936);
        }

        Connection.getChannel(this.f_83824960).writeAndFlush(this.f_81336731).addListener(ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
    }
}

