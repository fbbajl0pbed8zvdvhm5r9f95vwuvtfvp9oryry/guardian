package net.minecraft.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_5093;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.world.biome.Biome;

public interface BlockView {
    Block getBlock(int x, int y, int z);

    BlockEntity getBlockEntity(int x, int y, int z);

    @Environment(EnvType.CLIENT)
    int getLightmapCoordinates(int x, int y, int z, int min);

    int getBlockData(int x, int y, int z);

    class_5093 method_22399();

    @Environment(EnvType.CLIENT)
    boolean isAir(int x, int y, int z);

    @Environment(EnvType.CLIENT)
    Biome getBiome(int x, int z);

    @Environment(EnvType.CLIENT)
    int getMaxBuildHeight();

    @Environment(EnvType.CLIENT)
    boolean isEmpty();

    int getStrongRedstonePower(int x, int y, int z, int direction);
}

