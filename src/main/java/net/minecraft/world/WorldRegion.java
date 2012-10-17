package net.minecraft.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.Vec3dPool;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.WorldChunk;

public class WorldRegion implements WorldView {
    private int chunkX;
    private int chunkZ;
    private WorldChunk[][] chunks;
    private boolean empty;
    private World world;

    public WorldRegion(World var1, int var2, int var3, int var4, int var5, int var6, int var7) {
        this.world = var1;
        this.chunkX = var2 >> 4;
        this.chunkZ = var4 >> 4;
        int var8 = var5 >> 4;
        int var9 = var7 >> 4;
        this.chunks = new WorldChunk[var8 - this.chunkX + 1][var9 - this.chunkZ + 1];
        this.empty = true;

        for (int var10 = this.chunkX; var10 <= var8; var10++) {
            for (int var11 = this.chunkZ; var11 <= var9; var11++) {
                WorldChunk var12 = var1.getChunkAt(var10, var11);
                if (var12 != null) {
                    this.chunks[var10 - this.chunkX][var11 - this.chunkZ] = var12;
                    if (!var12.isEmpty(var3, var6)) {
                        this.empty = false;
                    }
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
    public int getBlock(int var1, int var2, int var3) {
        if (var2 < 0) {
            return 0;
        } else if (var2 >= 256) {
            return 0;
        } else {
            int var4 = (var1 >> 4) - this.chunkX;
            int var5 = (var3 >> 4) - this.chunkZ;
            if (var4 >= 0 && var4 < this.chunks.length && var5 >= 0 && var5 < this.chunks[var4].length) {
                WorldChunk var6 = this.chunks[var4][var5];
                return var6 == null ? 0 : var6.getBlockAt(var1 & 15, var2, var3 & 15);
            } else {
                return 0;
            }
        }
    }

    @Override
    public BlockEntity getBlockEntity(int var1, int var2, int var3) {
        int var4 = (var1 >> 4) - this.chunkX;
        int var5 = (var3 >> 4) - this.chunkZ;
        return this.chunks[var4][var5].getBlockEntityAt(var1 & 15, var2, var3 & 15);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public float getBrightness(int var1, int var2, int var3, int var4) {
        int var5 = this.getRawBrightness(var1, var2, var3);
        if (var5 < var4) {
            var5 = var4;
        }

        return this.world.dimension.brightnessTable[var5];
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getLightColor(int var1, int var2, int var3, int var4) {
        int var5 = this.getBrightness(LightType.SKY, var1, var2, var3);
        int var6 = this.getBrightness(LightType.BLOCK, var1, var2, var3);
        if (var6 < var4) {
            var6 = var4;
        }

        return var5 << 20 | var6 << 4;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public float getBrightness(int var1, int var2, int var3) {
        return this.world.dimension.brightnessTable[this.getRawBrightness(var1, var2, var3)];
    }

    @Environment(EnvType.CLIENT)
    public int getRawBrightness(int var1, int var2, int var3) {
        return this.getRawBrightness(var1, var2, var3, true);
    }

    @Environment(EnvType.CLIENT)
    public int getRawBrightness(int var1, int var2, int var3, boolean var4) {
        if (var1 >= -30000000 && var3 >= -30000000 && var1 < 30000000 && var3 <= 30000000) {
            if (var4) {
                int var5 = this.getBlock(var1, var2, var3);
                if (var5 == Block.STONE_SLAB.id
                    || var5 == Block.WOODEN_SLAB.id
                    || var5 == Block.FARMLAND.id
                    || var5 == Block.OAK_STAIRS.id
                    || var5 == Block.STONE_STAIRS.id) {
                    int var13 = this.getRawBrightness(var1, var2 + 1, var3, false);
                    int var7 = this.getRawBrightness(var1 + 1, var2, var3, false);
                    int var8 = this.getRawBrightness(var1 - 1, var2, var3, false);
                    int var9 = this.getRawBrightness(var1, var2, var3 + 1, false);
                    int var10 = this.getRawBrightness(var1, var2, var3 - 1, false);
                    if (var7 > var13) {
                        var13 = var7;
                    }

                    if (var8 > var13) {
                        var13 = var8;
                    }

                    if (var9 > var13) {
                        var13 = var9;
                    }

                    if (var10 > var13) {
                        var13 = var10;
                    }

                    return var13;
                }
            }

            if (var2 < 0) {
                return 0;
            }

            if (var2 >= 256) {
                int var12 = 15 - this.world.ambientDarkness;
                if (var12 < 0) {
                    var12 = 0;
                }

                return var12;
            } else {
                int var11 = (var1 >> 4) - this.chunkX;
                int var6 = (var3 >> 4) - this.chunkZ;
                return this.chunks[var11][var6].getActualLightAt(var1 & 15, var2, var3 & 15, this.world.ambientDarkness);
            }
        } else {
            return 15;
        }
    }

    @Override
    public int getBlockMetadata(int var1, int var2, int var3) {
        if (var2 < 0) {
            return 0;
        }

        if (var2 >= 256) {
            return 0;
        }

        int var4 = (var1 >> 4) - this.chunkX;
        int var5 = (var3 >> 4) - this.chunkZ;
        return this.chunks[var4][var5].getBlockMetadataAt(var1 & 15, var2, var3 & 15);
    }

    @Override
    public Material getMaterial(int var1, int var2, int var3) {
        int var4 = this.getBlock(var1, var2, var3);
        return var4 == 0 ? Material.AIR : Block.BY_ID[var4].material;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Biome getBiome(int var1, int var2) {
        return this.world.getBiome(var1, var2);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isSolidRender(int var1, int var2, int var3) {
        Block var4 = Block.BY_ID[this.getBlock(var1, var2, var3)];
        return var4 == null ? false : var4.isSolidRender();
    }

    @Override
    public boolean isSolidBlock(int var1, int var2, int var3) {
        Block var4 = Block.BY_ID[this.getBlock(var1, var2, var3)];
        return var4 == null ? false : var4.material.blocksMovement() && var4.isCube();
    }

    @Override
    public Vec3dPool getVec3dPool() {
        return this.world.getVec3dPool();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean hasSolidTop(int var1, int var2, int var3) {
        Block var4 = Block.BY_ID[this.getBlock(var1, var2, var3)];
        if (var4 == null) {
            return false;
        } else if (var4.material.isSolidBlocking() && var4.isCube()) {
            return true;
        } else if (var4 instanceof StairsBlock) {
            return (this.getBlockMetadata(var1, var2, var3) & 4) == 4;
        } else {
            return var4 instanceof SlabBlock ? (this.getBlockMetadata(var1, var2, var3) & 8) == 8 : false;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isAir(int var1, int var2, int var3) {
        Block var4 = Block.BY_ID[this.getBlock(var1, var2, var3)];
        return var4 == null;
    }

    @Environment(EnvType.CLIENT)
    public int getBrightness(LightType var1, int var2, int var3, int var4) {
        if (var3 < 0) {
            var3 = 0;
        }

        if (var3 >= 256) {
            var3 = 255;
        }

        if (var3 >= 0 && var3 < 256 && var2 >= -30000000 && var4 >= -30000000 && var2 < 30000000 && var4 <= 30000000) {
            if (Block.USES_NEIGHBOR_LIGHT[this.getBlock(var2, var3, var4)]) {
                int var10 = this.getLight(var1, var2, var3 + 1, var4);
                int var11 = this.getLight(var1, var2 + 1, var3, var4);
                int var7 = this.getLight(var1, var2 - 1, var3, var4);
                int var8 = this.getLight(var1, var2, var3, var4 + 1);
                int var9 = this.getLight(var1, var2, var3, var4 - 1);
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
                int var5 = (var2 >> 4) - this.chunkX;
                int var6 = (var4 >> 4) - this.chunkZ;
                return this.chunks[var5][var6].getLightAt(var1, var2 & 15, var3, var4 & 15);
            }
        } else {
            return var1.defaultValue;
        }
    }

    @Environment(EnvType.CLIENT)
    public int getLight(LightType var1, int var2, int var3, int var4) {
        if (var3 < 0) {
            var3 = 0;
        }

        if (var3 >= 256) {
            var3 = 255;
        }

        if (var3 >= 0 && var3 < 256 && var2 >= -30000000 && var4 >= -30000000 && var2 < 30000000 && var4 <= 30000000) {
            int var5 = (var2 >> 4) - this.chunkX;
            int var6 = (var4 >> 4) - this.chunkZ;
            return this.chunks[var5][var6].getLightAt(var1, var2 & 15, var3, var4 & 15);
        } else {
            return var1.defaultValue;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getHeight() {
        return 256;
    }

    @Override
    public boolean hasDirectSignal(int var1, int var2, int var3, int var4) {
        int var5 = this.getBlock(var1, var2, var3);
        return var5 == 0 ? false : Block.BY_ID[var5].hasDirectSignal(this, var1, var2, var3, var4);
    }
}

