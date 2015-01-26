package net.minecraft.world.biome.layer;

import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.IntCache;

public class AddSunflowerPlainsLayer extends Layer {
    public AddSunflowerPlainsLayer(long l, Layer layer) {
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
                if (this.nextInt(57) == 0) {
                    if (o == Biome.PLAINS.id) {
                        js[n + m * k] = Biome.PLAINS.id + 128;
                    } else {
                        js[n + m * k] = o;
                    }
                } else {
                    js[n + m * k] = o;
                }
            }
        }

        return js;
    }
}

