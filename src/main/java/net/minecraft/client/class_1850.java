package net.minecraft.client;

import io.netty.channel.Channel;
import io.netty.channel.ChannelException;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.MultiplayerServerListPinger;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.network.ServerAddress;

@Environment(EnvType.CLIENT)
class class_1850 extends ChannelInitializer {
    class_1850(MultiplayerServerListPinger var1, ServerAddress var2, ServerInfo var3) {
        this.field_7944 = var1;
        this.field_7942 = var2;
        this.field_7943 = var3;
    }

    @Override
    protected void initChannel(Channel var1) {
        try {
            var1.config().setOption(ChannelOption.IP_TOS, 24);
        } catch (ChannelException var4) {
        }

        try {
            var1.config().setOption(ChannelOption.TCP_NODELAY, false);
        } catch (ChannelException var3) {
        }

        var1.pipeline().addLast(new class_1851(this));
    }
}

