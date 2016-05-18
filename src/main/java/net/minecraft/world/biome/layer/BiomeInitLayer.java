package net.minecraft.world.biome.layer;

import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.biome.IntCache;
import net.minecraft.world.gen.WorldGeneratorType;
import net.minecraft.world.gen.chunk.OverworldGeneratorOptions;

public class BiomeInitLayer extends Layer {
    private Biome[] warmBiomes = new Biome[]{Biomes.DESERT, Biomes.DESERT, Biomes.DESERT, Biomes.SAVANNA, Biomes.SAVANNA, Biomes.PLAINS};
    private final Biome[] temperateBiomes = new Biome[]{
        Biomes.FOREST, Biomes.ROOFED_FOREST, Biomes.EXTREME_HILLS, Biomes.PLAINS, Biomes.BIRCH_FOREST, Biomes.SWAMPLAND
    };
    private final Biome[] coolBiomes = new Biome[]{Biomes.FOREST, Biomes.EXTREME_HILLS, Biomes.TAIGA, Biomes.PLAINS};
    private final Biome[] snowyBiomes = new Biome[]{Biomes.ICE_FLATS, Biomes.ICE_FLATS, Biomes.ICE_FLATS, Biomes.TAIGA_COLD};
    private final OverworldGeneratorOptions options;

    public BiomeInitLayer(long l, Layer layer, WorldGeneratorType worldGeneratorType, String string) {
        super(l);
        this.parent = layer;
        if (worldGeneratorType == WorldGeneratorType.DEFAULT_1_1) {
            this.warmBiomes = new Biome[]{Biomes.DESERT, Biomes.FOREST, Biomes.EXTREME_HILLS, Biomes.SWAMPLAND, Biomes.PLAINS, Biomes.TAIGA};
            this.options = null;
        } else if (worldGeneratorType == WorldGeneratorType.CUSTOMIZED) {
            this.options = OverworldGeneratorOptions.Builder.fromJson(string).build();
        } else {
            this.options = null;
        }
    }

    @Override
    public int[] getArea(int i, int j, int k, int l) {
        int[] is = this.parent.getArea(i, j, k, l);
        int[] js = IntCache.push(k * l);

        for (int m = 0; m < l; m++) {
            for (int n = 0; n < k; n++) {
                this.setChunkSeed(n + i, m + j);
                int o = is[n + m * k];
                int p = (o & 3840) >> 8;
                o &= -3841;
                if (this.options != null && this.options.fixedBiome >= 0) {
                    js[n + m * k] = this.options.fixedBiome;
                } else if (isOcean(o)) {
                    js[n + m * k] = o;
                } else if (o == Biome.getId(Biomes.MUSHROOM_ISLAND)) {
                    js[n + m * k] = o;
                } else if (o == 1) {
                    if (p > 0) {
                        if (this.nextInt(3) == 0) {
                            js[n + m * k] = Biome.getId(Biomes.MESA_CLEAR_ROCK);
                        } else {
                            js[n + m * k] = Biome.getId(Biomes.MESA_ROCK);
                        }
                    } else {
                        js[n + m * k] = Biome.getId(this.warmBiomes[this.nextInt(this.warmBiomes.length)]);
                    }
                } else if (o == 2) {
                    if (p > 0) {
                        js[n + m * k] = Biome.getId(Biomes.JUNGLE);
                    } else {
                        js[n + m * k] = Biome.getId(this.temperateBiomes[this.nextInt(this.temperateBiomes.length)]);
                    }
                } else if (o == 3) {
                    if (p > 0) {
                        js[n + m * k] = Biome.getId(Biomes.REDWOOD_TAIGA);
                    } else {
                        js[n + m * k] = Biome.getId(this.coolBiomes[this.nextInt(this.coolBiomes.length)]);
                    }
                } else if (o == 4) {
                    js[n + m * k] = Biome.getId(this.snowyBiomes[this.nextInt(this.snowyBiomes.length)]);
                } else {
                    js[n + m * k] = Biome.getId(Biomes.MUSHROOM_ISLAND);
                }
            }
        }

        return js;
    }
}

