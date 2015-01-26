package net.minecraft.network.packet.s2c.login;

import java.io.IOException;
import java.security.PublicKey;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientLoginPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.encryption.EncryptionUtils;
import net.minecraft.network.packet.Packet;

public class HelloS2CPacket implements Packet<ClientLoginPacketHandler> {
    private String key;
    private PublicKey publicKey;
    private byte[] nonce;

    public HelloS2CPacket() {
    }

    public HelloS2CPacket(String string, PublicKey publicKey, byte[] bs) {
        this.key = string;
        this.publicKey = publicKey;
        this.nonce = bs;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.key = packetByteBuf.readString(20);
        this.publicKey = EncryptionUtils.generatePublicKey(packetByteBuf.readByteArray());
        this.nonce = packetByteBuf.readByteArray();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeString(this.key);
        packetByteBuf.writeByteArray(this.publicKey.getEncoded());
        packetByteBuf.writeByteArray(this.nonce);
    }

    public void handle(ClientLoginPacketHandler clientLoginPacketHandler) {
        clientLoginPacketHandler.handleHello(this);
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

