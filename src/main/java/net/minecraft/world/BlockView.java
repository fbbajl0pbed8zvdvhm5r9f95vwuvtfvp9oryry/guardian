package net.minecraft.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.Vec3dPool;
import net.minecraft.world.biome.Biome;

public interface BlockView {
    int getBlock(int x, int y, int z);

    BlockEntity getBlockEntity(int x, int y, int z);

    @Environment(EnvType.CLIENT)
    int getLightmapCoordinates(int x, int y, int z, int min);

    @Environment(EnvType.CLIENT)
    float method_3779(int i, int j, int k, int l);

    @Environment(EnvType.CLIENT)
    float getBrightness(int x, int y, int z);

    int getBlockData(int x, int y, int z);

    Material getMaterial(int x, int y, int z);

    @Environment(EnvType.CLIENT)
    boolean isTransparent(int x, int y, int z);

    boolean isBlockSolid(int x, int y, int z);

    Vec3dPool getVectorPool();

    @Environment(EnvType.CLIENT)
    boolean isAir(int x, int y, int z);

    @Environment(EnvType.CLIENT)
    Biome getBiome(int x, int z);

    @Environment(EnvType.CLIENT)
    int getMaxBuildHeight();

    @Environment(EnvType.CLIENT)
    boolean isEmpty();

    @Environment(EnvType.CLIENT)
    boolean isTopSolid(int x, int y, int z);

    int getStrongRedstonePower(int x, int y, int z, int direction);
}

