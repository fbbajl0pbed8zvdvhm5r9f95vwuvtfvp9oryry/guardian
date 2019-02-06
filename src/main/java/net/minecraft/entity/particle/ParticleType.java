package net.minecraft.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ParticleType<T extends ParticleOptions> {
    private final boolean ignoreDistance;
    private final ParticleOptions.Deserializer<T> deserializer;

    protected ParticleType(boolean bl, ParticleOptions.Deserializer<T> deserializer) {
        this.ignoreDistance = bl;
        this.deserializer = deserializer;
    }

    @Environment(EnvType.CLIENT)
    public boolean ignoreDistance() {
        return this.ignoreDistance;
    }

    public ParticleOptions.Deserializer<T> getDeserializer() {
        return this.deserializer;
    }
}

