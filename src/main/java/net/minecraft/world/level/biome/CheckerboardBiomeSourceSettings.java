package net.minecraft.world.level.biome;

import net.minecraft.world.level.storage.LevelData;

public class CheckerboardBiomeSourceSettings implements BiomeSourceSettings {
    private Biome[] allowedBiomes;
    private int size;

    public CheckerboardBiomeSourceSettings(LevelData levelData) {
        this.allowedBiomes = new Biome[]{Biomes.PLAINS};
        this.size = 1;
    }

    public CheckerboardBiomeSourceSettings setAllowedBiomes(Biome[] biomes) {
        this.allowedBiomes = biomes;
        return this;
    }

    public CheckerboardBiomeSourceSettings setSize(int i) {
        this.size = i;
        return this;
    }

    public Biome[] getAllowedBiomes() {
        return this.allowedBiomes;
    }

    public int getSize() {
        return this.size;
    }
}

