package net.minecraft.network.packet.c2s.login;

import java.security.PrivateKey;
import java.security.PublicKey;
import javax.crypto.SecretKey;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.NetworkEncryptionUtils;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ServerLoginPacketListener;
import net.minecraft.util.PacketByteBuf;

public class LoginKeyC2SPacket extends Packet {
    private byte[] encryptedSecretKey = new byte[0];
    private byte[] encryptedNonce = new byte[0];

    public LoginKeyC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public LoginKeyC2SPacket(SecretKey var1, PublicKey var2, byte[] var3) {
        this.encryptedSecretKey = NetworkEncryptionUtils.encrypt(var2, var1.getEncoded());
        this.encryptedNonce = NetworkEncryptionUtils.encrypt(var2, var3);
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.encryptedSecretKey = readKey(var1);
        this.encryptedNonce = readKey(var1);
    }

    @Override
    public void write(PacketByteBuf var1) {
        writeKey(var1, this.encryptedSecretKey);
        writeKey(var1, this.encryptedNonce);
    }

    public void apply(ServerLoginPacketListener var1) {
        var1.onKey(this);
    }

    public SecretKey decryptSecretKey(PrivateKey var1) {
        return NetworkEncryptionUtils.decryptSecretKey(var1, this.encryptedSecretKey);
    }

    public byte[] decryptNonce(PrivateKey var1) {
        return var1 == null ? this.encryptedNonce : NetworkEncryptionUtils.decrypt(var1, this.encryptedNonce);
    }
}

