package net.minecraft.world.chunk;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_5093;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.world.BlockView;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;

public class ChunkCache implements BlockView {
    private int minX;
    private int minZ;
    private Chunk[][] chunks;
    private boolean empty;
    private World world;

    public ChunkCache(World var1, int var2, int var3, int var4, int var5, int var6, int var7, int var8) {
        this.world = var1;
        this.minX = var2 - var8 >> 4;
        this.minZ = var4 - var8 >> 4;
        int var9 = var5 + var8 >> 4;
        int var10 = var7 + var8 >> 4;
        this.chunks = new Chunk[var9 - this.minX + 1][var10 - this.minZ + 1];
        this.empty = true;

        for (int var11 = this.minX; var11 <= var9; var11++) {
            for (int var12 = this.minZ; var12 <= var10; var12++) {
                Chunk var13 = var1.getChunk(var11, var12);
                if (var13 != null) {
                    this.chunks[var11 - this.minX][var12 - this.minZ] = var13;
                }
            }
        }

        for (int var14 = var2 >> 4; var14 <= var5 >> 4; var14++) {
            for (int var15 = var4 >> 4; var15 <= var7 >> 4; var15++) {
                Chunk var16 = this.chunks[var14 - this.minX][var15 - this.minZ];
                if (var16 != null && !var16.areSectionsEmptyBetween(var3, var6)) {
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
    public Block getBlock(int var1, int var2, int var3) {
        Block var4 = Blocks.AIR;
        if (var2 >= 0 && var2 < 256) {
            int var5 = (var1 >> 4) - this.minX;
            int var6 = (var3 >> 4) - this.minZ;
            if (var5 >= 0 && var5 < this.chunks.length && var6 >= 0 && var6 < this.chunks[var5].length) {
                Chunk var7 = this.chunks[var5][var6];
                if (var7 != null) {
                    var4 = var7.getBlock(var1 & 15, var2, var3 & 15);
                }
            }
        }

        return var4;
    }

    @Override
    public BlockEntity getBlockEntity(int var1, int var2, int var3) {
        int var4 = (var1 >> 4) - this.minX;
        int var5 = (var3 >> 4) - this.minZ;
        return this.chunks[var4][var5].getBlockEntity(var1 & 15, var2, var3 & 15);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getLightmapCoordinates(int var1, int var2, int var3, int var4) {
        int var5 = this.method_3805(LightType.SKY, var1, var2, var3);
        int var6 = this.method_3805(LightType.BLOCK, var1, var2, var3);
        if (var6 < var4) {
            var6 = var4;
        }

        return var5 << 20 | var6 << 4;
    }

    @Override
    public int getBlockData(int var1, int var2, int var3) {
        if (var2 < 0) {
            return 0;
        }

        if (var2 >= 256) {
            return 0;
        }

        int var4 = (var1 >> 4) - this.minX;
        int var5 = (var3 >> 4) - this.minZ;
        return this.chunks[var4][var5].getBlockData(var1 & 15, var2, var3 & 15);
    }

    @Override
    public class_5093 method_22399() {
        return this.world.method_22399();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Biome getBiome(int var1, int var2) {
        return this.world.getBiome(var1, var2);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isAir(int var1, int var2, int var3) {
        return this.getBlock(var1, var2, var3).getMaterial() == Material.AIR;
    }

    @Environment(EnvType.CLIENT)
    public int method_3805(LightType var1, int var2, int var3, int var4) {
        if (var3 < 0) {
            var3 = 0;
        }

        if (var3 >= 256) {
            var3 = 255;
        }

        if (var3 < 0 || var3 >= 256 || var2 < -30000000 || var4 < -30000000 || var2 >= 30000000 || var4 > 30000000) {
            return var1.defaultValue;
        }

        if (var1 == LightType.SKY && this.world.dimension.hasNoSkylight) {
            return 0;
        }

        if (this.getBlock(var2, var3, var4).usesNeighbourLight()) {
            int var10 = this.method_3807(var1, var2, var3 + 1, var4);
            int var11 = this.method_3807(var1, var2 + 1, var3, var4);
            int var7 = this.method_3807(var1, var2 - 1, var3, var4);
            int var8 = this.method_3807(var1, var2, var3, var4 + 1);
            int var9 = this.method_3807(var1, var2, var3, var4 - 1);
            if (var11 > var10) {
                var10 = var11;
            }

            if (var7 > var10) {
                var10 = var7;
            }

            if (var8 > var10) {
                var10 = var8;
            }

            if (var9 > var10) {
                var10 = var9;
            }

            return var10;
        } else {
            int var5 = (var2 >> 4) - this.minX;
            int var6 = (var4 >> 4) - this.minZ;
            return this.chunks[var5][var6].method_3890(var1, var2 & 15, var3, var4 & 15);
        }
    }

    @Environment(EnvType.CLIENT)
    public int method_3807(LightType var1, int var2, int var3, int var4) {
        if (var3 < 0) {
            var3 = 0;
        }

        if (var3 >= 256) {
            var3 = 255;
        }

        if (var3 >= 0 && var3 < 256 && var2 >= -30000000 && var4 >= -30000000 && var2 < 30000000 && var4 <= 30000000) {
            int var5 = (var2 >> 4) - this.minX;
            int var6 = (var4 >> 4) - this.minZ;
            return this.chunks[var5][var6].method_3890(var1, var2 & 15, var3, var4 & 15);
        } else {
            return var1.defaultValue;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getMaxBuildHeight() {
        return 256;
    }

    @Override
    public int getStrongRedstonePower(int var1, int var2, int var3, int var4) {
        return this.getBlock(var1, var2, var3).getStrongRedstonePower(this, var1, var2, var3, var4);
    }
}

