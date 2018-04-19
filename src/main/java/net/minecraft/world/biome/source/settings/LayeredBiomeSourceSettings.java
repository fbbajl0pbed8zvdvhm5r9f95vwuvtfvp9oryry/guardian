package net.minecraft.world.biome.source.settings;

import net.minecraft.world.WorldData;
import net.minecraft.world.gen.chunk.settings.OverworldGeneratorSettings;

public class LayeredBiomeSourceSettings implements BiomeSourceSettings {
    private WorldData worldData;
    private OverworldGeneratorSettings generatorOptions;

    public LayeredBiomeSourceSettings setWorldData(WorldData worldData) {
        this.worldData = worldData;
        return this;
    }

    public LayeredBiomeSourceSettings setGeneratorOptions(OverworldGeneratorSettings overworldGeneratorSettings) {
        this.generatorOptions = overworldGeneratorSettings;
        return this;
    }

    public WorldData getWorldData() {
        return this.worldData;
    }

    public OverworldGeneratorSettings getGeneratorOptions() {
        return this.generatorOptions;
    }
}

