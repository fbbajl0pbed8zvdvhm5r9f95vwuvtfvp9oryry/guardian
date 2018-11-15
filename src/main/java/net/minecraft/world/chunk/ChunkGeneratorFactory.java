package net.minecraft.world.chunk;

import net.minecraft.world.World;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;

interface ChunkGeneratorFactory<C extends BaseChunkGeneratorSettings, T extends AbstractChunkGenerator<C>> {
    T create(World world, BiomeSource biomeSource, C baseChunkGeneratorSettings);
}

