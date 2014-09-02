package net.minecraft.world.chunk;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2251;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.level.LevelGeneratorType;

public class ChunkCache implements BlockView {
    protected int minX;
    protected int minZ;
    protected Chunk[][] chunks;
    protected boolean empty;
    protected World world;

    public ChunkCache(World var1, BlockPos var2, BlockPos var3, int var4) {
        this.world = var1;
        this.minX = var2.getX() - var4 >> 4;
        this.minZ = var2.getZ() - var4 >> 4;
        int var5 = var3.getX() + var4 >> 4;
        int var6 = var3.getZ() + var4 >> 4;
        this.chunks = new Chunk[var5 - this.minX + 1][var6 - this.minZ + 1];
        this.empty = true;

        for (int var7 = this.minX; var7 <= var5; var7++) {
            for (int var8 = this.minZ; var8 <= var6; var8++) {
                this.chunks[var7 - this.minX][var8 - this.minZ] = var1.getChunk(var7, var8);
            }
        }

        for (int var10 = var2.getX() >> 4; var10 <= var3.getX() >> 4; var10++) {
            for (int var11 = var2.getZ() >> 4; var11 <= var3.getZ() >> 4; var11++) {
                Chunk var9 = this.chunks[var10 - this.minX][var11 - this.minZ];
                if (var9 != null && !var9.areSectionsEmptyBetween(var2.getY(), var3.getY())) {
                    this.empty = false;
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isEmpty() {
        return this.empty;
    }

    @Override
    public BlockEntity getBlockEntity(BlockPos var1) {
        int var2 = (var1.getX() >> 4) - this.minX;
        int var3 = (var1.getZ() >> 4) - this.minZ;
        return this.chunks[var2][var3].method_9138(var1, class_2251.IMMEDIATE);
    }

    @Override
    public BlockState getBlockState(BlockPos var1) {
        if (var1.getY() >= 0 && var1.getY() < 256) {
            int var2 = (var1.getX() >> 4) - this.minX;
            int var3 = (var1.getZ() >> 4) - this.minZ;
            if (var2 >= 0 && var2 < this.chunks.length && var3 >= 0 && var3 < this.chunks[var2].length) {
                Chunk var4 = this.chunks[var2][var3];
                if (var4 != null) {
                    return var4.method_9154(var1);
                }
            }
        }

        return Blocks.AIR.getDefaultState();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getLight(BlockPos var1, int var2) {
        int var3 = this.getLightAtPos(LightType.SKY, var1);
        int var4 = this.getLightAtPos(LightType.BLOCK, var1);
        if (var4 < var2) {
            var4 = var2;
        }

        return var3 << 20 | var4 << 4;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Biome getBiome(BlockPos var1) {
        return this.world.getBiome(var1);
    }

    @Environment(EnvType.CLIENT)
    private int getLightAtPos(LightType var1, BlockPos var2) {
        if (var1 == LightType.SKY && this.world.dimension.hasNoSkylight()) {
            return 0;
        }

        if (var2.getY() >= 0 && var2.getY() < 256) {
            if (this.getBlockState(var2).getBlock().usesNeighbourLight()) {
                int var9 = 0;

                for (Direction var7 : Direction.values()) {
                    int var8 = this.method_8586(var1, var2.offset(var7));
                    if (var8 > var9) {
                        var9 = var8;
                    }

                    if (var9 >= 15) {
                        return var9;
                    }
                }

                return var9;
            } else {
                int var3 = (var2.getX() >> 4) - this.minX;
                int var4 = (var2.getZ() >> 4) - this.minZ;
                return this.chunks[var3][var4].getLightAtPos(var1, var2);
            }
        } else {
            return var1.defaultValue;
        }
    }

    @Override
    public boolean isAir(BlockPos var1) {
        return this.getBlockState(var1).getBlock().getMaterial() == Material.AIR;
    }

    @Override
    public int getStrongRedstonePower(BlockPos var1, Direction var2) {
        BlockState var3 = this.getBlockState(var1);
        return var3.getBlock().getStrongRedstonePower(this, var1, var3, var2);
    }

    @Environment(EnvType.CLIENT)
    public int method_8586(LightType var1, BlockPos var2) {
        if (var2.getY() >= 0 && var2.getY() < 256) {
            int var3 = (var2.getX() >> 4) - this.minX;
            int var4 = (var2.getZ() >> 4) - this.minZ;
            return this.chunks[var3][var4].getLightAtPos(var1, var2);
        } else {
            return var1.defaultValue;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public LevelGeneratorType getGeneratorType() {
        return this.world.getGeneratorType();
    }
}

