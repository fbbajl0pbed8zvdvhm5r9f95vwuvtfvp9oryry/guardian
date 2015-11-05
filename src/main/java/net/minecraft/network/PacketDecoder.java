package net.minecraft.network;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import java.io.IOException;
import java.util.List;
import net.minecraft.network.packet.Packet;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;

public class PacketDecoder extends ByteToMessageDecoder {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Marker MARKER = MarkerManager.getMarker("PACKET_RECEIVED", Connection.MARKER_NETWORK_PACKETS);
    private final PacketFlow flow;

    public PacketDecoder(PacketFlow packetFlow) {
        this.flow = packetFlow;
    }

    @Override
    protected void decode(ChannelHandlerContext channelHandlerContext, ByteBuf byteBuf, List<Object> list) throws Exception {
        if (byteBuf.readableBytes() != 0) {
            PacketByteBuf packetByteBuf = new PacketByteBuf(byteBuf);
            int i = packetByteBuf.readVarInt();
            Packet<?> packet = channelHandlerContext.channel().attr(Connection.PROTOCOL).get().createPacket(this.flow, i);
            if (packet == null) {
                throw new IOException("Bad packet id " + i);
            }

            packet.read(packetByteBuf);
            if (packetByteBuf.readableBytes() > 0) {
                throw new IOException(
                    "Packet "
                        + channelHandlerContext.channel().attr(Connection.PROTOCOL).get().getId()
                        + "/"
                        + i
                        + " ("
                        + packet.getClass().getSimpleName()
                        + ") was larger than I expected, found "
                        + packetByteBuf.readableBytes()
                        + " bytes extra whilst reading packet "
                        + i
                );
            }

            list.add(packet);
            if (LOGGER.isDebugEnabled()) {
                LOGGER.debug(MARKER, " IN: [{}:{}] {}", channelHandlerContext.channel().attr(Connection.PROTOCOL).get(), i, packet.getClass().getName());
            }
        }
    }
}

