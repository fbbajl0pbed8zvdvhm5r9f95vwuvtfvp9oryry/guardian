package net.minecraft.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.Vec3dPool;
import net.minecraft.world.biome.Biome;

public interface WorldView {
    Block getBlock(int i, int j, int k);

    BlockEntity getBlockEntity(int i, int j, int k);

    @Environment(EnvType.CLIENT)
    int getLightColor(int i, int j, int k, int l);

    @Environment(EnvType.CLIENT)
    float getBrightness(int i, int j, int k, int l);

    @Environment(EnvType.CLIENT)
    float getBrightness(int i, int j, int k);

    int getBlockMetadata(int i, int j, int k);

    Material getMaterial(int i, int j, int k);

    @Environment(EnvType.CLIENT)
    boolean isSolidRender(int i, int j, int k);

    boolean isSolidBlock(int i, int j, int k);

    Vec3dPool getVec3dPool();

    @Environment(EnvType.CLIENT)
    boolean isAir(int i, int j, int k);

    @Environment(EnvType.CLIENT)
    Biome getBiome(int i, int j);

    @Environment(EnvType.CLIENT)
    int getHeight();

    @Environment(EnvType.CLIENT)
    boolean isEmpty();

    @Environment(EnvType.CLIENT)
    boolean hasSolidTop(int i, int j, int k);

    int getDirectSignal(int i, int j, int k, int l);
}

