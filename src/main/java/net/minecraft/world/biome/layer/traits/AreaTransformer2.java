package net.minecraft.world.biome.layer.traits;

import net.minecraft.world.biome.area.Area;
import net.minecraft.world.biome.area.AreaFactory;
import net.minecraft.world.biome.area.ParentArea;
import net.minecraft.world.biome.context.BigContext;
import net.minecraft.world.biome.context.Context;

public interface AreaTransformer2 extends DimensionTransformer {
    default <R extends Area> AreaFactory<R> run(BigContext<R> bigContext, AreaFactory<R> areaFactory, AreaFactory<R> areaFactory2) {
        return parentArea -> {
            R area = areaFactory.make(this.transformParentArea(parentArea));
            R area2 = areaFactory2.make(this.transformParentArea(parentArea));
            return bigContext.createResult(parentArea, (i, j) -> {
                bigContext.initRandom(i + parentArea.getX(), j + parentArea.getZ());
                return this.applyPixel(bigContext, parentArea, area, area2, i, j);
            }, area, area2);
        };
    }

    int applyPixel(Context context, ParentArea parentArea, Area area, Area area2, int i, int j);
}

