package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;

public class LiquidPocketFeature extends Feature<LiquidPocketConfiguration> {
    public boolean place(
        WorldAccess worldAccess,
        ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator,
        Random random,
        BlockPos blockPos,
        LiquidPocketConfiguration liquidPocketConfiguration
    ) {
        if (worldAccess.getBlockState(blockPos.up()).getBlock() != Blocks.NETHERRACK) {
            return false;
        }

        if (!worldAccess.getBlockState(blockPos).isAir() && worldAccess.getBlockState(blockPos).getBlock() != Blocks.NETHERRACK) {
            return false;
        }

        int i = 0;
        if (worldAccess.getBlockState(blockPos.west()).getBlock() == Blocks.NETHERRACK) {
            i++;
        }

        if (worldAccess.getBlockState(blockPos.east()).getBlock() == Blocks.NETHERRACK) {
            i++;
        }

        if (worldAccess.getBlockState(blockPos.north()).getBlock() == Blocks.NETHERRACK) {
            i++;
        }

        if (worldAccess.getBlockState(blockPos.south()).getBlock() == Blocks.NETHERRACK) {
            i++;
        }

        if (worldAccess.getBlockState(blockPos.down()).getBlock() == Blocks.NETHERRACK) {
            i++;
        }

        int j = 0;
        if (worldAccess.isAir(blockPos.west())) {
            j++;
        }

        if (worldAccess.isAir(blockPos.east())) {
            j++;
        }

        if (worldAccess.isAir(blockPos.north())) {
            j++;
        }

        if (worldAccess.isAir(blockPos.south())) {
            j++;
        }

        if (worldAccess.isAir(blockPos.down())) {
            j++;
        }

        if (!liquidPocketConfiguration.avoidAir && i == 4 && j == 1 || i == 5) {
            BlockState blockState = Blocks.FLOWING_LAVA.defaultState();
            worldAccess.setBlockState(blockPos, blockState, 2);
            worldAccess.tickBlock(blockPos, blockState);
        }

        return true;
    }
}

