package net.minecraft.world.level.biome;

import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;

public class BiomeSources {
    public static Codec<? extends BiomeSource> bootstrap(Registry<Codec<? extends BiomeSource>> registry) {
        Registry.register(registry, (String)"fixed", FixedBiomeSource.CODEC);
        Registry.register(registry, (String)"multi_noise", MultiNoiseBiomeSource.CODEC);
        Registry.register(registry, (String)"checkerboard", CheckerboardColumnBiomeSource.CODEC);
        return (Codec)Registry.register(registry, (String)"the_end", TheEndBiomeSource.CODEC);
    }
}

