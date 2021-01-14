package net.minecraft.world.level.biome;

public enum NearestNeighborBiomeZoomer implements BiomeZoomer {
    INSTANCE;

    @Override
    public Biome getBiome(long seed, int x, int y, int z, BiomeManager.NoiseBiomeSource biomeReader) {
        return biomeReader.getNoiseBiome(x >> 2, y >> 2, z >> 2);
    }
}

