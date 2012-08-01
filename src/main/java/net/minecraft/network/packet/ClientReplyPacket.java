package net.minecraft.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.security.PrivateKey;
import java.security.PublicKey;
import javax.crypto.SecretKey;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketHandler;
import net.minecraft.network.encryption.EncryptionUtils;

public class ClientReplyPacket extends Packet {
    private byte[] reply = new byte[0];
    private byte[] nonce = new byte[0];
    private SecretKey key;

    public ClientReplyPacket() {
    }

    @Environment(EnvType.CLIENT)
    public ClientReplyPacket(SecretKey var1, PublicKey var2, byte[] var3) {
        this.key = var1;
        this.reply = EncryptionUtils.encrypt(var2, var1.getEncoded());
        this.nonce = EncryptionUtils.encrypt(var2, var3);
    }

    @Override
    public void read(DataInputStream var1) {
        this.reply = readData(var1);
        this.nonce = readData(var1);
    }

    @Override
    public void write(DataOutputStream var1) {
        writeData(var1, this.reply);
        writeData(var1, this.nonce);
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handleClientReply(this);
    }

    @Override
    public int getSize() {
        return 2 + this.reply.length + 2 + this.nonce.length;
    }

    public SecretKey getSecretKey(PrivateKey var1) {
        return var1 == null ? this.key : (this.key = EncryptionUtils.decryptSecretKey(var1, this.reply));
    }

    public SecretKey getSecretKey() {
        return this.getSecretKey(null);
    }

    public byte[] getNonce(PrivateKey var1) {
        return var1 == null ? this.nonce : EncryptionUtils.decrypt(var1, this.nonce);
    }
}

