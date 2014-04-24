package net.minecraft.world.biome;

import java.util.Arrays;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.DirtBlock__Variant;
import net.minecraft.block.SandBlock__Variant;
import net.minecraft.block.material.Material;
import net.minecraft.item.DyeColor;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.AbstractTreeFeature;
import net.minecraft.world.gen.noise.PerlinSimplexNoise;

public class MesaBiome extends Biome {
    private byte[] clayLayers;
    private long seed;
    private PerlinSimplexNoise clayPillarNoise;
    private PerlinSimplexNoise claySurfaceNoise;
    private PerlinSimplexNoise clayOffsetNoise;
    private boolean mutated;
    private boolean hasTrees;

    public MesaBiome(int var1, boolean var2, boolean var3) {
        super(var1);
        this.mutated = var2;
        this.hasTrees = var3;
        this.disableRain();
        this.setTemperatureAndDownfall(2.0F, 0.0F);
        this.passiveEntries.clear();
        this.surfaceBlock = Blocks.SAND;
        this.surfaceBlockMetadata = SandBlock__Variant.RED_SAND.getId();
        this.subsurfaceBlock = Blocks.STAINED_HARDENED_CLAY;
        this.decorator.treeAttempts = -999;
        this.decorator.deadBushAttempts = 20;
        this.decorator.sugarcaneAttempts = 3;
        this.decorator.cactusAttempts = 5;
        this.decorator.flowerAttempts = 0;
        this.passiveEntries.clear();
        if (var3) {
            this.decorator.treeAttempts = 5;
        }
    }

    @Override
    public AbstractTreeFeature pickTree(Random var1) {
        return this.tree;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getFoliageColor(BlockPos var1) {
        return 10387789;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getGrassColor(BlockPos var1) {
        return 9470285;
    }

    @Override
    public void decorate(World var1, Random var2, BlockPos var3) {
        super.decorate(var1, var2, var3);
    }

    @Override
    public void prepareAndBuildSurfaces(World var1, Random var2, Block[] var3, byte[] var4, int var5, int var6, double var7) {
        if (this.clayLayers == null || this.seed != var1.getSeed()) {
            this.placeClayLayers(var1.getSeed());
        }

        if (this.clayPillarNoise == null || this.claySurfaceNoise == null || this.seed != var1.getSeed()) {
            Random var9 = new Random(this.seed);
            this.clayPillarNoise = new PerlinSimplexNoise(var9, 4);
            this.claySurfaceNoise = new PerlinSimplexNoise(var9, 1);
        }

        this.seed = var1.getSeed();
        double var25 = 0.0;
        if (this.mutated) {
            int var11 = (var5 & -16) + (var6 & 15);
            int var12 = (var6 & -16) + (var5 & 15);
            double var13 = Math.min(Math.abs(var7), this.clayPillarNoise.getValue(var11 * 0.25, var12 * 0.25));
            if (var13 > 0.0) {
                double var15 = 0.001953125;
                double var17 = Math.abs(this.claySurfaceNoise.getValue(var11 * var15, var12 * var15));
                var25 = var13 * var13 * 2.5;
                double var19 = Math.ceil(var17 * 50.0) + 14.0;
                if (var25 > var19) {
                    var25 = var19;
                }

                var25 += 64.0;
            }
        }

        int var27 = var5 & 15;
        int var28 = var6 & 15;
        byte var29 = 63;
        Block var14 = Blocks.STAINED_HARDENED_CLAY;
        Block var30 = this.subsurfaceBlock;
        int var16 = (int)(var7 / 3.0 + 3.0 + var2.nextDouble() * 0.25);
        boolean var31 = Math.cos(var7 / 3.0 * Math.PI) > 0.0;
        int var18 = -1;
        boolean var32 = false;
        int var20 = var3.length / 256;

        for (int var21 = 255; var21 >= 0; var21--) {
            int var22 = (var28 * 16 + var27) * var20 + var21;
            if ((var3[var22] == null || var3[var22].getMaterial() == Material.AIR) && var21 < (int)var25) {
                var3[var22] = Blocks.STONE;
            }

            if (var21 <= 0 + var2.nextInt(5)) {
                var3[var22] = Blocks.BEDROCK;
            } else {
                Block var23 = var3[var22];
                if (var23 == null || var23.getMaterial() == Material.AIR) {
                    var18 = -1;
                } else if (var23 == Blocks.STONE) {
                    if (var18 == -1) {
                        var32 = false;
                        if (var16 <= 0) {
                            var14 = null;
                            var30 = Blocks.STONE;
                        } else if (var21 >= 59 && var21 <= 64) {
                            var14 = Blocks.STAINED_HARDENED_CLAY;
                            var30 = this.subsurfaceBlock;
                        }

                        if (var21 < 63 && (var14 == null || var14.getMaterial() == Material.AIR)) {
                            var14 = Blocks.WATER;
                        }

                        var18 = var16 + Math.max(0, var21 - 63);
                        if (var21 >= 62) {
                            if (this.hasTrees && var21 > 86 + var16 * 2) {
                                if (var31) {
                                    var3[var22] = Blocks.DIRT;
                                    var4[var22] = (byte)(DirtBlock__Variant.DOARSE_DIRT.getId() & 0xFF);
                                } else {
                                    var3[var22] = Blocks.GRASS;
                                }
                            } else if (var21 > 66 + var16) {
                                byte var24 = 16;
                                if (var21 < 64 || var21 > 127) {
                                    var24 = (byte)(~DyeColor.ORANGE.getMetadata() & 15);
                                } else if (!var31) {
                                    var24 = this.getClayLayer(var5, var21, var6);
                                }

                                if (var24 < 16) {
                                    var3[var22] = Blocks.STAINED_HARDENED_CLAY;
                                    var4[var22] = (byte)var24;
                                } else {
                                    var3[var22] = Blocks.HARDENED_CLAY;
                                }
                            } else {
                                var3[var22] = this.surfaceBlock;
                                var4[var22] = (byte)this.surfaceBlockMetadata;
                                var32 = true;
                            }
                        } else {
                            var3[var22] = var30;
                            if (var30 == Blocks.STAINED_HARDENED_CLAY) {
                                var4[var22] = (byte)(~DyeColor.ORANGE.getMetadata() & 15);
                            }
                        }
                    } else if (var18 > 0) {
                        var18--;
                        if (var32) {
                            var3[var22] = Blocks.STAINED_HARDENED_CLAY;
                            var4[var22] = (byte)(~DyeColor.ORANGE.getMetadata() & 15);
                        } else {
                            byte var33 = this.getClayLayer(var5, var21, var6);
                            if (var33 < 16) {
                                var3[var22] = Blocks.STAINED_HARDENED_CLAY;
                                var4[var22] = var33;
                            } else {
                                var3[var22] = Blocks.HARDENED_CLAY;
                            }
                        }
                    }
                }
            }
        }
    }

    private void placeClayLayers(long var1) {
        this.clayLayers = new byte[64];
        Arrays.fill(this.clayLayers, (byte)16);
        Random var3 = new Random(var1);
        this.clayOffsetNoise = new PerlinSimplexNoise(var3, 1);

        for (int var12 = 0; var12 < 64; var12++) {
            var12 += var3.nextInt(5) + 1;
            if (var12 < 64) {
                this.clayLayers[var12] = (byte)(~DyeColor.ORANGE.getMetadata() & 15);
            }
        }

        int var13 = var3.nextInt(4) + 2;

        for (int var5 = 0; var5 < var13; var5++) {
            int var6 = var3.nextInt(3) + 1;
            int var7 = var3.nextInt(64);

            for (int var8 = 0; var7 + var8 < 64 && var8 < var6; var8++) {
                this.clayLayers[var7 + var8] = (byte)(~DyeColor.YELLOW.getMetadata() & 15);
            }
        }

        int var14 = var3.nextInt(4) + 2;

        for (int var15 = 0; var15 < var14; var15++) {
            int var17 = var3.nextInt(3) + 2;
            int var20 = var3.nextInt(64);

            for (int var9 = 0; var20 + var9 < 64 && var9 < var17; var9++) {
                this.clayLayers[var20 + var9] = (byte)(~DyeColor.BROWN.getMetadata() & 15);
            }
        }

        int var16 = var3.nextInt(4) + 2;

        for (int var18 = 0; var18 < var16; var18++) {
            int var21 = var3.nextInt(3) + 1;
            int var23 = var3.nextInt(64);

            for (int var10 = 0; var23 + var10 < 64 && var10 < var21; var10++) {
                this.clayLayers[var23 + var10] = (byte)(~DyeColor.RED.getMetadata() & 15);
            }
        }

        int var19 = var3.nextInt(3) + 3;
        int var22 = 0;

        for (int var24 = 0; var24 < var19; var24++) {
            byte var25 = 1;
            var22 += var3.nextInt(16) + 4;

            for (int var11 = 0; var22 + var11 < 64 && var11 < var25; var11++) {
                this.clayLayers[var22 + var11] = (byte)(~DyeColor.WHITE.getMetadata() & 15);
                if (var22 + var11 > 1 && var3.nextBoolean()) {
                    this.clayLayers[var22 + var11 - 1] = (byte)(~DyeColor.SILVER.getMetadata() & 15);
                }

                if (var22 + var11 < 63 && var3.nextBoolean()) {
                    this.clayLayers[var22 + var11 + 1] = (byte)(~DyeColor.SILVER.getMetadata() & 15);
                }
            }
        }
    }

    private byte getClayLayer(int var1, int var2, int var3) {
        int var4 = (int)Math.round(this.clayOffsetNoise.getValue(var1 * 1.0 / 512.0, var1 * 1.0 / 512.0) * 2.0);
        return this.clayLayers[(var2 + var4 + 64) % 64];
    }

    @Override
    protected Biome mutate(int var1) {
        boolean var2 = this.id == Biome.MESA.id;
        MesaBiome var3 = new MesaBiome(var1, var2, this.hasTrees);
        if (!var2) {
            var3.setHeight(HILLS_HEIGHT);
            var3.setName(this.name + " M");
        } else {
            var3.setName(this.name + " (Bryce)");
        }

        var3.setColor(this.biomeColor, true);
        return var3;
    }
}

