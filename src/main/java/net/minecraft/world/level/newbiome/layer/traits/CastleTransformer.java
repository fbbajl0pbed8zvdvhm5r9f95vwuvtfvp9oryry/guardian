package net.minecraft.world.level.newbiome.layer.traits;

import net.minecraft.world.level.newbiome.area.Area;
import net.minecraft.world.level.newbiome.context.BigContext;
import net.minecraft.world.level.newbiome.context.Context;

/**
 * A transformer which modifies a single position based on the four cardinal adjacent positions.
 * The 'Castle' is a reference to the castle in chess moving in cardinal directions.
 */
public interface CastleTransformer extends AreaTransformer1, DimensionOffset1Transformer {
    int apply(Context context, int north, int east, int south, int west, int center);

    @Override
    default int applyPixel(BigContext<?> context, Area area, int x, int z) {
        return this.apply(
            context,
            area.get(this.getParentX(x + 1), this.getParentY(z + 0)),
            area.get(this.getParentX(x + 2), this.getParentY(z + 1)),
            area.get(this.getParentX(x + 1), this.getParentY(z + 2)),
            area.get(this.getParentX(x + 0), this.getParentY(z + 1)),
            area.get(this.getParentX(x + 1), this.getParentY(z + 1))
        );
    }
}

