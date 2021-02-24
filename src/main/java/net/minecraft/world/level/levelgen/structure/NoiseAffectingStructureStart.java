package net.minecraft.world.level.levelgen.structure;

import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.feature.StructureFeature;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

public abstract class NoiseAffectingStructureStart<C extends FeatureConfiguration> extends StructureStart<C> {
    public NoiseAffectingStructureStart(StructureFeature<C> structureFeature, ChunkPos chunkPos, BoundingBox boundingBox, int i, long l) {
        super(structureFeature, chunkPos, boundingBox, i, l);
    }

    protected void calculateBoundingBox() {
        super.calculateBoundingBox();
        int i = true;
        BoundingBox var10000 = this.boundingBox;
        var10000.x0 -= 12;
        var10000 = this.boundingBox;
        var10000.y0 -= 12;
        var10000 = this.boundingBox;
        var10000.z0 -= 12;
        var10000 = this.boundingBox;
        var10000.x1 += 12;
        var10000 = this.boundingBox;
        var10000.y1 += 12;
        var10000 = this.boundingBox;
        var10000.z1 += 12;
    }
}

