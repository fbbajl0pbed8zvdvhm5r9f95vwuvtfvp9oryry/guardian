package net.minecraft.block;

import java.util.Random;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public interface Fertilizable {
    boolean canGrow(World world, BlockPos blockPos, boolean bl);

    boolean canBeFertilized(World world, Random random, BlockPos blockPos);

    void grow(World world, Random random, BlockPos blockPos);
}

