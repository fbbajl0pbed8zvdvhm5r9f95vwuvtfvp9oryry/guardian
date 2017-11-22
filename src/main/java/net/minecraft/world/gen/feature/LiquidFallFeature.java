package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class LiquidFallFeature extends Feature {
    private final Block liquid;

    public LiquidFallFeature(Block block) {
        this.liquid = block;
    }

    @Override
    public boolean place(World world, Random random, BlockPos blockPos) {
        if (!Block.isStone(world.getBlockState(blockPos.up()).getBlock())) {
            return false;
        }

        if (!Block.isStone(world.getBlockState(blockPos.down()).getBlock())) {
            return false;
        }

        BlockState blockState = world.getBlockState(blockPos);
        if (!blockState.isAir() && !Block.isStone(blockState.getBlock())) {
            return false;
        }

        int i = 0;
        if (Block.isStone(world.getBlockState(blockPos.west()).getBlock())) {
            i++;
        }

        if (Block.isStone(world.getBlockState(blockPos.east()).getBlock())) {
            i++;
        }

        if (Block.isStone(world.getBlockState(blockPos.north()).getBlock())) {
            i++;
        }

        if (Block.isStone(world.getBlockState(blockPos.south()).getBlock())) {
            i++;
        }

        int j = 0;
        if (world.isAir(blockPos.west())) {
            j++;
        }

        if (world.isAir(blockPos.east())) {
            j++;
        }

        if (world.isAir(blockPos.north())) {
            j++;
        }

        if (world.isAir(blockPos.south())) {
            j++;
        }

        if (i == 3 && j == 1) {
            BlockState blockState2 = this.liquid.defaultState();
            world.setBlockState(blockPos, blockState2, 2);
            world.tickBlockNow(blockPos, blockState2, random);
        }

        return true;
    }
}

