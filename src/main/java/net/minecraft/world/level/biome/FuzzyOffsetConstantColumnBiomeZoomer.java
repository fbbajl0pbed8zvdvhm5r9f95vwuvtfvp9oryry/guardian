package net.minecraft.world.level.biome;

public enum FuzzyOffsetConstantColumnBiomeZoomer implements BiomeZoomer {
    INSTANCE;

    @Override
    public Biome getBiome(long seed, int x, int y, int z, BiomeManager.NoiseBiomeSource biomeReader) {
        return FuzzyOffsetBiomeZoomer.INSTANCE.getBiome(seed, x, 0, z, biomeReader);
    }
}

