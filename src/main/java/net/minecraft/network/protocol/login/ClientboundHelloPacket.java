package net.minecraft.network.protocol.login;

import java.security.PublicKey;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.util.Crypt;
import net.minecraft.util.CryptException;

public class ClientboundHelloPacket implements Packet<ClientLoginPacketListener> {
    private final String serverId;
    private final byte[] publicKey;
    private final byte[] challenge;

    public ClientboundHelloPacket(String serverId, byte[] publicKey, byte[] challenge) {
        this.serverId = serverId;
        this.publicKey = publicKey;
        this.challenge = challenge;
    }

    public ClientboundHelloPacket(FriendlyByteBuf buffer) {
        this.serverId = buffer.readUtf(20);
        this.publicKey = buffer.readByteArray();
        this.challenge = buffer.readByteArray();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeUtf(this.serverId);
        buffer.writeByteArray(this.publicKey);
        buffer.writeByteArray(this.challenge);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientLoginPacketListener handler) {
        handler.handleHello(this);
    }

    public String getServerId() {
        return this.serverId;
    }

    public PublicKey getPublicKey() throws CryptException {
        return Crypt.byteToPublicKey(this.publicKey);
    }

    public byte[] getChallenge() {
        return this.challenge;
    }
}

