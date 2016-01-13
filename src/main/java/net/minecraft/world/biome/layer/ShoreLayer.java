package net.minecraft.world.biome.layer;

import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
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
                if (o == Biome.getId(Biomes.MUSHROOM_ISLAND)) {
                    int p = is[n + 1 + (m + 1 - 1) * (k + 2)];
                    int q = is[n + 1 + 1 + (m + 1) * (k + 2)];
                    int r = is[n + 1 - 1 + (m + 1) * (k + 2)];
                    int s = is[n + 1 + (m + 1 + 1) * (k + 2)];
                    if (p != Biome.getId(Biomes.OCEAN) && q != Biome.getId(Biomes.OCEAN) && r != Biome.getId(Biomes.OCEAN) && s != Biome.getId(Biomes.OCEAN)) {
                        js[n + m * k] = o;
                    } else {
                        js[n + m * k] = Biome.getId(Biomes.MUSHROOM_ISLAND_SHORE);
                    }
                } else if (biome != null && biome.getType() == JungleBiome.class) {
                    int t = is[n + 1 + (m + 1 - 1) * (k + 2)];
                    int u = is[n + 1 + 1 + (m + 1) * (k + 2)];
                    int v = is[n + 1 - 1 + (m + 1) * (k + 2)];
                    int w = is[n + 1 + (m + 1 + 1) * (k + 2)];
                    if (!this.isJungleEdge(t) || !this.isJungleEdge(u) || !this.isJungleEdge(v) || !this.isJungleEdge(w)) {
                        js[n + m * k] = Biome.getId(Biomes.JUNGLE_EDGE);
                    } else if (!isOcean(t) && !isOcean(u) && !isOcean(v) && !isOcean(w)) {
                        js[n + m * k] = o;
                    } else {
                        js[n + m * k] = Biome.getId(Biomes.BEACHES);
                    }
                } else if (o == Biome.getId(Biomes.EXTREME_HILLS)
                    || o == Biome.getId(Biomes.EXTREME_HILLS_WITH_TREES)
                    || o == Biome.getId(Biomes.SMALLER_EXTREME_HILLS)) {
                    this.createShore(is, js, n, m, k, o, Biome.getId(Biomes.STONE_BEACH));
                } else if (biome != null && biome.isCold()) {
                    this.createShore(is, js, n, m, k, o, Biome.getId(Biomes.COLD_BEACH));
                } else if (o == Biome.getId(Biomes.MESA) || o == Biome.getId(Biomes.MESA_ROCK)) {
                    int x = is[n + 1 + (m + 1 - 1) * (k + 2)];
                    int y = is[n + 1 + 1 + (m + 1) * (k + 2)];
                    int z = is[n + 1 - 1 + (m + 1) * (k + 2)];
                    int ab = is[n + 1 + (m + 1 + 1) * (k + 2)];
                    if (isOcean(x) || isOcean(y) || isOcean(z) || isOcean(ab)) {
                        js[n + m * k] = o;
                    } else if (this.isDesert(x) && this.isDesert(y) && this.isDesert(z) && this.isDesert(ab)) {
                        js[n + m * k] = o;
                    } else {
                        js[n + m * k] = Biome.getId(Biomes.DESERT);
                    }
                } else if (o != Biome.getId(Biomes.OCEAN)
                    && o != Biome.getId(Biomes.DEEP_OCEAN)
                    && o != Biome.getId(Biomes.RIVER)
                    && o != Biome.getId(Biomes.SWAMPLAND)) {
                    int bb = is[n + 1 + (m + 1 - 1) * (k + 2)];
                    int cb = is[n + 1 + 1 + (m + 1) * (k + 2)];
                    int db = is[n + 1 - 1 + (m + 1) * (k + 2)];
                    int eb = is[n + 1 + (m + 1 + 1) * (k + 2)];
                    if (!isOcean(bb) && !isOcean(cb) && !isOcean(db) && !isOcean(eb)) {
                        js[n + m * k] = o;
                    } else {
                        js[n + m * k] = Biome.getId(Biomes.BEACHES);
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
            : i == Biome.getId(Biomes.JUNGLE_EDGE)
                || i == Biome.getId(Biomes.JUNGLE)
                || i == Biome.getId(Biomes.JUNGLE_HILLS)
                || i == Biome.getId(Biomes.FOREST)
                || i == Biome.getId(Biomes.TAIGA)
                || isOcean(i);
    }

    private boolean isDesert(int i) {
        return Biome.byId(i) instanceof MesaBiome;
    }
}

