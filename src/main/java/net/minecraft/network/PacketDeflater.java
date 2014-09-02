package net.minecraft.network;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;
import java.util.zip.Deflater;
import net.minecraft.util.PacketByteBuf;

public class PacketDeflater extends MessageToByteEncoder {
    private final byte[] deflateBuffer = new byte[8192];
    private final Deflater deflater;
    private int compressionThreshold;

    public PacketDeflater(int var1) {
        this.compressionThreshold = var1;
        this.deflater = new Deflater();
    }

    protected void encode(ChannelHandlerContext var1, ByteBuf var2, ByteBuf var3) {
        int var4 = var2.readableBytes();
        PacketByteBuf var5 = new PacketByteBuf(var3);
        if (var4 < this.compressionThreshold) {
            var5.writeVarInt(0);
            var5.writeBytes(var2);
        } else {
            byte[] var6 = new byte[var4];
            var2.readBytes(var6);
            var5.writeVarInt(var6.length);
            this.deflater.setInput(var6, 0, var4);
            this.deflater.finish();

            while (!this.deflater.finished()) {
                int var7 = this.deflater.deflate(this.deflateBuffer);
                var5.writeBytes(this.deflateBuffer, 0, var7);
            }

            this.deflater.reset();
        }
    }

    public void setCompressionThreshold(int var1) {
        this.compressionThreshold = var1;
    }
}

