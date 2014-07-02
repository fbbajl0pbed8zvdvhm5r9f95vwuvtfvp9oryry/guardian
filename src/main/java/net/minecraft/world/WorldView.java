package net.minecraft.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.WorldGeneratorType;

public interface WorldView {
    BlockEntity getBlockEntity(BlockPos blockPos);

    @Environment(EnvType.CLIENT)
    int getLightColor(BlockPos blockPos, int i);

    BlockState getBlockState(BlockPos blockPos);

    int getBlockMetadata(BlockPos blockPos);

    @Environment(EnvType.CLIENT)
    boolean isAir(BlockPos blockPos);

    @Environment(EnvType.CLIENT)
    Biome getBiome(BlockPos blockPos);

    @Environment(EnvType.CLIENT)
    boolean isEmpty();

    int getDirectSignal(BlockPos blockPos, Direction direction);

    @Environment(EnvType.CLIENT)
    WorldGeneratorType getGeneratorType();
}

