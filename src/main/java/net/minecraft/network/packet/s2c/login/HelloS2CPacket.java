package net.minecraft.network.packet.s2c.login;

import java.security.PublicKey;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientLoginPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.encryption.EncryptionUtils;
import net.minecraft.network.packet.Packet;

public class HelloS2CPacket extends Packet {
    private String key;
    private PublicKey publicKey;
    private byte[] nonce;

    public HelloS2CPacket() {
    }

    public HelloS2CPacket(String var1, PublicKey var2, byte[] var3) {
        this.key = var1;
        this.publicKey = var2;
        this.nonce = var3;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.key = var1.readString(20);
        this.publicKey = EncryptionUtils.generatePublicKey(readByteArray(var1));
        this.nonce = readByteArray(var1);
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeString(this.key);
        writeByteArray(var1, this.publicKey.getEncoded());
        writeByteArray(var1, this.nonce);
    }

    public void handle(ClientLoginPacketHandler var1) {
        var1.handleHello(this);
    }

    @Environment(EnvType.CLIENT)
    public String getServerKey() {
        return this.key;
    }

    @Environment(EnvType.CLIENT)
    public PublicKey getPublicKey() {
        return this.publicKey;
    }

    @Environment(EnvType.CLIENT)
    public byte[] getNonce() {
        return this.nonce;
    }
}

