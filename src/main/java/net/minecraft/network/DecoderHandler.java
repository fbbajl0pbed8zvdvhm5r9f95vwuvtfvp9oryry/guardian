package net.minecraft.network;

import com.google.common.collect.BiMap;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import java.io.IOException;
import java.util.List;
import net.minecraft.class_1968;
import net.minecraft.util.PacketByteBuf;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;

public class DecoderHandler extends ByteToMessageDecoder {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Marker MARKER = MarkerManager.getMarker("PACKET_RECEIVED", ClientConnection.MARKER_NETWORK_PACKETS);
    private final class_1968 field_8468;

    public DecoderHandler(class_1968 var1) {
        this.field_8468 = var1;
    }

    @Override
    protected void decode(ChannelHandlerContext var1, ByteBuf var2, List var3) {
        int var4 = var2.readableBytes();
        if (var4 != 0) {
            PacketByteBuf var5 = new PacketByteBuf(var2);
            int var6 = var5.readVarInt();
            Packet var7 = Packet.create(var1.channel().<BiMap>attr(ClientConnection.ATTR_RECEIVABLE_PACKETS).get(), var6);
            if (var7 == null) {
                throw new IOException("Bad packet id " + var6);
            }

            var7.read(var5);
            if (var5.readableBytes() > 0) {
                throw new IOException("Packet was larger than I expected, found " + var5.readableBytes() + " bytes extra whilst reading packet " + var6);
            }

            var3.add(var7);
            this.field_8468.method_7430(var6, var4);
            if (LOGGER.isDebugEnabled()) {
                LOGGER.debug(
                    MARKER,
                    " IN: [{}:{}] {}[{}]",
                    var1.channel().attr(ClientConnection.ATTR_KEY_PROTOCOL).get(),
                    var6,
                    var7.getClass().getName(),
                    var7.dataToString()
                );
            }
        }
    }
}

