package net.minecraft.world.biome;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.random.Random;

public record BiomeParticleConfig(ParticleEffect options, float probability) {
    public static final Codec<BiomeParticleConfig> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
                ParticleTypes.TYPE_CODEC.fieldOf("options").forGetter(config -> config.options),
                Codec.FLOAT.fieldOf("probability").forGetter(config -> config.probability)
            )
            .apply(instance, BiomeParticleConfig::new)
    );

    public boolean shouldAddParticle(Random random) {
        return random.nextFloat() <= this.probability;
    }
}

