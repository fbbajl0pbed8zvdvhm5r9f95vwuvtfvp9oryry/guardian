package net.minecraft.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.biome.Biome;

public interface WorldView {
    Block getBlock(BlockPos blockPos);

    BlockEntity getBlockEntity(BlockPos blockPos);

    @Environment(EnvType.CLIENT)
    int getLightColor(BlockPos blockPos, int i);

    int getBlockMetadata(BlockPos blockPos);

    int getDirectSignal(BlockPos blockPos, Direction direction);

    @Environment(EnvType.CLIENT)
    boolean isAir(BlockPos blockPos);

    @Environment(EnvType.CLIENT)
    Biome getBiome(BlockPos blockPos);

    @Environment(EnvType.CLIENT)
    int getHeight();

    @Environment(EnvType.CLIENT)
    boolean isEmpty();
}

