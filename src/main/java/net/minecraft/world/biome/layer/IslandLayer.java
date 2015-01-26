package net.minecraft.world.biome.layer;

import net.minecraft.world.biome.IntCache;

public class IslandLayer extends Layer {
    public IslandLayer(long l) {
        super(l);
    }

    @Override
    public int[] getArea(int i, int j, int k, int l) {
        int[] is = IntCache.push(k * l);

        for (int m = 0; m < l; m++) {
            for (int n = 0; n < k; n++) {
                this.setChunkSeed(i + n, j + m);
                is[n + m * k] = this.nextInt(10) == 0 ? 1 : 0;
            }
        }

        if (i > -k && i <= 0 && j > -l && j <= 0) {
            is[-i + -j * k] = 1;
        }

        return is;
    }
}

