package net.minecraft.network.packet.c2s.login;

import java.io.IOException;
import java.security.PrivateKey;
import java.security.PublicKey;
import javax.crypto.SecretKey;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.encryption.EncryptionUtils;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerLoginPacketHandler;

public class KeyC2SPacket implements Packet<ServerLoginPacketHandler> {
    private byte[] reply = new byte[0];
    private byte[] nonce = new byte[0];

    public KeyC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public KeyC2SPacket(SecretKey secretKey, PublicKey publicKey, byte[] bs) {
        this.reply = EncryptionUtils.encrypt(publicKey, secretKey.getEncoded());
        this.nonce = EncryptionUtils.encrypt(publicKey, bs);
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.reply = packetByteBuf.readByteArray();
        this.nonce = packetByteBuf.readByteArray();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeByteArray(this.reply);
        packetByteBuf.writeByteArray(this.nonce);
    }

    public void handle(ServerLoginPacketHandler serverLoginPacketHandler) {
        serverLoginPacketHandler.handleKey(this);
    }

    public SecretKey getSecretKey(PrivateKey privateKey) {
        return EncryptionUtils.decryptSecretKey(privateKey, this.reply);
    }

    public byte[] getNonce(PrivateKey privateKey) {
        return privateKey == null ? this.nonce : EncryptionUtils.decrypt(privateKey, this.nonce);
    }
}

