package net.minecraft.world.entity.player;

import com.mojang.authlib.minecraft.InsecurePublicKeyException;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.authlib.properties.Property;
import com.mojang.datafixers.util.Function3;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.security.GeneralSecurityException;
import java.security.PublicKey;
import java.security.Signature;
import java.time.Instant;
import java.util.Base64;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.Crypt;
import net.minecraft.util.CryptException;
import net.minecraft.util.ExtraCodecs;

public record ProfilePublicKey(Data data) {
    public static final Codec<ProfilePublicKey> TRUSTED_CODEC;
    private static final String PROFILE_PROPERTY_KEY = "publicKey";

    public ProfilePublicKey(Data data) {
        this.data = data;
    }

    public static ProfilePublicKey createTrusted(Data data) throws CryptException {
        return new ProfilePublicKey(data);
    }

    public static ProfilePublicKey createValidated(MinecraftSessionService minecraftSessionService, Data data) throws InsecurePublicKeyException, CryptException {
        if (data.hasExpired()) {
            throw new InsecurePublicKeyException.InvalidException("Expired profile public key");
        } else {
            String string = minecraftSessionService.getSecurePropertyValue(data.signedKeyProperty());
            if (!data.signedKeyPropertyValue().equals(string)) {
                throw new InsecurePublicKeyException.InvalidException("Invalid profile public key signature");
            } else {
                return createTrusted(data);
            }
        }
    }

    public Signature verifySignature() throws CryptException {
        try {
            Signature signature = Signature.getInstance("SHA256withRSA");
            signature.initVerify(this.data.key());
            return signature;
        } catch (GeneralSecurityException var2) {
            throw new CryptException(var2);
        }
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

        Property signedKeyProperty() {
            String string = Base64.getEncoder().encodeToString(this.keySignature);
            return new Property("publicKey", this.signedKeyPropertyValue(), string);
        }

        String signedKeyPropertyValue() {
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

