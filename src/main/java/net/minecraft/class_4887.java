package net.minecraft;

import io.netty.channel.Channel;
import io.netty.channel.ChannelException;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.handler.timeout.ReadTimeoutHandler;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.DecoderHandler;
import net.minecraft.network.NetworkSide;
import net.minecraft.network.PacketEncoder;
import net.minecraft.network.SizePrepender;
import net.minecraft.network.SplitterHandler;

@Environment(EnvType.CLIENT)
final class class_4887 extends ChannelInitializer {
    class_4887(ClientConnection var1) {
        this.field_11564 = var1;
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
            .addLast("decoder", new DecoderHandler(NetworkSide.CLIENTBOUND))
            .addLast("prepender", new SizePrepender())
            .addLast("encoder", new PacketEncoder(NetworkSide.SERVERBOUND))
            .addLast("packet_handler", this.field_11564);
    }
}

