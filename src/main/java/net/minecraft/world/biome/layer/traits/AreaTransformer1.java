package net.minecraft.world.biome.layer.traits;

import net.minecraft.world.biome.area.Area;
import net.minecraft.world.biome.area.AreaFactory;
import net.minecraft.world.biome.area.ParentArea;
import net.minecraft.world.biome.context.BigContext;

public interface AreaTransformer1 extends DimensionTransformer {
    default <R extends Area> AreaFactory<R> run(BigContext<R> bigContext, AreaFactory<R> areaFactory) {
        return parentArea -> {
            R area = areaFactory.make(this.transformParentArea(parentArea));
            return bigContext.createResult(parentArea, (i, j) -> {
                bigContext.initRandom(i + parentArea.getX(), j + parentArea.getZ());
                return this.applyPixel(bigContext, parentArea, area, i, j);
            }, area);
        };
    }

    int applyPixel(BigContext<?> bigContext, ParentArea parentArea, Area area, int i, int j);
}

