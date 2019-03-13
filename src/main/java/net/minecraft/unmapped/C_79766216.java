package net.minecraft.unmapped;

import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.structure.StructureBox;
import net.minecraft.world.gen.structure.StructureFeature;
import net.minecraft.world.gen.structure.StructureStart;

public abstract class C_79766216 extends StructureStart {
    public C_79766216(StructureFeature<?> structureFeature, int i, int j, Biome biome, StructureBox structureBox, int k, long l) {
        super(structureFeature, i, j, biome, structureBox, k, l);
    }

    @Override
    protected void findBounds() {
        super.findBounds();
        int i = 12;
        this.bounds.minX -= 12;
        this.bounds.minY -= 12;
        this.bounds.minZ -= 12;
        this.bounds.maxX += 12;
        this.bounds.maxY += 12;
        this.bounds.maxZ += 12;
    }
}

