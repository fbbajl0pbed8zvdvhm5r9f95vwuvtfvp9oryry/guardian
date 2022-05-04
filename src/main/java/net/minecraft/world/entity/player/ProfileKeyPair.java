package net.minecraft.world.entity.player;

import com.mojang.datafixers.util.Function3;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.security.PrivateKey;
import java.time.Instant;
import net.minecraft.util.Crypt;
import net.minecraft.util.ExtraCodecs;

public record ProfileKeyPair(PrivateKey privateKey, ProfilePublicKey publicKey, Instant refreshedAfter) {
    public static final Codec<ProfileKeyPair> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(Crypt.PRIVATE_KEY_CODEC.fieldOf("private_key").forGetter(ProfileKeyPair::privateKey), ProfilePublicKey.TRUSTED_CODEC.fieldOf("public_key").forGetter(ProfileKeyPair::publicKey), ExtraCodecs.INSTANT_ISO8601.fieldOf("refreshed_after").forGetter(ProfileKeyPair::refreshedAfter)).apply(instance, (Function3)(ProfileKeyPair::new));
    });

    public ProfileKeyPair(PrivateKey privateKey, ProfilePublicKey profilePublicKey, Instant instant) {
        this.privateKey = privateKey;
        this.publicKey = profilePublicKey;
        this.refreshedAfter = instant;
    }

    public boolean dueRefresh() {
        return this.refreshedAfter.isBefore(Instant.now());
    }

    public PrivateKey privateKey() {
        return this.privateKey;
    }

    public ProfilePublicKey publicKey() {
        return this.publicKey;
    }

    public Instant refreshedAfter() {
        return this.refreshedAfter;
    }
}

