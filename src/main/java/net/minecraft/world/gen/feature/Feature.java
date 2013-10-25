package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.world.World;

public abstract class Feature {
    private final boolean emitNeighborBlockUpdates;

    public Feature() {
        this.emitNeighborBlockUpdates = false;
    }

    public Feature(boolean var1) {
        this.emitNeighborBlockUpdates = var1;
    }

    public abstract boolean method_4028(World world, Random random, int x, int y, int z);

    public void method_4025(double var1, double var3, double var5) {
    }

    protected void method_4026(World var1, int var2, int var3, int var4, Block var5) {
        this.method_4027(var1, var2, var3, var4, var5, 0);
    }

    protected void method_4027(World var1, int var2, int var3, int var4, Block var5, int var6) {
        if (this.emitNeighborBlockUpdates) {
            var1.setBlock(var2, var3, var4, var5, var6, 3);
        } else {
            var1.setBlock(var2, var3, var4, var5, var6, 2);
        }
    }
}

