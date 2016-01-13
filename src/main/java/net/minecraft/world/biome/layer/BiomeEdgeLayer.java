package net.minecraft.world.biome.layer;

import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.biome.IntCache;

public class BiomeEdgeLayer extends Layer {
    public BiomeEdgeLayer(long l, Layer layer) {
        super(l);
        this.parent = layer;
    }

    @Override
    public int[] getArea(int i, int j, int k, int l) {
        int[] is = this.parent.getArea(i - 1, j - 1, k + 2, l + 2);
        int[] js = IntCache.push(k * l);

        for (int m = 0; m < l; m++) {
            for (int n = 0; n < k; n++) {
                this.setChunkSeed(n + i, m + j);
                int o = is[n + 1 + (m + 1) * (k + 2)];
                if (!this.checkEdge(is, js, n, m, k, o, Biome.getId(Biomes.EXTREME_HILLS), Biome.getId(Biomes.SMALLER_EXTREME_HILLS))
                    && !this.checkEdgeStrict(is, js, n, m, k, o, Biome.getId(Biomes.MESA_ROCK), Biome.getId(Biomes.MESA))
                    && !this.checkEdgeStrict(is, js, n, m, k, o, Biome.getId(Biomes.MESA_CLEAR_ROCK), Biome.getId(Biomes.MESA))
                    && !this.checkEdgeStrict(is, js, n, m, k, o, Biome.getId(Biomes.REDWOOD_TAIGA), Biome.getId(Biomes.TAIGA))) {
                    if (o == Biome.getId(Biomes.DESERT)) {
                        int p = is[n + 1 + (m + 1 - 1) * (k + 2)];
                        int q = is[n + 1 + 1 + (m + 1) * (k + 2)];
                        int r = is[n + 1 - 1 + (m + 1) * (k + 2)];
                        int s = is[n + 1 + (m + 1 + 1) * (k + 2)];
                        if (p != Biome.getId(Biomes.ICE_FLATS)
                            && q != Biome.getId(Biomes.ICE_FLATS)
                            && r != Biome.getId(Biomes.ICE_FLATS)
                            && s != Biome.getId(Biomes.ICE_FLATS)) {
                            js[n + m * k] = o;
                        } else {
                            js[n + m * k] = Biome.getId(Biomes.EXTREME_HILLS_WITH_TREES);
                        }
                    } else if (o == Biome.getId(Biomes.SWAMPLAND)) {
                        int t = is[n + 1 + (m + 1 - 1) * (k + 2)];
                        int u = is[n + 1 + 1 + (m + 1) * (k + 2)];
                        int v = is[n + 1 - 1 + (m + 1) * (k + 2)];
                        int w = is[n + 1 + (m + 1 + 1) * (k + 2)];
                        if (t == Biome.getId(Biomes.DESERT)
                            || u == Biome.getId(Biomes.DESERT)
                            || v == Biome.getId(Biomes.DESERT)
                            || w == Biome.getId(Biomes.DESERT)
                            || t == Biome.getId(Biomes.TAIGA_COLD)
                            || u == Biome.getId(Biomes.TAIGA_COLD)
                            || v == Biome.getId(Biomes.TAIGA_COLD)
                            || w == Biome.getId(Biomes.TAIGA_COLD)
                            || t == Biome.getId(Biomes.ICE_FLATS)
                            || u == Biome.getId(Biomes.ICE_FLATS)
                            || v == Biome.getId(Biomes.ICE_FLATS)
                            || w == Biome.getId(Biomes.ICE_FLATS)) {
                            js[n + m * k] = Biome.getId(Biomes.PLAINS);
                        } else if (t != Biome.getId(Biomes.JUNGLE)
                            && w != Biome.getId(Biomes.JUNGLE)
                            && u != Biome.getId(Biomes.JUNGLE)
                            && v != Biome.getId(Biomes.JUNGLE)) {
                            js[n + m * k] = o;
                        } else {
                            js[n + m * k] = Biome.getId(Biomes.JUNGLE_EDGE);
                        }
                    } else {
                        js[n + m * k] = o;
                    }
                }
            }
        }

        return js;
    }

    private boolean checkEdge(int[] is, int[] js, int i, int j, int k, int l, int m, int n) {
        if (!isSame(l, m)) {
            return false;
        }

        int o = is[i + 1 + (j + 1 - 1) * (k + 2)];
        int p = is[i + 1 + 1 + (j + 1) * (k + 2)];
        int q = is[i + 1 - 1 + (j + 1) * (k + 2)];
        int r = is[i + 1 + (j + 1 + 1) * (k + 2)];
        if (this.isValidTemperatureEdge(o, m) && this.isValidTemperatureEdge(p, m) && this.isValidTemperatureEdge(q, m) && this.isValidTemperatureEdge(r, m)) {
            js[i + j * k] = l;
        } else {
            js[i + j * k] = n;
        }

        return true;
    }

    private boolean checkEdgeStrict(int[] is, int[] js, int i, int j, int k, int l, int m, int n) {
        if (l != m) {
            return false;
        }

        int o = is[i + 1 + (j + 1 - 1) * (k + 2)];
        int p = is[i + 1 + 1 + (j + 1) * (k + 2)];
        int q = is[i + 1 - 1 + (j + 1) * (k + 2)];
        int r = is[i + 1 + (j + 1 + 1) * (k + 2)];
        if (isSame(o, m) && isSame(p, m) && isSame(q, m) && isSame(r, m)) {
            js[i + j * k] = l;
        } else {
            js[i + j * k] = n;
        }

        return true;
    }

    private boolean isValidTemperatureEdge(int i, int j) {
        if (isSame(i, j)) {
            return true;
        } else {
            Biome biome = Biome.byId(i);
            Biome biome2 = Biome.byId(j);
            if (biome != null && biome2 != null) {
                Biome.TemperatureCategory temperatureCategory = biome.getTemperatureCategory();
                Biome.TemperatureCategory temperatureCategory2 = biome2.getTemperatureCategory();
                return temperatureCategory == temperatureCategory2
                    || temperatureCategory == Biome.TemperatureCategory.MEDIUM
                    || temperatureCategory2 == Biome.TemperatureCategory.MEDIUM;
            } else {
                return false;
            }
        }
    }
}

