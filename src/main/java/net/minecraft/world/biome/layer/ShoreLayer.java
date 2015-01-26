package net.minecraft.world.biome.layer;

import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.IntCache;
import net.minecraft.world.biome.JungleBiome;
import net.minecraft.world.biome.MesaBiome;

public class ShoreLayer extends Layer {
    public ShoreLayer(long l, Layer layer) {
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
                Biome biome = Biome.byId(o);
                if (o == Biome.MUSHROOM_ISLAND.id) {
                    int p = is[n + 1 + (m + 1 - 1) * (k + 2)];
                    int q = is[n + 1 + 1 + (m + 1) * (k + 2)];
                    int r = is[n + 1 - 1 + (m + 1) * (k + 2)];
                    int s = is[n + 1 + (m + 1 + 1) * (k + 2)];
                    if (p != Biome.OCEAN.id && q != Biome.OCEAN.id && r != Biome.OCEAN.id && s != Biome.OCEAN.id) {
                        js[n + m * k] = o;
                    } else {
                        js[n + m * k] = Biome.MUSHROOM_ISLAND_SHORE.id;
                    }
                } else if (biome != null && biome.getType() == JungleBiome.class) {
                    int t = is[n + 1 + (m + 1 - 1) * (k + 2)];
                    int u = is[n + 1 + 1 + (m + 1) * (k + 2)];
                    int v = is[n + 1 - 1 + (m + 1) * (k + 2)];
                    int w = is[n + 1 + (m + 1 + 1) * (k + 2)];
                    if (!this.isJungleEdge(t) || !this.isJungleEdge(u) || !this.isJungleEdge(v) || !this.isJungleEdge(w)) {
                        js[n + m * k] = Biome.JUNGLE_EDGE.id;
                    } else if (!isOcean(t) && !isOcean(u) && !isOcean(v) && !isOcean(w)) {
                        js[n + m * k] = o;
                    } else {
                        js[n + m * k] = Biome.BEACH.id;
                    }
                } else if (o == Biome.EXTREME_HILLS.id || o == Biome.EXTREME_HILLS_PLUS.id || o == Biome.EXTREME_HILLS_EDGE.id) {
                    this.createShore(is, js, n, m, k, o, Biome.STONE_BEACH.id);
                } else if (biome != null && biome.isCold()) {
                    this.createShore(is, js, n, m, k, o, Biome.COLD_BEACH.id);
                } else if (o == Biome.MESA.id || o == Biome.MESA_PLATEAU_F.id) {
                    int x = is[n + 1 + (m + 1 - 1) * (k + 2)];
                    int y = is[n + 1 + 1 + (m + 1) * (k + 2)];
                    int z = is[n + 1 - 1 + (m + 1) * (k + 2)];
                    int ab = is[n + 1 + (m + 1 + 1) * (k + 2)];
                    if (isOcean(x) || isOcean(y) || isOcean(z) || isOcean(ab)) {
                        js[n + m * k] = o;
                    } else if (this.isDesert(x) && this.isDesert(y) && this.isDesert(z) && this.isDesert(ab)) {
                        js[n + m * k] = o;
                    } else {
                        js[n + m * k] = Biome.DESERT.id;
                    }
                } else if (o != Biome.OCEAN.id && o != Biome.DEEP_OCEAN.id && o != Biome.RIVER.id && o != Biome.SWAMPLAND.id) {
                    int bb = is[n + 1 + (m + 1 - 1) * (k + 2)];
                    int cb = is[n + 1 + 1 + (m + 1) * (k + 2)];
                    int db = is[n + 1 - 1 + (m + 1) * (k + 2)];
                    int eb = is[n + 1 + (m + 1 + 1) * (k + 2)];
                    if (!isOcean(bb) && !isOcean(cb) && !isOcean(db) && !isOcean(eb)) {
                        js[n + m * k] = o;
                    } else {
                        js[n + m * k] = Biome.BEACH.id;
                    }
                } else {
                    js[n + m * k] = o;
                }
            }
        }

        return js;
    }

    private void createShore(int[] is, int[] js, int i, int j, int k, int l, int m) {
        if (isOcean(l)) {
            js[i + j * k] = l;
        } else {
            int n = is[i + 1 + (j + 1 - 1) * (k + 2)];
            int o = is[i + 1 + 1 + (j + 1) * (k + 2)];
            int p = is[i + 1 - 1 + (j + 1) * (k + 2)];
            int q = is[i + 1 + (j + 1 + 1) * (k + 2)];
            if (!isOcean(n) && !isOcean(o) && !isOcean(p) && !isOcean(q)) {
                js[i + j * k] = l;
            } else {
                js[i + j * k] = m;
            }
        }
    }

    private boolean isJungleEdge(int i) {
        return Biome.byId(i) != null && Biome.byId(i).getType() == JungleBiome.class
            ? true
            : i == Biome.JUNGLE_EDGE.id || i == Biome.JUNGLE.id || i == Biome.JUNGLE_HILLS.id || i == Biome.FOREST.id || i == Biome.TAIGA.id || isOcean(i);
    }

    private boolean isDesert(int i) {
        return Biome.byId(i) instanceof MesaBiome;
    }
}

