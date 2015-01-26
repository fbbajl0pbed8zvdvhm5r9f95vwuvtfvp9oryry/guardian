package net.minecraft.network;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;
import java.util.zip.Deflater;

public class CompressionEncoder extends MessageToByteEncoder<ByteBuf> {
    private final byte[] buffer = new byte[8192];
    private final Deflater deflator;
    private int threshold;

    public CompressionEncoder(int i) {
        this.threshold = i;
        this.deflator = new Deflater();
    }

    protected void encode(ChannelHandlerContext channelHandlerContext, ByteBuf byteBuf, ByteBuf byteBuf2) throws Exception {
        int i = byteBuf.readableBytes();
        PacketByteBuf packetByteBuf = new PacketByteBuf(byteBuf2);
        if (i < this.threshold) {
            packetByteBuf.writeVarInt(0);
            packetByteBuf.writeBytes(byteBuf);
        } else {
            byte[] bs = new byte[i];
            byteBuf.readBytes(bs);
            packetByteBuf.writeVarInt(bs.length);
            this.deflator.setInput(bs, 0, i);
            this.deflator.finish();

            while (!this.deflator.finished()) {
                int j = this.deflator.deflate(this.buffer);
                packetByteBuf.writeBytes(this.buffer, 0, j);
            }

            this.deflator.reset();
        }
    }

    public void setThreshold(int i) {
        this.threshold = i;
    }
}

