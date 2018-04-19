package net.minecraft.world.biome.source.settings;

import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;

public class FixedBiomeSourceSettings implements BiomeSourceSettings {
    private Biome biome = Biomes.PLAINS;

    public FixedBiomeSourceSettings setBiome(Biome biome) {
        this.biome = biome;
        return this;
    }

    public Biome getBiome() {
        return this.biome;
    }
}

