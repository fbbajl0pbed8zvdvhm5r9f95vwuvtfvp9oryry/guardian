package net.minecraft;

import io.netty.channel.Channel;
import io.netty.channel.ChannelException;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.handler.timeout.ReadTimeoutHandler;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.DecoderHandler;
import net.minecraft.network.LegacyQueryHandler;
import net.minecraft.network.PacketEncoder;
import net.minecraft.network.SizePrepender;
import net.minecraft.network.SplitterHandler;
import net.minecraft.server.ServerNetworkIo;
import net.minecraft.server.network.ServerHandshakeNetworkHandler;

class class_2104 extends ChannelInitializer {
    class_2104(ServerNetworkIo var1) {
        this.field_8908 = var1;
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
            .addLast("legacy_query", new LegacyQueryHandler(this.field_8908))
            .addLast("splitter", new SplitterHandler())
            .addLast("decoder", new DecoderHandler(ClientConnection.field_8425))
            .addLast("prepender", new SizePrepender())
            .addLast("encoder", new PacketEncoder(ClientConnection.field_8425));
        ClientConnection var2 = new ClientConnection(false);
        ServerNetworkIo.method_8144(this.field_8908).add(var2);
        var1.pipeline().addLast("packet_handler", var2);
        var2.setPacketListener(new ServerHandshakeNetworkHandler(ServerNetworkIo.method_8146(this.field_8908), var2));
    }
}

