package net.minecraft.core.particles;

import com.mojang.serialization.Codec;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public abstract class ParticleType<T extends ParticleOptions> {
    private final boolean overrideLimiter;
    private final ParticleOptions.Deserializer<T> deserializer;

    protected ParticleType(boolean overrideLimiter, ParticleOptions.Deserializer<T> deserializer) {
        this.overrideLimiter = overrideLimiter;
        this.deserializer = deserializer;
    }

    @Environment(EnvType.CLIENT)
    public boolean getOverrideLimiter() {
        return this.overrideLimiter;
    }

    public ParticleOptions.Deserializer<T> getDeserializer() {
        return this.deserializer;
    }

    public abstract Codec<T> codec();
}

