package net.minecraft.world.biome.layer;

import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.biome.IntCache;

public class AddMushroomIslandLayer extends Layer {
    public AddMushroomIslandLayer(long l, Layer layer) {
        super(l);
        this.parent = layer;
    }

    @Override
    public int[] getArea(int i, int j, int k, int l) {
        int m = i - 1;
        int n = j - 1;
        int o = k + 2;
        int p = l + 2;
        int[] is = this.parent.getArea(m, n, o, p);
        int[] js = IntCache.push(k * l);

        for (int q = 0; q < l; q++) {
            for (int r = 0; r < k; r++) {
                int s = is[r + 0 + (q + 0) * o];
                int t = is[r + 2 + (q + 0) * o];
                int u = is[r + 0 + (q + 2) * o];
                int v = is[r + 2 + (q + 2) * o];
                int w = is[r + 1 + (q + 1) * o];
                this.setChunkSeed(r + i, q + j);
                if (w == 0 && s == 0 && t == 0 && u == 0 && v == 0 && this.nextInt(100) == 0) {
                    js[r + q * k] = Biome.getId(Biomes.MUSHROOM_ISLAND);
                } else {
                    js[r + q * k] = w;
                }
            }
        }

        return js;
    }
}

