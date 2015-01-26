package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public abstract class Feature {
    private final boolean notifyNeighbors;

    public Feature() {
        this(false);
    }

    public Feature(boolean bl) {
        this.notifyNeighbors = bl;
    }

    public abstract boolean place(World world, Random random, BlockPos blockPos);

    public void prepare() {
    }

    protected void setBlockState(World world, BlockPos blockPos, BlockState blockState) {
        if (this.notifyNeighbors) {
            world.setBlockState(blockPos, blockState, 3);
        } else {
            world.setBlockState(blockPos, blockState, 2);
        }
    }
}

