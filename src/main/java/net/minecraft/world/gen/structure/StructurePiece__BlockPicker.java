package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;

public abstract class StructurePiece__BlockPicker {
    protected BlockState state = Blocks.AIR.defaultState();

    protected StructurePiece__BlockPicker() {
    }

    public abstract void pick(Random random, int i, int j, int k, boolean bl);

    public BlockState getBlockState() {
        return this.state;
    }
}

