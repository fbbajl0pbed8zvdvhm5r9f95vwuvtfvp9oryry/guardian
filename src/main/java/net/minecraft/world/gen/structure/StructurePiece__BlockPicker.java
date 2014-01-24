package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;

public abstract class StructurePiece__BlockPicker {
    protected Block block = Blocks.AIR;
    protected int metadata;

    protected StructurePiece__BlockPicker() {
    }

    public abstract void pick(Random random, int i, int j, int k, boolean bl);

    public Block getBlock() {
        return this.block;
    }

    public int getMetadata() {
        return this.metadata;
    }
}

