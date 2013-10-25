package net.minecraft.world.biome;

import java.util.Arrays;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.noise.PerlinNoiseGenerator;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.FoliageFeature;

public class MesaBiome extends Biome {
    private byte[] field_7244;
    private long seed;
    private PerlinNoiseGenerator heightCutoffNoise;
    private PerlinNoiseGenerator heightNoise;
    private PerlinNoiseGenerator layerNoise;
    private boolean field_7249;
    private boolean field_7250;

    public MesaBiome(int var1, boolean var2, boolean var3) {
        super(var1);
        this.field_7249 = var2;
        this.field_7250 = var3;
        this.method_3839();
        this.setTemperatureAndDownfall(2.0F, 0.0F);
        this.passiveEntries.clear();
        this.field_7204 = Blocks.field_7431;
        this.field_7205 = 1;
        this.field_7206 = Blocks.STAINED_TERRACOTTA;
        this.biomeDecorator.treesPerChunk = -999;
        this.biomeDecorator.deadBushesPerChunk = 20;
        this.biomeDecorator.sugarcanePerChunk = 3;
        this.biomeDecorator.cactusPerChunk = 5;
        this.biomeDecorator.flowersPerChunk = 0;
        this.passiveEntries.clear();
        if (var3) {
            this.biomeDecorator.treesPerChunk = 5;
        }
    }

    @Override
    public FoliageFeature method_3822(Random var1) {
        return this.JUNGLE_TREE_FEATURE;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int method_6427(int var1, int var2, int var3) {
        return 10387789;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int method_6425(int var1, int var2, int var3) {
        return 9470285;
    }

    @Override
    public void decorate(World var1, Random var2, int var3, int var4) {
        super.decorate(var1, var2, var3, var4);
    }

    @Override
    public void method_6420(World var1, Random var2, Block[] var3, byte[] var4, int var5, int var6, double var7) {
        if (this.field_7244 == null || this.seed != var1.getSeed()) {
            this.initLayerBlocks(var1.getSeed());
        }

        if (this.heightCutoffNoise == null || this.heightNoise == null || this.seed != var1.getSeed()) {
            Random var9 = new Random(this.seed);
            this.heightCutoffNoise = new PerlinNoiseGenerator(var9, 4);
            this.heightNoise = new PerlinNoiseGenerator(var9, 1);
        }

        this.seed = var1.getSeed();
        double var25 = 0.0;
        if (this.field_7249) {
            int var11 = (var5 & -16) + (var6 & 15);
            int var12 = (var6 & -16) + (var5 & 15);
            double var13 = Math.min(Math.abs(var7), this.heightCutoffNoise.noise(var11 * 0.25, var12 * 0.25));
            if (var13 > 0.0) {
                double var15 = 0.001953125;
                double var17 = Math.abs(this.heightNoise.noise(var11 * var15, var12 * var15));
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
        Block var14 = Blocks.STAINED_TERRACOTTA;
        Block var30 = this.field_7206;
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
                            var14 = Blocks.STAINED_TERRACOTTA;
                            var30 = this.field_7206;
                        }

                        if (var21 < 63 && (var14 == null || var14.getMaterial() == Material.AIR)) {
                            var14 = Blocks.WATER;
                        }

                        var18 = var16 + Math.max(0, var21 - 63);
                        if (var21 >= 62) {
                            if (this.field_7250 && var21 > 86 + var16 * 2) {
                                if (var31) {
                                    var3[var22] = Blocks.DIRT;
                                    var4[var22] = 1;
                                } else {
                                    var3[var22] = Blocks.GRASS;
                                }
                            } else if (var21 > 66 + var16) {
                                byte var24 = 16;
                                if (var21 < 64 || var21 > 127) {
                                    var24 = 1;
                                } else if (!var31) {
                                    var24 = this.method_6438(var5, var21, var6);
                                }

                                if (var24 < 16) {
                                    var3[var22] = Blocks.STAINED_TERRACOTTA;
                                    var4[var22] = (byte)var24;
                                } else {
                                    var3[var22] = Blocks.TERRACOTTA;
                                }
                            } else {
                                var3[var22] = this.field_7204;
                                var4[var22] = (byte)this.field_7205;
                                var32 = true;
                            }
                        } else {
                            var3[var22] = var30;
                            if (var30 == Blocks.STAINED_TERRACOTTA) {
                                var4[var22] = 1;
                            }
                        }
                    } else if (var18 > 0) {
                        var18--;
                        if (var32) {
                            var3[var22] = Blocks.STAINED_TERRACOTTA;
                            var4[var22] = 1;
                        } else {
                            byte var33 = this.method_6438(var5, var21, var6);
                            if (var33 < 16) {
                                var3[var22] = Blocks.STAINED_TERRACOTTA;
                                var4[var22] = var33;
                            } else {
                                var3[var22] = Blocks.TERRACOTTA;
                            }
                        }
                    }
                }
            }
        }
    }

    private void initLayerBlocks(long var1) {
        this.field_7244 = new byte[64];
        Arrays.fill(this.field_7244, (byte)16);
        Random var3 = new Random(var1);
        this.layerNoise = new PerlinNoiseGenerator(var3, 1);

        for (int var12 = 0; var12 < 64; var12++) {
            var12 += var3.nextInt(5) + 1;
            if (var12 < 64) {
                this.field_7244[var12] = 1;
            }
        }

        int var13 = var3.nextInt(4) + 2;

        for (int var5 = 0; var5 < var13; var5++) {
            int var6 = var3.nextInt(3) + 1;
            int var7 = var3.nextInt(64);

            for (int var8 = 0; var7 + var8 < 64 && var8 < var6; var8++) {
                this.field_7244[var7 + var8] = 4;
            }
        }

        int var14 = var3.nextInt(4) + 2;

        for (int var15 = 0; var15 < var14; var15++) {
            int var17 = var3.nextInt(3) + 2;
            int var20 = var3.nextInt(64);

            for (int var9 = 0; var20 + var9 < 64 && var9 < var17; var9++) {
                this.field_7244[var20 + var9] = 12;
            }
        }

        int var16 = var3.nextInt(4) + 2;

        for (int var18 = 0; var18 < var16; var18++) {
            int var21 = var3.nextInt(3) + 1;
            int var23 = var3.nextInt(64);

            for (int var10 = 0; var23 + var10 < 64 && var10 < var21; var10++) {
                this.field_7244[var23 + var10] = 14;
            }
        }

        int var19 = var3.nextInt(3) + 3;
        int var22 = 0;

        for (int var24 = 0; var24 < var19; var24++) {
            byte var25 = 1;
            var22 += var3.nextInt(16) + 4;

            for (int var11 = 0; var22 + var11 < 64 && var11 < var25; var11++) {
                this.field_7244[var22 + var11] = 0;
                if (var22 + var11 > 1 && var3.nextBoolean()) {
                    this.field_7244[var22 + var11 - 1] = 8;
                }

                if (var22 + var11 < 63 && var3.nextBoolean()) {
                    this.field_7244[var22 + var11 + 1] = 8;
                }
            }
        }
    }

    private byte method_6438(int var1, int var2, int var3) {
        int var4 = (int)Math.round(this.layerNoise.noise(var1 * 1.0 / 512.0, var1 * 1.0 / 512.0) * 2.0);
        return this.field_7244[(var2 + var4 + 64) % 64];
    }

    @Override
    protected Biome getMutatedVariant() {
        boolean var1 = this.id == Biome.MESA.id;
        MesaBiome var2 = new MesaBiome(this.id + 128, var1, this.field_7250);
        if (!var1) {
            var2.method_6422(field_7212);
            var2.setName(this.name + " M");
        } else {
            var2.setName(this.name + " (Bryce)");
        }

        var2.seedModifier(this.field_4661, true);
        return var2;
    }
}

