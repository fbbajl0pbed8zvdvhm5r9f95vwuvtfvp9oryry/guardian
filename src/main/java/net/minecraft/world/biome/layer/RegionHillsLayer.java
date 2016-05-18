package net.minecraft.world.biome.layer;

import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.biome.IntCache;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class RegionHillsLayer extends Layer {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Layer riverLayer;

    public RegionHillsLayer(long l, Layer layer, Layer layer2) {
        super(l);
        this.parent = layer;
        this.riverLayer = layer2;
    }

    @Override
    public int[] getArea(int i, int j, int k, int l) {
        int[] is = this.parent.getArea(i - 1, j - 1, k + 2, l + 2);
        int[] js = this.riverLayer.getArea(i - 1, j - 1, k + 2, l + 2);
        int[] ks = IntCache.push(k * l);

        for (int m = 0; m < l; m++) {
            for (int n = 0; n < k; n++) {
                this.setChunkSeed(n + i, m + j);
                int o = is[n + 1 + (m + 1) * (k + 2)];
                int p = js[n + 1 + (m + 1) * (k + 2)];
                boolean bl = (p - 2) % 29 == 0;
                if (o > 255) {
                    LOGGER.debug("old! {}", new Object[]{o});
                }

                Biome biome = Biome.get(o);
                boolean bl2 = biome != null && biome.isMutated();
                if (o != 0 && p >= 2 && (p - 2) % 29 == 1 && !bl2) {
                    Biome biome2 = Biome.getMutatedVariant(biome);
                    ks[n + m * k] = biome2 == null ? o : Biome.getId(biome2);
                } else if (this.nextInt(3) != 0 && !bl) {
                    ks[n + m * k] = o;
                } else {
                    Biome biome3 = biome;
                    if (biome == Biomes.DESERT) {
                        biome3 = Biomes.DESERT_HILLS;
                    } else if (biome == Biomes.FOREST) {
                        biome3 = Biomes.FOREST_HILLS;
                    } else if (biome == Biomes.BIRCH_FOREST) {
                        biome3 = Biomes.BIRCH_FOREST_HILLS;
                    } else if (biome == Biomes.ROOFED_FOREST) {
                        biome3 = Biomes.PLAINS;
                    } else if (biome == Biomes.TAIGA) {
                        biome3 = Biomes.TAIGA_HILLS;
                    } else if (biome == Biomes.REDWOOD_TAIGA) {
                        biome3 = Biomes.REDWOOD_TAIGA_HILLS;
                    } else if (biome == Biomes.TAIGA_COLD) {
                        biome3 = Biomes.TAIGA_COLD_HILLS;
                    } else if (biome == Biomes.PLAINS) {
                        if (this.nextInt(3) == 0) {
                            biome3 = Biomes.FOREST_HILLS;
                        } else {
                            biome3 = Biomes.FOREST;
                        }
                    } else if (biome == Biomes.ICE_FLATS) {
                        biome3 = Biomes.ICE_MOUNTAINS;
                    } else if (biome == Biomes.JUNGLE) {
                        biome3 = Biomes.JUNGLE_HILLS;
                    } else if (biome == Biomes.OCEAN) {
                        biome3 = Biomes.DEEP_OCEAN;
                    } else if (biome == Biomes.EXTREME_HILLS) {
                        biome3 = Biomes.EXTREME_HILLS_WITH_TREES;
                    } else if (biome == Biomes.SAVANNA) {
                        biome3 = Biomes.SAVANNA_ROCK;
                    } else if (isSame(o, Biome.getId(Biomes.MESA_ROCK))) {
                        biome3 = Biomes.MESA;
                    } else if (biome == Biomes.DEEP_OCEAN && this.nextInt(3) == 0) {
                        int q = this.nextInt(2);
                        if (q == 0) {
                            biome3 = Biomes.PLAINS;
                        } else {
                            biome3 = Biomes.FOREST;
                        }
                    }

                    int r = Biome.getId(biome3);
                    if (bl && r != o) {
                        Biome biome4 = Biome.getMutatedVariant(biome3);
                        r = biome4 == null ? o : Biome.getId(biome4);
                    }

                    if (r == o) {
                        ks[n + m * k] = o;
                    } else {
                        int s = is[n + 1 + (m + 0) * (k + 2)];
                        int t = is[n + 2 + (m + 1) * (k + 2)];
                        int u = is[n + 0 + (m + 1) * (k + 2)];
                        int v = is[n + 1 + (m + 2) * (k + 2)];
                        int w = 0;
                        if (isSame(s, o)) {
                            w++;
                        }

                        if (isSame(t, o)) {
                            w++;
                        }

                        if (isSame(u, o)) {
                            w++;
                        }

                        if (isSame(v, o)) {
                            w++;
                        }

                        if (w >= 3) {
                            ks[n + m * k] = r;
                        } else {
                            ks[n + m * k] = o;
                        }
                    }
                }
            }
        }

        return ks;
    }
}

