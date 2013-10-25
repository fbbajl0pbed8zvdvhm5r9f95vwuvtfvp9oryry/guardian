package net.minecraft.network;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;
import net.minecraft.util.PacketByteBuf;

public class SizePrepender extends MessageToByteEncoder {
    protected void encode(ChannelHandlerContext var1, ByteBuf var2, ByteBuf var3) {
        int var4 = var2.readableBytes();
        int var5 = PacketByteBuf.getVarIntSizeBytes(var4);
        if (var5 > 3) {
            throw new IllegalArgumentException("unable to fit " + var4 + " into " + 3);
        }

        PacketByteBuf var6 = new PacketByteBuf(var3);
        var6.ensureWritable(var5 + var4);
        var6.writeVarInt(var4);
        var6.writeBytes(var2, var2.readerIndex(), var4);
    }
}

