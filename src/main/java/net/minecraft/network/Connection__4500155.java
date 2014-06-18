package net.minecraft.network;

import io.netty.channel.Channel;
import io.netty.channel.ChannelException;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.handler.timeout.ReadTimeoutHandler;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class Connection__4500155 extends ChannelInitializer {
    Connection__4500155(Connection var1) {
        this.f_8748569 = var1;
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
            .addLast("timeout", new ReadTimeoutHandler(20))
            .addLast("splitter", new SplitterHandler())
            .addLast("decoder", new PacketDecoder(PacketFlow.CLIENTBOUND))
            .addLast("prepender", new SizePrepender())
            .addLast("encoder", new PacketEncoder(PacketFlow.SERVERBOUND))
            .addLast("packet_handler", this.f_8748569);
    }
}

