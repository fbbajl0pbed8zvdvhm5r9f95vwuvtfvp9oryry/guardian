package net.minecraft.world.gen.structure;

import java.util.Random;

public abstract class StructurePiece__BlockPicker {
    protected int block;
    protected int metadata;

    protected StructurePiece__BlockPicker() {
    }

    public abstract void pick(Random random, int i, int j, int k, boolean bl);

    public int getBlock() {
        return this.block;
    }

    public int getMetadata() {
        return this.metadata;
    }
}

