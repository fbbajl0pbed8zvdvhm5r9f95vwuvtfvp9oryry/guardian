package net.minecraft.network;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;
import java.io.IOException;
import net.minecraft.network.packet.s2c.play.PlayerSpawnS2CPacket;
import net.minecraft.util.PacketByteBuf;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;

public class PacketEncoder extends MessageToByteEncoder {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Marker MARKER = MarkerManager.getMarker("PACKET_SENT", ClientConnection.MARKER_NETWORK_PACKETS);
    private final NetworkSide side;

    public PacketEncoder(NetworkSide var1) {
        this.side = var1;
    }

    protected void encode(ChannelHandlerContext var1, Packet var2, ByteBuf var3) {
        Integer var4 = var1.channel().<NetworkState>attr(ClientConnection.ATTR_KEY_PROTOCOL).get().getRawId(this.side, var2);
        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug(MARKER, "OUT: [{}:{}] {}", var1.channel().attr(ClientConnection.ATTR_KEY_PROTOCOL).get(), var4, var2.getClass().getName());
        }

        if (var4 == null) {
            throw new IOException("Can't serialize unregistered packet");
        }

        PacketByteBuf var5 = new PacketByteBuf(var3);
        var5.writeVarInt(var4);

        try {
            if (var2 instanceof PlayerSpawnS2CPacket) {
                var2 = var2;
            }

            var2.write(var5);
        } catch (Throwable var7) {
            LOGGER.error(var7);
        }
    }
}

