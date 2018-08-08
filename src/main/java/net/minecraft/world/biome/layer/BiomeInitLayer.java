package net.minecraft.world.biome.layer;

import net.minecraft.util.registry.Registry;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.biome.context.Context;
import net.minecraft.world.biome.layer.traits.C0Transformer;
import net.minecraft.world.gen.WorldGeneratorType;
import net.minecraft.world.gen.chunk.settings.OverworldGeneratorSettings;

public class BiomeInitLayer implements C0Transformer {
    private static final int BIRCH_FOREST = Registry.BIOME.getId(Biomes.BIRCH_FOREST);
    private static final int DESERT = Registry.BIOME.getId(Biomes.DESERT);
    private static final int EXTREME_HILLS = Registry.BIOME.getId(Biomes.EXTREME_HILLS);
    private static final int FOREST = Registry.BIOME.getId(Biomes.FOREST);
    private static final int ICE_FLATS = Registry.BIOME.getId(Biomes.ICE_FLATS);
    private static final int JUNGLE = Registry.BIOME.getId(Biomes.JUNGLE);
    private static final int MESA_CLEAR_ROCK = Registry.BIOME.getId(Biomes.MESA_CLEAR_ROCK);
    private static final int MESA_ROCK = Registry.BIOME.getId(Biomes.MESA_ROCK);
    private static final int MUSHROOM_ISLAND = Registry.BIOME.getId(Biomes.MUSHROOM_ISLAND);
    private static final int PLAINS = Registry.BIOME.getId(Biomes.PLAINS);
    private static final int REDWOOD_TAIGA = Registry.BIOME.getId(Biomes.REDWOOD_TAIGA);
    private static final int ROOFED_FOREST = Registry.BIOME.getId(Biomes.ROOFED_FOREST);
    private static final int SAVANNA = Registry.BIOME.getId(Biomes.SAVANNA);
    private static final int SWAMPLAND = Registry.BIOME.getId(Biomes.SWAMPLAND);
    private static final int TAIGA = Registry.BIOME.getId(Biomes.TAIGA);
    private static final int TAIGA_COLD = Registry.BIOME.getId(Biomes.TAIGA_COLD);
    private static final int[] LEGACY_WARM_BIOMES = new int[]{DESERT, FOREST, EXTREME_HILLS, SWAMPLAND, PLAINS, TAIGA};
    private static final int[] WARM_BIOMES = new int[]{DESERT, DESERT, DESERT, SAVANNA, SAVANNA, PLAINS};
    private static final int[] MEDIUM_BIOMES = new int[]{FOREST, ROOFED_FOREST, EXTREME_HILLS, PLAINS, BIRCH_FOREST, SWAMPLAND};
    private static final int[] COLD_BIOMES = new int[]{FOREST, EXTREME_HILLS, TAIGA, PLAINS};
    private static final int[] ICE_BIOMES = new int[]{ICE_FLATS, ICE_FLATS, ICE_FLATS, TAIGA_COLD};
    private final OverworldGeneratorSettings generatorSettings;
    private int[] warmBiomes = WARM_BIOMES;

    public BiomeInitLayer(WorldGeneratorType worldGeneratorType, OverworldGeneratorSettings overworldGeneratorSettings) {
        if (worldGeneratorType == WorldGeneratorType.DEFAULT_1_1) {
            this.warmBiomes = LEGACY_WARM_BIOMES;
            this.generatorSettings = null;
        } else {
            this.generatorSettings = overworldGeneratorSettings;
        }
    }

    @Override
    public int run(Context context, int i) {
        if (this.generatorSettings != null && this.generatorSettings.getFixedBiome() >= 0) {
            return this.generatorSettings.getFixedBiome();
        }

        int j = (i & 3840) >> 8;
        i &= -3841;
        if (!Layers.isOcean(i) && i != MUSHROOM_ISLAND) {
            switch (i) {
                case 1:
                    if (j > 0) {
                        return context.nextInt(3) == 0 ? MESA_CLEAR_ROCK : MESA_ROCK;
                    }

                    return this.warmBiomes[context.nextInt(this.warmBiomes.length)];
                case 2:
                    if (j > 0) {
                        return JUNGLE;
                    }

                    return MEDIUM_BIOMES[context.nextInt(MEDIUM_BIOMES.length)];
                case 3:
                    if (j > 0) {
                        return REDWOOD_TAIGA;
                    }

                    return COLD_BIOMES[context.nextInt(COLD_BIOMES.length)];
                case 4:
                    return ICE_BIOMES[context.nextInt(ICE_BIOMES.length)];
                default:
                    return MUSHROOM_ISLAND;
            }
        } else {
            return i;
        }
    }
}

