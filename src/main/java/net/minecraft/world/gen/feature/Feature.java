package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.world.World;

public abstract class Feature {
    private final boolean notifyNeighbors;

    public Feature() {
        this.notifyNeighbors = false;
    }

    public Feature(boolean var1) {
        this.notifyNeighbors = var1;
    }

    public abstract boolean place(World world, Random random, int i, int j, int k);

    public void prepare(double var1, double var3, double var5) {
    }

    protected void setBlock(World var1, int var2, int var3, int var4, Block var5) {
        this.setBlockWithMetadata(var1, var2, var3, var4, var5, 0);
    }

    protected void setBlockWithMetadata(World var1, int var2, int var3, int var4, Block var5, int var6) {
        if (this.notifyNeighbors) {
            var1.setBlockWithMetadata(var2, var3, var4, var5, var6, 3);
        } else {
            var1.setBlockWithMetadata(var2, var3, var4, var5, var6, 2);
        }
    }
}

