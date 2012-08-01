package net.minecraft.network.packet.s2c.login;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.security.PublicKey;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.NetworkEncryptionUtils;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;

public class LoginHelloS2CPacket extends Packet {
    private String serverId;
    private PublicKey publicKey;
    private byte[] nonce = new byte[0];

    public LoginHelloS2CPacket() {
    }

    public LoginHelloS2CPacket(String var1, PublicKey var2, byte[] var3) {
        this.serverId = var1;
        this.publicKey = var2;
        this.nonce = var3;
    }

    @Override
    public void readFrom(DataInputStream var1) {
        this.serverId = getString(var1, 20);
        this.publicKey = NetworkEncryptionUtils.readEncodedPublicKey(method_1840(var1));
        this.nonce = method_1840(var1);
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        putString(this.serverId, var1);
        method_1836(var1, this.publicKey.getEncoded());
        method_1836(var1, this.nonce);
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onHello(this);
    }

    @Override
    public int getSize() {
        return 2 + this.serverId.length() * 2 + 2 + this.publicKey.getEncoded().length + 2 + this.nonce.length;
    }

    @Environment(EnvType.CLIENT)
    public String getServerId() {
        return this.serverId;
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

