package net.minecraft.network.packet.c2s.login;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.security.PrivateKey;
import java.security.PublicKey;
import javax.crypto.SecretKey;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.NetworkEncryptionUtils;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;

public class LoginKeyC2SPacket extends Packet {
    private byte[] encryptedSecretKey = new byte[0];
    private byte[] encryptedNonce = new byte[0];
    private SecretKey field_2639;

    public LoginKeyC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public LoginKeyC2SPacket(SecretKey var1, PublicKey var2, byte[] var3) {
        this.field_2639 = var1;
        this.encryptedSecretKey = NetworkEncryptionUtils.encrypt(var2, var1.getEncoded());
        this.encryptedNonce = NetworkEncryptionUtils.encrypt(var2, var3);
    }

    @Override
    public void readFrom(DataInputStream var1) {
        this.encryptedSecretKey = method_1840(var1);
        this.encryptedNonce = method_1840(var1);
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        method_1836(var1, this.encryptedSecretKey);
        method_1836(var1, this.encryptedNonce);
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onKey(this);
    }

    @Override
    public int getSize() {
        return 2 + this.encryptedSecretKey.length + 2 + this.encryptedNonce.length;
    }

    public SecretKey method_1935(PrivateKey var1) {
        return var1 == null ? this.field_2639 : (this.field_2639 = NetworkEncryptionUtils.decryptSecretKey(var1, this.encryptedSecretKey));
    }

    public SecretKey method_1937() {
        return this.method_1935(null);
    }

    public byte[] decryptNonce(PrivateKey var1) {
        return var1 == null ? this.encryptedNonce : NetworkEncryptionUtils.decrypt(var1, this.encryptedNonce);
    }
}

