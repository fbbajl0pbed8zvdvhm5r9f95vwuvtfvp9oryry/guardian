package net.minecraft.world.biome.layer;

import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.IntCache;
import net.minecraft.world.gen.WorldGeneratorType;
import net.minecraft.world.gen.chunk.OverworldGeneratorOptions;

public class BiomeInitLayer extends Layer {
    private Biome[] warmBiomes = new Biome[]{Biome.DESERT, Biome.DESERT, Biome.DESERT, Biome.SAVANNA, Biome.SAVANNA, Biome.PLAINS};
    private Biome[] temperateBiomes = new Biome[]{Biome.FOREST, Biome.ROOFED_FOREST, Biome.EXTREME_HILLS, Biome.PLAINS, Biome.BIRCH_FOREST, Biome.SWAMPLAND};
    private Biome[] coolBiomes = new Biome[]{Biome.FOREST, Biome.EXTREME_HILLS, Biome.TAIGA, Biome.PLAINS};
    private Biome[] snowyBiomes = new Biome[]{Biome.ICE_PLAINS, Biome.ICE_PLAINS, Biome.ICE_PLAINS, Biome.COLD_TAIGA};
    private final OverworldGeneratorOptions options;

    public BiomeInitLayer(long l, Layer layer, WorldGeneratorType worldGeneratorType, String string) {
        super(l);
        this.parent = layer;
        if (worldGeneratorType == WorldGeneratorType.DEFAULT_1_1) {
            this.warmBiomes = new Biome[]{Biome.DESERT, Biome.FOREST, Biome.EXTREME_HILLS, Biome.SWAMPLAND, Biome.PLAINS, Biome.TAIGA};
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
                } else if (o == Biome.MUSHROOM_ISLAND.id) {
                    js[n + m * k] = o;
                } else if (o == 1) {
                    if (p > 0) {
                        if (this.nextInt(3) == 0) {
                            js[n + m * k] = Biome.MESA_PLATEAU.id;
                        } else {
                            js[n + m * k] = Biome.MESA_PLATEAU_F.id;
                        }
                    } else {
                        js[n + m * k] = this.warmBiomes[this.nextInt(this.warmBiomes.length)].id;
                    }
                } else if (o == 2) {
                    if (p > 0) {
                        js[n + m * k] = Biome.JUNGLE.id;
                    } else {
                        js[n + m * k] = this.temperateBiomes[this.nextInt(this.temperateBiomes.length)].id;
                    }
                } else if (o == 3) {
                    if (p > 0) {
                        js[n + m * k] = Biome.MEGA_TAIGA.id;
                    } else {
                        js[n + m * k] = this.coolBiomes[this.nextInt(this.coolBiomes.length)].id;
                    }
                } else if (o == 4) {
                    js[n + m * k] = this.snowyBiomes[this.nextInt(this.snowyBiomes.length)].id;
                } else {
                    js[n + m * k] = Biome.MUSHROOM_ISLAND.id;
                }
            }
        }

        return js;
    }
}

