package net.minecraft.structure;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;

public abstract class class_35 {
    protected Block field_7541 = Blocks.AIR;
    protected int field_68;

    protected class_35() {
    }

    public abstract void method_77(Random random, int i, int j, int k, boolean bl);

    public Block method_76() {
        return this.field_7541;
    }

    public int method_78() {
        return this.field_68;
    }
}

