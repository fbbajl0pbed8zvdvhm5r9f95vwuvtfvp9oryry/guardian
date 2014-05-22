package net.minecraft.network.packet.c2s.login;

import java.security.PrivateKey;
import java.security.PublicKey;
import javax.crypto.SecretKey;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.encryption.EncryptionUtils;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerLoginPacketHandler;

public class KeyC2SPacket implements Packet {
    private byte[] reply = new byte[0];
    private byte[] nonce = new byte[0];

    public KeyC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public KeyC2SPacket(SecretKey var1, PublicKey var2, byte[] var3) {
        this.reply = EncryptionUtils.encrypt(var2, var1.getEncoded());
        this.nonce = EncryptionUtils.encrypt(var2, var3);
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.reply = var1.readByteArray();
        this.nonce = var1.readByteArray();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeByteArray(this.reply);
        var1.writeByteArray(this.nonce);
    }

    public void handle(ServerLoginPacketHandler var1) {
        var1.handleKey(this);
    }

    public SecretKey getSecretKey(PrivateKey var1) {
        return EncryptionUtils.decryptSecretKey(var1, this.reply);
    }

    public byte[] getNonce(PrivateKey var1) {
        return var1 == null ? this.nonce : EncryptionUtils.decrypt(var1, this.nonce);
    }
}

