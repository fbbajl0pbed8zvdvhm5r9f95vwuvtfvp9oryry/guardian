package net.minecraft.network;

import com.mojang.logging.LogUtils;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import java.io.IOException;
import java.util.List;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.util.profiling.jfr.JvmProfiler;
import org.slf4j.Logger;

/**
 * Main netty packet decoder. Reads the packet ID as a VarInt and creates the corresponding packet
 * based on the current {@link ConnectionProtocol}.
 */
public class PacketDecoder extends ByteToMessageDecoder {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final PacketFlow flow;

    public PacketDecoder(PacketFlow flow) {
        this.flow = flow;
    }

    @Override
    protected void decode(ChannelHandlerContext context, ByteBuf in, List<Object> out) throws Exception {
        int i = in.readableBytes();
        if (i != 0) {
            FriendlyByteBuf friendlyByteBuf = new FriendlyByteBuf(in);
            int j = friendlyByteBuf.readVarInt();
            Packet<?> packet = context.channel().attr(Connection.ATTRIBUTE_PROTOCOL).get().createPacket(this.flow, j, friendlyByteBuf);
            if (packet == null) {
                throw new IOException("Bad packet id " + j);
            }

            int k = context.channel().attr(Connection.ATTRIBUTE_PROTOCOL).get().getId();
            JvmProfiler.INSTANCE.onPacketReceived(k, j, context.channel().remoteAddress(), i);
            if (friendlyByteBuf.readableBytes() > 0) {
                throw new IOException(
                    "Packet "
                        + context.channel().attr(Connection.ATTRIBUTE_PROTOCOL).get().getId()
                        + "/"
                        + j
                        + " ("
                        + packet.getClass().getSimpleName()
                        + ") was larger than I expected, found "
                        + friendlyByteBuf.readableBytes()
                        + " bytes extra whilst reading packet "
                        + j
                );
            }

            out.add(packet);
            if (LOGGER.isDebugEnabled()) {
                LOGGER.debug(
                    Connection.PACKET_RECEIVED_MARKER,
                    " IN: [{}:{}] {}",
                    context.channel().attr(Connection.ATTRIBUTE_PROTOCOL).get(),
                    j,
                    packet.getClass().getName()
                );
            }
        }
    }
}

