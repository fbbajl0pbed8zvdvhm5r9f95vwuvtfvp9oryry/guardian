package net.minecraft.entity.particle;

public class ParticleType<T extends ParticleOptions> {
    private final boolean ignoreDistance;
    private final ParticleOptions.Deserializer<T> deserializer;

    protected ParticleType(boolean bl, ParticleOptions.Deserializer<T> deserializer) {
        this.ignoreDistance = bl;
        this.deserializer = deserializer;
    }

    public boolean ignoreDistance() {
        return this.ignoreDistance;
    }

    public ParticleOptions.Deserializer<T> getDeserializer() {
        return this.deserializer;
    }
}

