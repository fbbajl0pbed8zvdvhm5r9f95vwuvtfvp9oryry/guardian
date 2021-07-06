package net.minecraft.world.level.newbiome.layer;

import net.minecraft.world.level.newbiome.area.Area;
import net.minecraft.world.level.newbiome.context.Context;
import net.minecraft.world.level.newbiome.layer.traits.AreaTransformer2;
import net.minecraft.world.level.newbiome.layer.traits.DimensionOffset0Transformer;

public enum RiverMixerLayer implements AreaTransformer2, DimensionOffset0Transformer {
    INSTANCE;

    @Override
    public int applyPixel(Context context, Area firstArea, Area secondArea, int x, int y) {
        int i = firstArea.get(this.getParentX(x), this.getParentY(y));
        int j = secondArea.get(this.getParentX(x), this.getParentY(y));
        if (Layers.isOcean(i)) {
            return i;
        }

        if (j == 7) {
            if (i == 12) {
                return 11;
            } else {
                return i != 14 && i != 15 ? j & 0xFF : 15;
            }
        } else {
            return i;
        }
    }
}

