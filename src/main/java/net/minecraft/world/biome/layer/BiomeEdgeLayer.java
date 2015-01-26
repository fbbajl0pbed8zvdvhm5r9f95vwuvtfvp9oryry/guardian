package net.minecraft.world.biome.layer;

import net.minecraft.world.biome.Biome;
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
                if (!this.checkEdge(is, js, n, m, k, o, Biome.EXTREME_HILLS.id, Biome.EXTREME_HILLS_EDGE.id)
                    && !this.checkEdgeStrict(is, js, n, m, k, o, Biome.MESA_PLATEAU_F.id, Biome.MESA.id)
                    && !this.checkEdgeStrict(is, js, n, m, k, o, Biome.MESA_PLATEAU.id, Biome.MESA.id)
                    && !this.checkEdgeStrict(is, js, n, m, k, o, Biome.MEGA_TAIGA.id, Biome.TAIGA.id)) {
                    if (o == Biome.DESERT.id) {
                        int p = is[n + 1 + (m + 1 - 1) * (k + 2)];
                        int q = is[n + 1 + 1 + (m + 1) * (k + 2)];
                        int r = is[n + 1 - 1 + (m + 1) * (k + 2)];
                        int s = is[n + 1 + (m + 1 + 1) * (k + 2)];
                        if (p != Biome.ICE_PLAINS.id && q != Biome.ICE_PLAINS.id && r != Biome.ICE_PLAINS.id && s != Biome.ICE_PLAINS.id) {
                            js[n + m * k] = o;
                        } else {
                            js[n + m * k] = Biome.EXTREME_HILLS_PLUS.id;
                        }
                    } else if (o == Biome.SWAMPLAND.id) {
                        int t = is[n + 1 + (m + 1 - 1) * (k + 2)];
                        int u = is[n + 1 + 1 + (m + 1) * (k + 2)];
                        int v = is[n + 1 - 1 + (m + 1) * (k + 2)];
                        int w = is[n + 1 + (m + 1 + 1) * (k + 2)];
                        if (t == Biome.DESERT.id
                            || u == Biome.DESERT.id
                            || v == Biome.DESERT.id
                            || w == Biome.DESERT.id
                            || t == Biome.COLD_TAIGA.id
                            || u == Biome.COLD_TAIGA.id
                            || v == Biome.COLD_TAIGA.id
                            || w == Biome.COLD_TAIGA.id
                            || t == Biome.ICE_PLAINS.id
                            || u == Biome.ICE_PLAINS.id
                            || v == Biome.ICE_PLAINS.id
                            || w == Biome.ICE_PLAINS.id) {
                            js[n + m * k] = Biome.PLAINS.id;
                        } else if (t != Biome.JUNGLE.id && w != Biome.JUNGLE.id && u != Biome.JUNGLE.id && v != Biome.JUNGLE.id) {
                            js[n + m * k] = o;
                        } else {
                            js[n + m * k] = Biome.JUNGLE_EDGE.id;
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

