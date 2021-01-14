package net.minecraft.world.level.newbiome.layer.traits;

import net.minecraft.world.level.newbiome.area.Area;
import net.minecraft.world.level.newbiome.context.BigContext;
import net.minecraft.world.level.newbiome.context.Context;

public interface BishopTransformer extends AreaTransformer1, DimensionOffset1Transformer {
    int apply(Context context, int x, int southEast, int i, int j, int k);

    @Override
    default int applyPixel(BigContext<?> context, Area area, int x, int z) {
        return this.apply(
            context,
            area.get(this.getParentX(x + 0), this.getParentY(z + 2)),
            area.get(this.getParentX(x + 2), this.getParentY(z + 2)),
            area.get(this.getParentX(x + 2), this.getParentY(z + 0)),
            area.get(this.getParentX(x + 0), this.getParentY(z + 0)),
            area.get(this.getParentX(x + 1), this.getParentY(z + 1))
        );
    }
}

