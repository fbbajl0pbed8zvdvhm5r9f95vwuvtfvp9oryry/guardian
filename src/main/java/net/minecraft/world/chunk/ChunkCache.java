package net.minecraft.world.chunk;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.Vec3dPool;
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

    public ChunkCache(World var1, int var2, int var3, int var4, int var5, int var6, int var7) {
        this.world = var1;
        this.minX = var2 >> 4;
        this.minZ = var4 >> 4;
        int var8 = var5 >> 4;
        int var9 = var7 >> 4;
        this.chunks = new Chunk[var8 - this.minX + 1][var9 - this.minZ + 1];
        this.empty = true;

        for (int var10 = this.minX; var10 <= var8; var10++) {
            for (int var11 = this.minZ; var11 <= var9; var11++) {
                Chunk var12 = var1.getChunk(var10, var11);
                if (var12 != null) {
                    this.chunks[var10 - this.minX][var11 - this.minZ] = var12;
                    if (!var12.areSectionsEmptyBetween(var3, var6)) {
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
            int var4 = (var1 >> 4) - this.minX;
            int var5 = (var3 >> 4) - this.minZ;
            if (var4 >= 0 && var4 < this.chunks.length && var5 >= 0 && var5 < this.chunks[var4].length) {
                Chunk var6 = this.chunks[var4][var5];
                return var6 == null ? 0 : var6.getBlock(var1 & 15, var2, var3 & 15);
            } else {
                return 0;
            }
        }
    }

    @Override
    public BlockEntity getBlockEntity(int var1, int var2, int var3) {
        int var4 = (var1 >> 4) - this.minX;
        int var5 = (var3 >> 4) - this.minZ;
        return this.chunks[var4][var5].getBlockEntity(var1 & 15, var2, var3 & 15);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public float method_3779(int var1, int var2, int var3, int var4) {
        int var5 = this.method_3806(var1, var2, var3);
        if (var5 < var4) {
            var5 = var4;
        }

        return this.world.dimension.lightLevelToBrightness[var5];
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

    @Environment(EnvType.CLIENT)
    @Override
    public float getBrightness(int var1, int var2, int var3) {
        return this.world.dimension.lightLevelToBrightness[this.method_3806(var1, var2, var3)];
    }

    @Environment(EnvType.CLIENT)
    public int method_3806(int var1, int var2, int var3) {
        return this.method_3804(var1, var2, var3, true);
    }

    @Environment(EnvType.CLIENT)
    public int method_3804(int var1, int var2, int var3, boolean var4) {
        if (var1 >= -30000000 && var3 >= -30000000 && var1 < 30000000 && var3 <= 30000000) {
            if (var4) {
                int var5 = this.getBlock(var1, var2, var3);
                if (var5 == Block.STONE_SLAB.id
                    || var5 == Block.WOODEN_SLAB.id
                    || var5 == Block.FARMLAND.id
                    || var5 == Block.WOODEN_STAIRS.id
                    || var5 == Block.STONE_STAIRS.id) {
                    int var13 = this.method_3804(var1, var2 + 1, var3, false);
                    int var7 = this.method_3804(var1 + 1, var2, var3, false);
                    int var8 = this.method_3804(var1 - 1, var2, var3, false);
                    int var9 = this.method_3804(var1, var2, var3 + 1, false);
                    int var10 = this.method_3804(var1, var2, var3 - 1, false);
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
                int var11 = (var1 >> 4) - this.minX;
                int var6 = (var3 >> 4) - this.minZ;
                return this.chunks[var11][var6].method_3905(var1 & 15, var2, var3 & 15, this.world.ambientDarkness);
            }
        } else {
            return 15;
        }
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
    public Material getMaterial(int var1, int var2, int var3) {
        int var4 = this.getBlock(var1, var2, var3);
        return var4 == 0 ? Material.AIR : Block.BLOCKS[var4].material;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Biome getBiome(int var1, int var2) {
        return this.world.getBiome(var1, var2);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isTransparent(int var1, int var2, int var3) {
        Block var4 = Block.BLOCKS[this.getBlock(var1, var2, var3)];
        return var4 == null ? false : var4.hasTransparency();
    }

    @Override
    public boolean isBlockSolid(int var1, int var2, int var3) {
        Block var4 = Block.BLOCKS[this.getBlock(var1, var2, var3)];
        return var4 == null ? false : var4.material.blocksMovement() && var4.renderAsNormalBlock();
    }

    @Override
    public Vec3dPool getVectorPool() {
        return this.world.getVectorPool();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isTopSolid(int var1, int var2, int var3) {
        Block var4 = Block.BLOCKS[this.getBlock(var1, var2, var3)];
        if (var4 == null) {
            return false;
        } else if (var4.material.isOpaque() && var4.renderAsNormalBlock()) {
            return true;
        } else if (var4 instanceof StairsBlock) {
            return (this.getBlockData(var1, var2, var3) & 4) == 4;
        } else {
            return var4 instanceof SlabBlock ? (this.getBlockData(var1, var2, var3) & 8) == 8 : false;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isAir(int var1, int var2, int var3) {
        Block var4 = Block.BLOCKS[this.getBlock(var1, var2, var3)];
        return var4 == null;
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

        if (Block.field_498[this.getBlock(var2, var3, var4)]) {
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
        int var5 = this.getBlock(var1, var2, var3);
        return var5 == 0 ? 0 : Block.BLOCKS[var5].getStrongRedstonePower(this, var1, var2, var3, var4);
    }
}

