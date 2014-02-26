package net.minecraft.network;

import com.google.common.collect.BiMap;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;
import java.io.IOException;
import net.minecraft.class_1968;
import net.minecraft.util.PacketByteBuf;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;

public class PacketEncoder extends MessageToByteEncoder {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Marker MARKER = MarkerManager.getMarker("PACKET_SENT", ClientConnection.MARKER_NETWORK_PACKETS);
    private final class_1968 field_8471;

    public PacketEncoder(class_1968 var1) {
        this.field_8471 = var1;
    }

    protected void encode(ChannelHandlerContext var1, Packet var2, ByteBuf var3) {
        Integer var4 = (Integer)var1.channel().<BiMap>attr(ClientConnection.ATTR_SENDABLE_PACKETS).get().inverse().get(var2.getClass());
        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug(
                MARKER,
                "OUT: [{}:{}] {}[{}]",
                var1.channel().attr(ClientConnection.ATTR_KEY_PROTOCOL).get(),
                var4,
                var2.getClass().getName(),
                var2.dataToString()
            );
        }

        if (var4 == null) {
            throw new IOException("Can't serialize unregistered packet");
        }

        PacketByteBuf var5 = new PacketByteBuf(var3);
        var5.writeVarInt(var4);
        var2.write(var5);
        this.field_8471.method_7433(var4, var5.readableBytes());
    }
}

