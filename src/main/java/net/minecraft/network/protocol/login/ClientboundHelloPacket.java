package net.minecraft.network.protocol.login;

import java.io.IOException;
import java.security.PublicKey;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.util.Crypt;
import net.minecraft.util.CryptException;

public class ClientboundHelloPacket implements Packet<ClientLoginPacketListener> {
    private String serverId;
    private byte[] publicKey;
    private byte[] nonce;

    public ClientboundHelloPacket() {
    }

    public ClientboundHelloPacket(String serverId, byte[] publicKey, byte[] nonce) {
        this.serverId = serverId;
        this.publicKey = publicKey;
        this.nonce = nonce;
    }

    @Override
    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.serverId = friendlyByteBuf.readUtf(20);
        this.publicKey = friendlyByteBuf.readByteArray();
        this.nonce = friendlyByteBuf.readByteArray();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) throws IOException {
        buffer.writeUtf(this.serverId);
        buffer.writeByteArray(this.publicKey);
        buffer.writeByteArray(this.nonce);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientLoginPacketListener handler) {
        handler.handleHello(this);
    }

    @Environment(EnvType.CLIENT)
    public String getServerId() {
        return this.serverId;
    }

    @Environment(EnvType.CLIENT)
    public PublicKey getPublicKey() throws CryptException {
        return Crypt.byteToPublicKey(this.publicKey);
    }

    @Environment(EnvType.CLIENT)
    public byte[] getNonce() {
        return this.nonce;
    }
}

