package net.minecraft.network.encryption;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import javax.crypto.Cipher;

public class PacketEncryptionManager {
    private final Cipher cipher;
    private byte[] conversionBuffer = new byte[0];
    private byte[] encryptionBuffer = new byte[0];

    protected PacketEncryptionManager(Cipher var1) {
        this.cipher = var1;
    }

    private byte[] toByteArray(ByteBuf var1) {
        int var2 = var1.readableBytes();
        if (this.conversionBuffer.length < var2) {
            this.conversionBuffer = new byte[var2];
        }

        var1.readBytes(this.conversionBuffer, 0, var2);
        return this.conversionBuffer;
    }

    protected ByteBuf decrypt(ChannelHandlerContext var1, ByteBuf var2) {
        int var3 = var2.readableBytes();
        byte[] var4 = this.toByteArray(var2);
        ByteBuf var5 = var1.alloc().heapBuffer(this.cipher.getOutputSize(var3));
        var5.writerIndex(this.cipher.update(var4, 0, var3, var5.array(), var5.arrayOffset()));
        return var5;
    }

    protected void encrypt(ByteBuf var1, ByteBuf var2) {
        int var3 = var1.readableBytes();
        byte[] var4 = this.toByteArray(var1);
        int var5 = this.cipher.getOutputSize(var3);
        if (this.encryptionBuffer.length < var5) {
            this.encryptionBuffer = new byte[var5];
        }

        var2.writeBytes(this.encryptionBuffer, 0, this.cipher.update(var4, 0, var3, this.encryptionBuffer));
    }
}

