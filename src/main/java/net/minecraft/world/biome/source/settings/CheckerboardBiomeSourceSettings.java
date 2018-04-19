package net.minecraft.world.biome.source.settings;

import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;

public class CheckerboardBiomeSourceSettings implements BiomeSourceSettings {
    private Biome[] biomes = new Biome[]{Biomes.PLAINS};
    private int size = 1;

    public Biome[] getBiomes() {
        return this.biomes;
    }

    public int getSize() {
        return this.size;
    }
}

