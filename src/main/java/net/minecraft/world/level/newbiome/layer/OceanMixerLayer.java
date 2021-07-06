package net.minecraft.world.level.newbiome.layer;

import net.minecraft.world.level.newbiome.area.Area;
import net.minecraft.world.level.newbiome.context.Context;
import net.minecraft.world.level.newbiome.layer.traits.AreaTransformer2;
import net.minecraft.world.level.newbiome.layer.traits.DimensionOffset0Transformer;

public enum OceanMixerLayer implements AreaTransformer2, DimensionOffset0Transformer {
    INSTANCE;

    @Override
    public int applyPixel(Context context, Area firstArea, Area secondArea, int x, int y) {
        int i = firstArea.get(this.getParentX(x), this.getParentY(y));
        int j = secondArea.get(this.getParentX(x), this.getParentY(y));
        if (!Layers.isOcean(i)) {
            return i;
        }

        int k = 8;
        int l = 4;

        for (int m = -8; m <= 8; m += 4) {
            for (int n = -8; n <= 8; n += 4) {
                int o = firstArea.get(this.getParentX(x + m), this.getParentY(y + n));
                if (!Layers.isOcean(o)) {
                    if (j == 44) {
                        return 45;
                    }

                    if (j == 10) {
                        return 46;
                    }
                }
            }
        }

        if (i == 24) {
            if (j == 45) {
                return 48;
            }

            if (j == 0) {
                return 24;
            }

            if (j == 46) {
                return 49;
            }

            if (j == 10) {
                return 50;
            }
        }

        return j;
    }
}

