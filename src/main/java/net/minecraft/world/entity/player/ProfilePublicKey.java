package net.minecraft.world.entity.player;

import com.google.common.base.Strings;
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
import net.minecraft.util.Crypt;
import net.minecraft.util.CryptException;
import net.minecraft.util.ExtraCodecs;

public record ProfilePublicKey(Data data, PublicKey key) {
    public static final Codec<ProfilePublicKey> TRUSTED_CODEC;
    private static final String PROFILE_PROPERTY_KEY = "publicKey";

    public ProfilePublicKey(Data data, PublicKey publicKey) {
        this.data = data;
        this.key = publicKey;
    }

    public static ProfilePublicKey parseTrusted(Data data) throws CryptException {
        return new ProfilePublicKey(data, data.parsedKey());
    }

    public static ProfilePublicKey parseAndValidate(MinecraftSessionService minecraftSessionService, Data data) throws InsecurePublicKeyException, CryptException {
        if (Strings.isNullOrEmpty(data.key())) {
            throw new InsecurePublicKeyException.MissingException();
        } else if (data.hasExpired()) {
            throw new InsecurePublicKeyException.InvalidException("Expired profile public key");
        } else {
            String string = minecraftSessionService.getSecurePropertyValue(data.signedProperty());
            if (!data.signedPropertyValue().equals(string)) {
                throw new InsecurePublicKeyException.InvalidException("Invalid profile public key signature");
            } else {
                return parseTrusted(data);
            }
        }
    }

    public Signature verifySignature() throws CryptException {
        try {
            Signature signature = Signature.getInstance("SHA256withRSA");
            signature.initVerify(this.key);
            return signature;
        } catch (GeneralSecurityException var2) {
            throw new CryptException(var2);
        }
    }

    public Data data() {
        return this.data;
    }

    public PublicKey key() {
        return this.key;
    }

    static {
        TRUSTED_CODEC = ProfilePublicKey.Data.CODEC.comapFlatMap((data) -> {
            try {
                return DataResult.success(parseTrusted(data));
            } catch (CryptException var2) {
                return DataResult.error("Malformed public key");
            }
        }, ProfilePublicKey::data);
    }

    public static record Data(Instant expiresAt, String key, String signature) {
        public static final Codec<Data> CODEC = RecordCodecBuilder.create((instance) -> {
            return instance.group(ExtraCodecs.INSTANT_ISO8601.fieldOf("expires_at").forGetter(Data::expiresAt), Codec.STRING.fieldOf("key").forGetter(Data::key), Codec.STRING.fieldOf("signature").forGetter(Data::signature)).apply(instance, (Function3)(Data::new));
        });

        public Data(Instant instant, String string, String string2) {
            this.expiresAt = instant;
            this.key = string;
            this.signature = string2;
        }

        public Property signedProperty() {
            return new Property("publicKey", this.signedPropertyValue(), this.signature);
        }

        public String signedPropertyValue() {
            long var10000 = this.expiresAt.toEpochMilli();
            return "" + var10000 + this.key;
        }

        public PublicKey parsedKey() throws CryptException {
            return Crypt.stringToRsaPublicKey(this.key);
        }

        public boolean hasExpired() {
            return this.expiresAt.isBefore(Instant.now());
        }

        public Instant expiresAt() {
            return this.expiresAt;
        }

        public String key() {
            return this.key;
        }

        public String signature() {
            return this.signature;
        }
    }
}

