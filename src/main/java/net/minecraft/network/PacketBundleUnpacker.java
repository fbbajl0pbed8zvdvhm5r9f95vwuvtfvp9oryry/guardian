package net.minecraft.network;

import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.EncoderException;
import io.netty.handler.codec.MessageToMessageEncoder;
import java.util.List;
import net.minecraft.network.protocol.BundlerInfo;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;

public class PacketBundleUnpacker extends MessageToMessageEncoder<Packet<?>> {
    private final PacketFlow flow;

    public PacketBundleUnpacker(PacketFlow flow) {
        this.flow = flow;
    }

    protected void encode(ChannelHandlerContext context, Packet<?> packet, List<Object> list) throws Exception {
        BundlerInfo.Provider provider = context.channel().attr(BundlerInfo.BUNDLER_PROVIDER).get();
        if (provider == null) {
            throw new EncoderException("Bundler not configured: " + packet);
        }

        provider.getBundlerInfo(this.flow).unbundlePacket(packet, list::add);
    }
}

