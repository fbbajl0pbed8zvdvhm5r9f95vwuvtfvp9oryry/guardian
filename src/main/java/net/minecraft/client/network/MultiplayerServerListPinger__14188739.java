package net.minecraft.client.network;

import io.netty.channel.Channel;
import io.netty.channel.ChannelException;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.options.ServerListEntry;

@Environment(EnvType.CLIENT)
class MultiplayerServerListPinger__14188739 extends ChannelInitializer {
    MultiplayerServerListPinger__14188739(MultiplayerServerListPinger var1, ServerAddress var2, ServerListEntry var3) {
        this.serverListPinger = var1;
        this.serverAddress = var2;
        this.serverListEntry = var3;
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

        var1.pipeline().addLast(new MultiplayerServerListPinger__14188739__47393468(this));
    }
}

