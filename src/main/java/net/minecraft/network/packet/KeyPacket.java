package net.minecraft.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.security.PublicKey;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketHandler;
import net.minecraft.network.encryption.EncryptionUtils;

public class KeyPacket extends Packet {
    private String key;
    private PublicKey publicKey;
    private byte[] nonce = new byte[0];

    public KeyPacket() {
    }

    public KeyPacket(String var1, PublicKey var2, byte[] var3) {
        this.key = var1;
        this.publicKey = var2;
        this.nonce = var3;
    }

    @Override
    public void read(DataInputStream var1) {
        this.key = readString(var1, 20);
        this.publicKey = EncryptionUtils.generatePublicKey(readData(var1));
        this.nonce = readData(var1);
    }

    @Override
    public void write(DataOutputStream var1) {
        writeString(this.key, var1);
        writeData(var1, this.publicKey.getEncoded());
        writeData(var1, this.nonce);
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handleKey(this);
    }

    @Override
    public int getSize() {
        return 2 + this.key.length() * 2 + 2 + this.publicKey.getEncoded().length + 2 + this.nonce.length;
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

