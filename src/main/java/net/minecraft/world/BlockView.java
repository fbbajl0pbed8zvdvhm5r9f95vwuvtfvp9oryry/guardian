package net.minecraft.world;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.level.LevelGeneratorType;

public interface BlockView {
    @Nullable
    BlockEntity getBlockEntity(BlockPos pos);

    @Environment(EnvType.CLIENT)
    int getLight(BlockPos pos, int minBlockLight);

    BlockState getBlockState(BlockPos pos);

    boolean isAir(BlockPos pos);

    @Environment(EnvType.CLIENT)
    Biome getBiome(BlockPos pos);

    @Environment(EnvType.CLIENT)
    boolean isEmpty();

    int getStrongRedstonePower(BlockPos pos, Direction direction);

    @Environment(EnvType.CLIENT)
    LevelGeneratorType getGeneratorType();
}

