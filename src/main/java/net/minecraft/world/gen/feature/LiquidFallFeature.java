package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;

public class LiquidFallFeature extends Feature<LiquidFallConfiguration> {
    public boolean place(
        WorldAccess worldAccess,
        ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator,
        Random random,
        BlockPos blockPos,
        LiquidFallConfiguration liquidFallConfiguration
    ) {
        if (!Block.isStone(worldAccess.getBlockState(blockPos.up()).getBlock())) {
            return false;
        }

        if (!Block.isStone(worldAccess.getBlockState(blockPos.down()).getBlock())) {
            return false;
        }

        BlockState blockState = worldAccess.getBlockState(blockPos);
        if (!blockState.isAir() && !Block.isStone(blockState.getBlock())) {
            return false;
        }

        int i = 0;
        int j = 0;
        if (Block.isStone(worldAccess.getBlockState(blockPos.west()).getBlock())) {
            j++;
        }

        if (Block.isStone(worldAccess.getBlockState(blockPos.east()).getBlock())) {
            j++;
        }

        if (Block.isStone(worldAccess.getBlockState(blockPos.north()).getBlock())) {
            j++;
        }

        if (Block.isStone(worldAccess.getBlockState(blockPos.south()).getBlock())) {
            j++;
        }

        int k = 0;
        if (worldAccess.isAir(blockPos.west())) {
            k++;
        }

        if (worldAccess.isAir(blockPos.east())) {
            k++;
        }

        if (worldAccess.isAir(blockPos.north())) {
            k++;
        }

        if (worldAccess.isAir(blockPos.south())) {
            k++;
        }

        if (j == 3 && k == 1) {
            BlockState blockState2 = liquidFallConfiguration.liquid.defaultState();
            worldAccess.setBlockState(blockPos, blockState2, 2);
            worldAccess.tickBlock(blockPos, blockState2);
            i++;
        }

        return i > 0;
    }
}

