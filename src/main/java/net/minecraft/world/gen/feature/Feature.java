package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public abstract class Feature {
    private final boolean notifyNeighbors;

    public Feature() {
        this(false);
    }

    public Feature(boolean var1) {
        this.notifyNeighbors = var1;
    }

    public abstract boolean place(World world, Random random, BlockPos blockPos);

    public void prepare() {
    }

    protected void setBlock(World var1, BlockPos var2, Block var3) {
        this.setBlockWithMetadata(var1, var2, var3, 0);
    }

    protected void setBlockWithMetadata(World var1, BlockPos var2, Block var3, int var4) {
        if (this.notifyNeighbors) {
            var1.setBlockWithMetadata(var2, var3, var4, 3);
        } else {
            var1.setBlockWithMetadata(var2, var3, var4, 2);
        }
    }
}

