package net.minecraft.world.level.chunk;

import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.world.level.levelgen.DebugLevelSource;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;

public class ChunkGenerators {
    public static Codec<? extends ChunkGenerator> bootstrap(Registry<Codec<? extends ChunkGenerator>> registry) {
        Registry.register(registry, (String)"noise", NoiseBasedChunkGenerator.CODEC);
        Registry.register(registry, (String)"flat", FlatLevelSource.CODEC);
        return (Codec)Registry.register(registry, (String)"debug", DebugLevelSource.CODEC);
    }
}

