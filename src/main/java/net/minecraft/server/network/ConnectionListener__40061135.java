package net.minecraft.server.network;

import io.netty.channel.Channel;
import io.netty.channel.ChannelException;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.handler.timeout.ReadTimeoutHandler;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketDecoder;
import net.minecraft.network.PacketEncoder;
import net.minecraft.network.PacketFlow;
import net.minecraft.network.SizePrepender;
import net.minecraft.network.SplitterHandler;
import net.minecraft.server.network.handler.RemoteHandshakeNetworkHandler;

class ConnectionListener__40061135 extends ChannelInitializer {
    ConnectionListener__40061135(ConnectionListener var1) {
        this.f_87345409 = var1;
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

        var1.pipeline()
            .addLast("timeout", new ReadTimeoutHandler(30))
            .addLast("legacy_query", new LegacyQueryHandler(this.f_87345409))
            .addLast("splitter", new SplitterHandler())
            .addLast("decoder", new PacketDecoder(PacketFlow.SERVERBOUND))
            .addLast("prepender", new SizePrepender())
            .addLast("encoder", new PacketEncoder(PacketFlow.CLIENTBOUND));
        Connection var2 = new Connection(PacketFlow.SERVERBOUND);
        ConnectionListener.m_22913510(this.f_87345409).add(var2);
        var1.pipeline().addLast("packet_handler", var2);
        var2.setListener(new RemoteHandshakeNetworkHandler(ConnectionListener.m_77642299(this.f_87345409), var2));
    }
}

