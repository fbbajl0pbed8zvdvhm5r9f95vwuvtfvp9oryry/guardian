package net.minecraft.network.protocol.login;

import java.io.IOException;
import java.security.PrivateKey;
import java.security.PublicKey;
import javax.crypto.SecretKey;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.util.Crypt;
import net.minecraft.util.CryptException;

public class ServerboundKeyPacket implements Packet<ServerLoginPacketListener> {
    private byte[] keybytes = new byte[0];
    private byte[] nonce = new byte[0];

    public ServerboundKeyPacket() {
    }

    @Environment(EnvType.CLIENT)
    public ServerboundKeyPacket(SecretKey secretKey, PublicKey publicKey, byte[] nonce) throws CryptException {
        this.keybytes = Crypt.encryptUsingKey(publicKey, secretKey.getEncoded());
        this.nonce = Crypt.encryptUsingKey(publicKey, nonce);
    }

    @Override
    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.keybytes = friendlyByteBuf.readByteArray();
        this.nonce = friendlyByteBuf.readByteArray();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) throws IOException {
        buffer.writeByteArray(this.keybytes);
        buffer.writeByteArray(this.nonce);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ServerLoginPacketListener handler) {
        handler.handleKey(this);
    }

    public SecretKey getSecretKey(PrivateKey key) throws CryptException {
        return Crypt.decryptByteToSecretKey(key, this.keybytes);
    }

    public byte[] getNonce(PrivateKey key) throws CryptException {
        return Crypt.decryptUsingKey(key, this.nonce);
    }
}

