package net.minecraft.world.level.biome;

public interface BiomeZoomer {
    Biome getBiome(long seed, int x, int y, int z, BiomeManager.NoiseBiomeSource biomeReader);
}

