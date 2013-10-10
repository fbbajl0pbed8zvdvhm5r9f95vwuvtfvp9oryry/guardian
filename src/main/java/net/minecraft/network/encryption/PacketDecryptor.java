package net.minecraft.network.encryption;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageDecoder;
import java.util.List;
import javax.crypto.Cipher;

public class PacketDecryptor extends MessageToMessageDecoder {
    private final PacketEncryptionManager manager;

    public PacketDecryptor(Cipher var1) {
        this.manager = new PacketEncryptionManager(var1);
    }

    protected void decode(ChannelHandlerContext var1, ByteBuf var2, List var3) {
        var3.add(this.manager.decrypt(var1, var2));
    }
}

