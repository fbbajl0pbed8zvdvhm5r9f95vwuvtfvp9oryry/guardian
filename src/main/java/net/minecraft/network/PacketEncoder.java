package net.minecraft.network;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;
import java.io.IOException;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.AddPlayerS2CPacket;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;

public class PacketEncoder extends MessageToByteEncoder {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Marker MARKER = MarkerManager.getMarker("PACKET_SENT").addParents(Connection.MARKER_NETWORK_PACKETS);
    private final PacketFlow flow;

    public PacketEncoder(PacketFlow var1) {
        this.flow = var1;
    }

    protected void encode(ChannelHandlerContext var1, Packet var2, ByteBuf var3) {
        Integer var4 = var1.channel().<NetworkProtocol>attr(Connection.PROTOCOL).get().getPacketId(this.flow, var2);
        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug(MARKER, "OUT: [{}:{}] {}", var1.channel().attr(Connection.PROTOCOL).get(), var4, var2.getClass().getName());
        }

        if (var4 == null) {
            throw new IOException("Can't serialize unregistered packet");
        }

        PacketByteBuf var5 = new PacketByteBuf(var3);
        var5.writeVarInt(var4);

        try {
            if (var2 instanceof AddPlayerS2CPacket) {
                var2 = var2;
            }

            var2.write(var5);
        } catch (Throwable var7) {
            LOGGER.error(var7);
        }
    }
}

