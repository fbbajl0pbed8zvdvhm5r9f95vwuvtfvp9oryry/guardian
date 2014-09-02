package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public abstract class Feature {
    private final boolean emitNeighborBlockUpdates;

    public Feature() {
        this(false);
    }

    public Feature(boolean var1) {
        this.emitNeighborBlockUpdates = var1;
    }

    public abstract boolean generate(World world, Random random, BlockPos blockPos);

    public void setLeafRadius() {
    }

    protected void method_21821(World var1, BlockPos var2, Block var3) {
        this.method_21822(var1, var2, var3, 0);
    }

    protected void method_21822(World var1, BlockPos var2, Block var3, int var4) {
        this.setBlockStateWithoutUpdatingNeighbors(var1, var2, var3.stateFromData(var4));
    }

    protected void setBlockStateWithoutUpdatingNeighbors(World var1, BlockPos var2, BlockState var3) {
        if (this.emitNeighborBlockUpdates) {
            var1.setBlockState(var2, var3, 3);
        } else {
            var1.setBlockState(var2, var3, 2);
        }
    }
}

