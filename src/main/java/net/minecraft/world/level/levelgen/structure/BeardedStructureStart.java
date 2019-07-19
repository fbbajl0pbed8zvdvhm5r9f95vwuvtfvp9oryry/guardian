package net.minecraft.world.level.levelgen.structure;

import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.feature.StructureFeature;

public abstract class BeardedStructureStart extends StructureStart {
    public BeardedStructureStart(StructureFeature<?> structureFeature, int i, int j, Biome biome, BoundingBox boundingBox, int k, long l) {
        super(structureFeature, i, j, biome, boundingBox, k, l);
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

