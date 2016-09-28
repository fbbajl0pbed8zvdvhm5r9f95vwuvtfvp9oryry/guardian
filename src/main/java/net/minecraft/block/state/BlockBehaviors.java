package net.minecraft.block.state;

import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public interface BlockBehaviors {
    boolean doEvent(World world, BlockPos blockPos, int i, int j);

    void neighborChanged(World world, BlockPos blockPos, Block block, BlockPos blockPos2);
}

