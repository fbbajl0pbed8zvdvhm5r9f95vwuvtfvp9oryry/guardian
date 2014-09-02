package net.minecraft.network.packet.s2c.login;

import java.security.PublicKey;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.NetworkEncryptionUtils;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientLoginPacketListener;
import net.minecraft.util.PacketByteBuf;

public class LoginHelloS2CPacket implements Packet {
    private String serverId;
    private PublicKey publicKey;
    private byte[] nonce;

    public LoginHelloS2CPacket() {
    }

    public LoginHelloS2CPacket(String var1, PublicKey var2, byte[] var3) {
        this.serverId = var1;
        this.publicKey = var2;
        this.nonce = var3;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.serverId = var1.readString(20);
        this.publicKey = NetworkEncryptionUtils.readEncodedPublicKey(var1.readByteArray());
        this.nonce = var1.readByteArray();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeString(this.serverId);
        var1.writeByteArray(this.publicKey.getEncoded());
        var1.writeByteArray(this.nonce);
    }

    public void apply(ClientLoginPacketListener var1) {
        var1.onHello(this);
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

