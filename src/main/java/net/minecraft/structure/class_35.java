package net.minecraft.structure;

import java.util.Random;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;

public abstract class class_35 {
    protected BlockState field_10228 = Blocks.AIR.getDefaultState();

    protected class_35() {
    }

    public abstract void method_77(Random random, int i, int j, int k, boolean bl);

    public BlockState method_9276() {
        return this.field_10228;
    }
}

