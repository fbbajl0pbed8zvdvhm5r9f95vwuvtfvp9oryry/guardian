package net.minecraft.network.encryption;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;
import javax.crypto.Cipher;

public class PacketEncryptor extends MessageToByteEncoder {
    private final PacketEncryptionManager encryptionManager;

    public PacketEncryptor(Cipher var1) {
        this.encryptionManager = new PacketEncryptionManager(var1);
    }

    protected void encode(ChannelHandlerContext var1, ByteBuf var2, ByteBuf var3) {
        this.encryptionManager.encrypt(var2, var3);
    }
}

