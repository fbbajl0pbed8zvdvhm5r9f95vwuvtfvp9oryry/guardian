package net.minecraft.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.WorldChunk;

public class WorldRegion implements WorldView {
    private int chunkX;
    private int chunkZ;
    private WorldChunk[][] chunks;
    private boolean empty;
    private World world;

    public WorldRegion(World var1, BlockPos var2, BlockPos var3, int var4) {
        this.world = var1;
        this.chunkX = var2.getX() - var4 >> 4;
        this.chunkZ = var2.getZ() - var4 >> 4;
        int var5 = var3.getX() + var4 >> 4;
        int var6 = var3.getZ() + var4 >> 4;
        this.chunks = new WorldChunk[var5 - this.chunkX + 1][var6 - this.chunkZ + 1];
        this.empty = true;

        for (int var7 = this.chunkX; var7 <= var5; var7++) {
            for (int var8 = this.chunkZ; var8 <= var6; var8++) {
                WorldChunk var9 = var1.getChunkAt(var7, var8);
                if (var9 != null) {
                    this.chunks[var7 - this.chunkX][var8 - this.chunkZ] = var9;
                }
            }
        }

        for (int var10 = var2.getX() >> 4; var10 <= var3.getX() >> 4; var10++) {
            for (int var11 = var2.getZ() >> 4; var11 <= var3.getZ() >> 4; var11++) {
                WorldChunk var12 = this.chunks[var10 - this.chunkX][var11 - this.chunkZ];
                if (var12 != null && !var12.isEmpty(var2.getY(), var3.getY())) {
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
    public Block getBlock(BlockPos var1) {
        Block var2 = Blocks.AIR;
        if (var1.getY() >= 0 && var1.getY() < 256) {
            int var3 = (var1.getX() >> 4) - this.chunkX;
            int var4 = (var1.getZ() >> 4) - this.chunkZ;
            if (var3 >= 0 && var3 < this.chunks.length && var4 >= 0 && var4 < this.chunks[var3].length) {
                WorldChunk var5 = this.chunks[var3][var4];
                if (var5 != null) {
                    var2 = var5.getBlock(var1);
                }
            }
        }

        return var2;
    }

    @Override
    public BlockEntity getBlockEntity(BlockPos var1) {
        int var2 = (var1.getX() >> 4) - this.chunkX;
        int var3 = (var1.getZ() >> 4) - this.chunkZ;
        return this.chunks[var2][var3].getBlockEntity(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getLightColor(BlockPos var1, int var2) {
        int var3 = this.getBrightness(LightType.SKY, var1);
        int var4 = this.getBrightness(LightType.BLOCK, var1);
        if (var4 < var2) {
            var4 = var2;
        }

        return var3 << 20 | var4 << 4;
    }

    @Override
    public BlockState getBlockState(BlockPos var1) {
        if (var1.getY() >= 0 && var1.getY() < 256) {
            int var2 = (var1.getX() >> 4) - this.chunkX;
            int var3 = (var1.getZ() >> 4) - this.chunkZ;
            if (var2 >= 0 && var2 < this.chunks.length && var3 >= 0 && var3 < this.chunks[var2].length) {
                WorldChunk var4 = this.chunks[var2][var3];
                if (var4 != null) {
                    return var4.getBlockState(var1);
                }
            }
        }

        return Blocks.AIR.getStateFromMetadata(0);
    }

    @Override
    public int getBlockMetadata(BlockPos var1) {
        if (var1.getY() < 0) {
            return 0;
        }

        if (var1.getY() >= 256) {
            return 0;
        }

        int var2 = (var1.getX() >> 4) - this.chunkX;
        int var3 = (var1.getZ() >> 4) - this.chunkZ;
        return this.chunks[var2][var3].getBlockMetadata(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Biome getBiome(BlockPos var1) {
        return this.world.getBiome(var1);
    }

    @Environment(EnvType.CLIENT)
    private int getBrightness(LightType var1, BlockPos var2) {
        if (var1 == LightType.SKY && this.world.dimension.hasNoSky()) {
            return 0;
        }

        if (var2.getY() < 0) {
            return var1.defaultValue;
        }

        if (var2.getY() >= 256) {
            return var1.defaultValue;
        }

        if (var2.getX() >= -30000000 && var2.getZ() >= -30000000 && var2.getX() < 30000000 && var2.getZ() <= 30000000) {
            if (this.getBlock(var2).usesNeighborLight()) {
                int var9 = 0;

                for (Direction var7 : Direction.values()) {
                    int var8 = this.getLight(var1, var2.offset(var7));
                    if (var8 > var9) {
                        var9 = var8;
                    }

                    if (var9 >= 15) {
                        return var9;
                    }
                }

                return var9;
            } else {
                int var3 = (var2.getX() >> 4) - this.chunkX;
                int var4 = (var2.getZ() >> 4) - this.chunkZ;
                return this.chunks[var3][var4].getLight(var1, var2);
            }
        } else {
            return var1.defaultValue;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isAir(BlockPos var1) {
        return this.getBlock(var1).getMaterial() == Material.AIR;
    }

    @Environment(EnvType.CLIENT)
    public int getLight(LightType var1, BlockPos var2) {
        if (var2.getY() < 0) {
            return var1.defaultValue;
        } else if (var2.getY() >= 256) {
            return var1.defaultValue;
        } else if (var2.getX() >= -30000000 && var2.getZ() >= -30000000 && var2.getX() < 30000000 && var2.getZ() <= 30000000) {
            int var3 = (var2.getX() >> 4) - this.chunkX;
            int var4 = (var2.getZ() >> 4) - this.chunkZ;
            return this.chunks[var3][var4].getLight(var1, var2);
        } else {
            return var1.defaultValue;
        }
    }

    @Override
    public int getDirectSignal(BlockPos var1, Direction var2) {
        BlockState var3 = this.getBlockState(var1);
        return var3.getBlock().getDirectSignal(this, var1, var3, var2);
    }
}

