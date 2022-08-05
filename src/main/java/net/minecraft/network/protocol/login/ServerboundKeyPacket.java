package net.minecraft.network.protocol.login;

import com.mojang.datafixers.util.Either;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.Arrays;
import java.util.Optional;
import javax.crypto.SecretKey;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.util.Crypt;
import net.minecraft.util.CryptException;
import net.minecraft.world.entity.player.ProfilePublicKey;

public class ServerboundKeyPacket implements Packet<ServerLoginPacketListener> {
    private final byte[] keybytes;
    private final Either<byte[], Crypt.SaltSignaturePair> nonceOrSaltSignature;

    public ServerboundKeyPacket(SecretKey secretKey, PublicKey publicKey, byte[] nonce) throws CryptException {
        this.keybytes = Crypt.encryptUsingKey(publicKey, secretKey.getEncoded());
        this.nonceOrSaltSignature = Either.left(Crypt.encryptUsingKey(publicKey, nonce));
    }

    public ServerboundKeyPacket(SecretKey secretKey, PublicKey publicKey, long l, byte[] bs) throws CryptException {
        this.keybytes = Crypt.encryptUsingKey(publicKey, secretKey.getEncoded());
        this.nonceOrSaltSignature = Either.right(new Crypt.SaltSignaturePair(l, bs));
    }

    public ServerboundKeyPacket(FriendlyByteBuf buffer) {
        this.keybytes = buffer.readByteArray();
        this.nonceOrSaltSignature = buffer.readEither(FriendlyByteBuf::readByteArray, Crypt.SaltSignaturePair::new);
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeByteArray(this.keybytes);
        buffer.writeEither(this.nonceOrSaltSignature, FriendlyByteBuf::writeByteArray, Crypt.SaltSignaturePair::write);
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

    public boolean isChallengeSignatureValid(byte[] bs, ProfilePublicKey profilePublicKey) {
        return this.nonceOrSaltSignature.map(bsx -> false, saltSignaturePair -> profilePublicKey.createSignatureValidator().validate(output -> {
            output.update(bs);
            output.update(saltSignaturePair.saltAsBytes());
        }, saltSignaturePair.signature()));
    }

    public boolean isNonceValid(byte[] nonce, PrivateKey key) {
        Optional<byte[]> optional = this.nonceOrSaltSignature.left();

        try {
            return optional.isPresent() && Arrays.equals(nonce, Crypt.decryptUsingKey(key, optional.get()));
        } catch (CryptException cryptException) {
            return false;
        }
    }
}

