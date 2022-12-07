package net.minecraft.network.protocol.login;

import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.Arrays;
import javax.crypto.SecretKey;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.util.Crypt;
import net.minecraft.util.CryptException;

public class ServerboundKeyPacket implements Packet<ServerLoginPacketListener> {
    private final byte[] keybytes;
    private final byte[] encryptedChallenge;

    public ServerboundKeyPacket(SecretKey secretKey, PublicKey publicKey, byte[] challenge) throws CryptException {
        this.keybytes = Crypt.encryptUsingKey(publicKey, secretKey.getEncoded());
        this.encryptedChallenge = Crypt.encryptUsingKey(publicKey, challenge);
    }

    public ServerboundKeyPacket(FriendlyByteBuf buffer) {
        this.keybytes = buffer.readByteArray();
        this.encryptedChallenge = buffer.readByteArray();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeByteArray(this.keybytes);
        buffer.writeByteArray(this.encryptedChallenge);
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

    public boolean isChallengeValid(byte[] bs, PrivateKey privateKey) {
        try {
            return Arrays.equals(bs, Crypt.decryptUsingKey(privateKey, this.encryptedChallenge));
        } catch (CryptException cryptException) {
            return false;
        }
    }
}

