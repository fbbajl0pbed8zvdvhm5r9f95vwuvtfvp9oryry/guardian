package net.minecraft.world.biome.layer;

import net.minecraft.world.biome.context.Context;
import net.minecraft.world.biome.layer.traits.BishopTransformer;

public enum AddIslandLayer implements BishopTransformer {
    INSTANCE;

    @Override
    public int apply(Context context, int i, int j, int k, int l, int m) {
        if (m != 0 || l == 0 && k == 0 && i == 0 && j == 0) {
            if (m > 0 && (l == 0 || i == 0 || k == 0 || j == 0) && context.nextInt(5) == 0) {
                return m == 4 ? 4 : 0;
            } else {
                return m;
            }
        } else {
            int n = 1;
            int o = 1;
            if (l != 0 && context.nextInt(n++) == 0) {
                o = l;
            }

            if (k != 0 && context.nextInt(n++) == 0) {
                o = k;
            }

            if (i != 0 && context.nextInt(n++) == 0) {
                o = i;
            }

            if (j != 0 && context.nextInt(n++) == 0) {
                o = j;
            }

            if (context.nextInt(3) == 0) {
                return o;
            } else {
                return o == 4 ? 4 : 0;
            }
        }
    }
}

