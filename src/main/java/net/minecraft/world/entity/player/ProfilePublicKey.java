package net.minecraft.world.entity.player;

import com.mojang.authlib.minecraft.InsecurePublicKeyException;
import com.mojang.datafixers.util.Function3;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.nio.charset.StandardCharsets;
import java.security.PublicKey;
import java.time.Instant;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.Crypt;
import net.minecraft.util.CryptException;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.SignatureValidator;

public record ProfilePublicKey(Data data) {
    public static final Codec<ProfilePublicKey> TRUSTED_CODEC;

    public ProfilePublicKey(Data data) {
        this.data = data;
    }

    public static ProfilePublicKey createTrusted(Data data) throws CryptException {
        return new ProfilePublicKey(data);
    }

    public static ProfilePublicKey createValidated(SignatureValidator signatureValidator, Data data) throws InsecurePublicKeyException, CryptException {
        if (data.hasExpired()) {
            throw new InsecurePublicKeyException.InvalidException("Expired profile public key");
        } else if (!data.validateSignature(signatureValidator)) {
            throw new InsecurePublicKeyException.InvalidException("Invalid profile public key signature");
        } else {
            return createTrusted(data);
        }
    }

    public SignatureValidator createSignatureValidator() {
        return SignatureValidator.from(this.data.key, "SHA256withRSA");
    }

    public Data data() {
        return this.data;
    }

    static {
        TRUSTED_CODEC = ProfilePublicKey.Data.CODEC.comapFlatMap((data) -> {
            try {
                return DataResult.success(createTrusted(data));
            } catch (CryptException var2) {
                return DataResult.error("Malformed public key");
            }
        }, ProfilePublicKey::data);
    }

    public static record Data(Instant expiresAt, PublicKey key, byte[] keySignature) {
        private static final int MAX_KEY_SIGNATURE_SIZE = 4096;
        public static final Codec<Data> CODEC = RecordCodecBuilder.create((instance) -> {
            return instance.group(ExtraCodecs.INSTANT_ISO8601.fieldOf("expires_at").forGetter(Data::expiresAt), Crypt.PUBLIC_KEY_CODEC.fieldOf("key").forGetter(Data::key), ExtraCodecs.BASE64_STRING.fieldOf("signature").forGetter(Data::keySignature)).apply(instance, (Function3)(Data::new));
        });

        public Data(FriendlyByteBuf friendlyByteBuf) {
            this(friendlyByteBuf.readInstant(), friendlyByteBuf.readPublicKey(), friendlyByteBuf.readByteArray(4096));
        }

        public Data(Instant instant, PublicKey publicKey, byte[] bs) {
            this.expiresAt = instant;
            this.key = publicKey;
            this.keySignature = bs;
        }

        public void write(FriendlyByteBuf friendlyByteBuf) {
            friendlyByteBuf.writeInstant(this.expiresAt);
            friendlyByteBuf.writePublicKey(this.key);
            friendlyByteBuf.writeByteArray(this.keySignature);
        }

        boolean validateSignature(SignatureValidator signatureValidator) {
            return signatureValidator.validate(this.signedPayload().getBytes(StandardCharsets.US_ASCII), this.keySignature);
        }

        private String signedPayload() {
            String string = Crypt.rsaPublicKeyToString(this.key);
            long var10000 = this.expiresAt.toEpochMilli();
            return "" + var10000 + string;
        }

        public boolean hasExpired() {
            return this.expiresAt.isBefore(Instant.now());
        }

        public Instant expiresAt() {
            return this.expiresAt;
        }

        public PublicKey key() {
            return this.key;
        }

        public byte[] keySignature() {
            return this.keySignature;
        }
    }
}

