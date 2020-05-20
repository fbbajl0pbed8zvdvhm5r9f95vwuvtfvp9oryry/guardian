package net.minecraft.world.level.biome;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Random;
import java.util.function.BiFunction;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;

public class AmbientParticleSettings {
    public static final Codec<AmbientParticleSettings> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(ParticleTypes.CODEC.fieldOf("options").forGetter((ambientParticleSettings) -> {
            return ambientParticleSettings.options;
        }), Codec.FLOAT.fieldOf("probability").forGetter((ambientParticleSettings) -> {
            return ambientParticleSettings.probability;
        })).apply(instance, (BiFunction)(AmbientParticleSettings::new));
    });
    private final ParticleOptions options;
    private final float probability;

    public AmbientParticleSettings(ParticleOptions particleOptions, float f) {
        this.options = particleOptions;
        this.probability = f;
    }

    @Environment(EnvType.CLIENT)
    public ParticleOptions getOptions() {
        return this.options;
    }

    @Environment(EnvType.CLIENT)
    public boolean canSpawn(Random random) {
        return random.nextFloat() <= this.probability;
    }
}

