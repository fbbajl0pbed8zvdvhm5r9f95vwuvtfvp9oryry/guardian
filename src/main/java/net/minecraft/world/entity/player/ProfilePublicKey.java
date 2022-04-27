package net.minecraft.world.entity.player;

import com.google.common.base.Strings;
import com.google.common.collect.Iterables;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.InsecurePublicKeyException;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.authlib.properties.Property;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.security.GeneralSecurityException;
import java.security.PublicKey;
import java.security.Signature;
import java.time.Instant;
import java.util.Optional;
import net.minecraft.util.Crypt;
import net.minecraft.util.CryptException;
import net.minecraft.util.ExtraCodecs;

public record ProfilePublicKey(Instant expiresAt, String keyString, String signature) {
    public static final Codec<ProfilePublicKey> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(ExtraCodecs.INSTANT_ISO8601.fieldOf("expires_at").forGetter(ProfilePublicKey::expiresAt), Codec.STRING.fieldOf("key").forGetter(ProfilePublicKey::keyString), Codec.STRING.fieldOf("signature").forGetter(ProfilePublicKey::signature)).apply(instance, (Function3)(ProfilePublicKey::new));
    });
    private static final String PROFILE_PROPERTY_KEY = "publicKey";

    public ProfilePublicKey(Pair<Instant, String> pair, String string) {
        this((Instant)pair.getFirst(), (String)pair.getSecond(), string);
    }

    public ProfilePublicKey(Instant instant, String string, String string2) {
        this.expiresAt = instant;
        this.keyString = string;
        this.signature = string2;
    }

    public static Optional<ProfilePublicKey> parseFromGameProfile(GameProfile gameProfile) {
        Property property = (Property)Iterables.getFirst(gameProfile.getProperties().get("publicKey"), (Object)null);
        if (property == null) {
            return Optional.empty();
        } else {
            String string = property.getValue();
            String string2 = property.getSignature();
            return !Strings.isNullOrEmpty(string) && !Strings.isNullOrEmpty(string2) ? parsePublicKeyString(string).map((pair) -> {
                return new ProfilePublicKey(pair, string2);
            }) : Optional.empty();
        }
    }

    public GameProfile fillGameProfile(GameProfile gameProfile) {
        gameProfile.getProperties().put("publicKey", this.property());
        return gameProfile;
    }

    public Trusted verify(MinecraftSessionService minecraftSessionService) throws InsecurePublicKeyException, CryptException {
        if (Strings.isNullOrEmpty(this.keyString)) {
            throw new InsecurePublicKeyException.MissingException();
        } else {
            String string = minecraftSessionService.getSecurePropertyValue(this.property());
            if (!(this.expiresAt.toEpochMilli() + this.keyString).equals(string)) {
                throw new InsecurePublicKeyException.InvalidException("Invalid profile public key signature");
            } else {
                Pair<Instant, String> pair = (Pair)parsePublicKeyString(string).orElseThrow(() -> {
                    return new InsecurePublicKeyException.InvalidException("Invalid profile public key");
                });
                if (((Instant)pair.getFirst()).isBefore(Instant.now())) {
                    throw new InsecurePublicKeyException.InvalidException("Expired profile public key");
                } else {
                    PublicKey publicKey = Crypt.stringToRsaPublicKey((String)pair.getSecond());
                    return new Trusted(publicKey, this);
                }
            }
        }
    }

    private static Optional<Pair<Instant, String>> parsePublicKeyString(String string) {
        int i = string.indexOf("-----BEGIN RSA PUBLIC KEY-----");

        long m;
        try {
            m = Long.parseLong(string.substring(0, i));
        } catch (NumberFormatException var5) {
            return Optional.empty();
        }

        return Optional.of(Pair.of(Instant.ofEpochMilli(m), string.substring(i)));
    }

    public Property property() {
        return new Property("publicKey", this.expiresAt.toEpochMilli() + this.keyString, this.signature);
    }

    public boolean hasExpired() {
        return this.expiresAt.isBefore(Instant.now());
    }

    public Instant expiresAt() {
        return this.expiresAt;
    }

    public String keyString() {
        return this.keyString;
    }

    public String signature() {
        return this.signature;
    }

    public static record Trusted(PublicKey key, ProfilePublicKey data) {
        public Trusted(PublicKey publicKey, ProfilePublicKey profilePublicKey) {
            this.key = publicKey;
            this.data = profilePublicKey;
        }

        public Signature verifySignature() throws CryptException {
            try {
                Signature signature = Signature.getInstance("SHA1withRSA");
                signature.initVerify(this.key);
                return signature;
            } catch (GeneralSecurityException var2) {
                throw new CryptException(var2);
            }
        }

        public PublicKey key() {
            return this.key;
        }

        public ProfilePublicKey data() {
            return this.data;
        }
    }
}

