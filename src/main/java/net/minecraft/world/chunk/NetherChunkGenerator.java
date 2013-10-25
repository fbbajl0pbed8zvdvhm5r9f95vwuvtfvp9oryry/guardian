package net.minecraft.world.chunk;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.FallingBlock;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityCategory;
import net.minecraft.structure.NetherFortressStructure;
import net.minecraft.util.ProgressListener;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.NoiseGenerator;
import net.minecraft.world.gen.carver.Carver;
import net.minecraft.world.gen.carver.NetherCaveCarver;
import net.minecraft.world.gen.feature.FlowerPatchFeature;
import net.minecraft.world.gen.feature.GlowstoneClusterFeature;
import net.minecraft.world.gen.feature.GlowstoneFeature;
import net.minecraft.world.gen.feature.NetherFireFeature;
import net.minecraft.world.gen.feature.NetherSpringFeature;
import net.minecraft.world.gen.feature.OreFeature;

public class NetherChunkGenerator implements ChunkProvider {
    private Random random;
    private NoiseGenerator field_4807;
    private NoiseGenerator field_4808;
    private NoiseGenerator field_4809;
    private NoiseGenerator field_4810;
    private NoiseGenerator field_4811;
    public NoiseGenerator field_4798;
    public NoiseGenerator field_4799;
    private World world;
    private double[] field_4813;
    public NetherFortressStructure fortressFeature = new NetherFortressStructure();
    private double[] field_4814 = new double[256];
    private double[] field_4815 = new double[256];
    private double[] field_4816 = new double[256];
    private Carver cave = new NetherCaveCarver();
    double[] field_4801;
    double[] field_4802;
    double[] field_4803;
    double[] field_4804;
    double[] field_4805;

    public NetherChunkGenerator(World var1, long var2) {
        this.world = var1;
        this.random = new Random(var2);
        this.field_4807 = new NoiseGenerator(this.random, 16);
        this.field_4808 = new NoiseGenerator(this.random, 16);
        this.field_4809 = new NoiseGenerator(this.random, 8);
        this.field_4810 = new NoiseGenerator(this.random, 4);
        this.field_4811 = new NoiseGenerator(this.random, 4);
        this.field_4798 = new NoiseGenerator(this.random, 10);
        this.field_4799 = new NoiseGenerator(this.random, 16);
    }

    public void method_6542(int var1, int var2, Block[] var3) {
        byte var4 = 4;
        byte var5 = 32;
        int var6 = var4 + 1;
        byte var7 = 17;
        int var8 = var4 + 1;
        this.field_4813 = this.method_3999(this.field_4813, var1 * var4, 0, var2 * var4, var6, var7, var8);

        for (int var9 = 0; var9 < var4; var9++) {
            for (int var10 = 0; var10 < var4; var10++) {
                for (int var11 = 0; var11 < 16; var11++) {
                    double var12 = 0.125;
                    double var14 = this.field_4813[((var9 + 0) * var8 + var10 + 0) * var7 + var11 + 0];
                    double var16 = this.field_4813[((var9 + 0) * var8 + var10 + 1) * var7 + var11 + 0];
                    double var18 = this.field_4813[((var9 + 1) * var8 + var10 + 0) * var7 + var11 + 0];
                    double var20 = this.field_4813[((var9 + 1) * var8 + var10 + 1) * var7 + var11 + 0];
                    double var22 = (this.field_4813[((var9 + 0) * var8 + var10 + 0) * var7 + var11 + 1] - var14) * var12;
                    double var24 = (this.field_4813[((var9 + 0) * var8 + var10 + 1) * var7 + var11 + 1] - var16) * var12;
                    double var26 = (this.field_4813[((var9 + 1) * var8 + var10 + 0) * var7 + var11 + 1] - var18) * var12;
                    double var28 = (this.field_4813[((var9 + 1) * var8 + var10 + 1) * var7 + var11 + 1] - var20) * var12;

                    for (int var30 = 0; var30 < 8; var30++) {
                        double var31 = 0.25;
                        double var33 = var14;
                        double var35 = var16;
                        double var37 = (var18 - var14) * var31;
                        double var39 = (var20 - var16) * var31;

                        for (int var41 = 0; var41 < 4; var41++) {
                            int var42 = var41 + var9 * 4 << 11 | 0 + var10 * 4 << 7 | var11 * 8 + var30;
                            short var43 = 128;
                            double var44 = 0.25;
                            double var46 = var33;
                            double var48 = (var35 - var33) * var44;

                            for (int var50 = 0; var50 < 4; var50++) {
                                Block var51 = null;
                                if (var11 * 8 + var30 < var5) {
                                    var51 = Blocks.LAVA;
                                }

                                if (var46 > 0.0) {
                                    var51 = Blocks.NETHERRACK;
                                }

                                var3[var42] = var51;
                                var42 += var43;
                                var46 += var48;
                            }

                            var33 += var37;
                            var35 += var39;
                        }

                        var14 += var22;
                        var16 += var24;
                        var18 += var26;
                        var20 += var28;
                    }
                }
            }
        }
    }

    public void method_6543(int var1, int var2, Block[] var3) {
        byte var4 = 64;
        double var5 = 0.03125;
        this.field_4814 = this.field_4810.method_122(this.field_4814, var1 * 16, var2 * 16, 0, 16, 16, 1, var5, var5, 1.0);
        this.field_4815 = this.field_4810.method_122(this.field_4815, var1 * 16, 109, var2 * 16, 16, 1, 16, var5, 1.0, var5);
        this.field_4816 = this.field_4811.method_122(this.field_4816, var1 * 16, var2 * 16, 0, 16, 16, 1, var5 * 2.0, var5 * 2.0, var5 * 2.0);

        for (int var7 = 0; var7 < 16; var7++) {
            for (int var8 = 0; var8 < 16; var8++) {
                boolean var9 = this.field_4814[var7 + var8 * 16] + this.random.nextDouble() * 0.2 > 0.0;
                boolean var10 = this.field_4815[var7 + var8 * 16] + this.random.nextDouble() * 0.2 > 0.0;
                int var11 = (int)(this.field_4816[var7 + var8 * 16] / 3.0 + 3.0 + this.random.nextDouble() * 0.25);
                int var12 = -1;
                Block var13 = Blocks.NETHERRACK;
                Block var14 = Blocks.NETHERRACK;

                for (int var15 = 127; var15 >= 0; var15--) {
                    int var16 = (var8 * 16 + var7) * 128 + var15;
                    if (var15 < 127 - this.random.nextInt(5) && var15 > 0 + this.random.nextInt(5)) {
                        Block var17 = var3[var16];
                        if (var17 == null || var17.getMaterial() == Material.AIR) {
                            var12 = -1;
                        } else if (var17 == Blocks.NETHERRACK) {
                            if (var12 == -1) {
                                if (var11 <= 0) {
                                    var13 = null;
                                    var14 = Blocks.NETHERRACK;
                                } else if (var15 >= var4 - 4 && var15 <= var4 + 1) {
                                    var13 = Blocks.NETHERRACK;
                                    var14 = Blocks.NETHERRACK;
                                    if (var10) {
                                        var13 = Blocks.GRAVEL;
                                        var14 = Blocks.NETHERRACK;
                                    }

                                    if (var9) {
                                        var13 = Blocks.SOULSAND;
                                        var14 = Blocks.SOULSAND;
                                    }
                                }

                                if (var15 < var4 && (var13 == null || var13.getMaterial() == Material.AIR)) {
                                    var13 = Blocks.LAVA;
                                }

                                var12 = var11;
                                if (var15 >= var4 - 1) {
                                    var3[var16] = var13;
                                } else {
                                    var3[var16] = var14;
                                }
                            } else if (var12 > 0) {
                                var12--;
                                var3[var16] = var14;
                            }
                        }
                    } else {
                        var3[var16] = Blocks.BEDROCK;
                    }
                }
            }
        }
    }

    @Override
    public Chunk getOrGenerateChunk(int var1, int var2) {
        return this.getChunk(var1, var2);
    }

    @Override
    public Chunk getChunk(int var1, int var2) {
        this.random.setSeed(var1 * 341873128712L + var2 * 132897987541L);
        Block[] var3 = new Block[32768];
        this.method_6542(var1, var2, var3);
        this.method_6543(var1, var2, var3);
        this.cave.method_4004(this, this.world, var1, var2, var3);
        this.fortressFeature.method_4004(this, this.world, var1, var2, var3);
        Chunk var4 = new Chunk(this.world, var3, var1, var2);
        Biome[] var5 = this.world.getBiomeSource().method_3861(null, var1 * 16, var2 * 16, 16, 16);
        byte[] var6 = var4.getBiomeArray();

        for (int var7 = 0; var7 < var6.length; var7++) {
            var6[var7] = (byte)var5[var7].id;
        }

        var4.method_3922();
        return var4;
    }

    private double[] method_3999(double[] var1, int var2, int var3, int var4, int var5, int var6, int var7) {
        if (var1 == null) {
            var1 = new double[var5 * var6 * var7];
        }

        double var8 = 684.412;
        double var10 = 2053.236;
        this.field_4804 = this.field_4798.method_122(this.field_4804, var2, var3, var4, var5, 1, var7, 1.0, 0.0, 1.0);
        this.field_4805 = this.field_4799.method_122(this.field_4805, var2, var3, var4, var5, 1, var7, 100.0, 0.0, 100.0);
        this.field_4801 = this.field_4809.method_122(this.field_4801, var2, var3, var4, var5, var6, var7, var8 / 80.0, var10 / 60.0, var8 / 80.0);
        this.field_4802 = this.field_4807.method_122(this.field_4802, var2, var3, var4, var5, var6, var7, var8, var10, var8);
        this.field_4803 = this.field_4808.method_122(this.field_4803, var2, var3, var4, var5, var6, var7, var8, var10, var8);
        int var12 = 0;
        int var13 = 0;
        double[] var14 = new double[var6];

        for (int var15 = 0; var15 < var6; var15++) {
            var14[var15] = Math.cos(var15 * Math.PI * 6.0 / var6) * 2.0;
            double var16 = var15;
            if (var15 > var6 / 2) {
                var16 = var6 - 1 - var15;
            }

            if (var16 < 4.0) {
                var16 = 4.0 - var16;
                var14[var15] -= var16 * var16 * var16 * 10.0;
            }
        }

        for (int var36 = 0; var36 < var5; var36++) {
            for (int var38 = 0; var38 < var7; var38++) {
                double var17 = (this.field_4804[var13] + 256.0) / 512.0;
                if (var17 > 1.0) {
                    var17 = 1.0;
                }

                double var19 = 0.0;
                double var21 = this.field_4805[var13] / 8000.0;
                if (var21 < 0.0) {
                    var21 = -var21;
                }

                var21 = var21 * 3.0 - 3.0;
                if (var21 < 0.0) {
                    var21 /= 2.0;
                    if (var21 < -1.0) {
                        var21 = -1.0;
                    }

                    var21 /= 1.4;
                    var21 /= 2.0;
                    var17 = 0.0;
                } else {
                    if (var21 > 1.0) {
                        var21 = 1.0;
                    }

                    var21 /= 6.0;
                }

                var17 += 0.5;
                var21 = var21 * var6 / 16.0;
                var13++;

                for (int var23 = 0; var23 < var6; var23++) {
                    double var24 = 0.0;
                    double var26 = var14[var23];
                    double var28 = this.field_4802[var12] / 512.0;
                    double var30 = this.field_4803[var12] / 512.0;
                    double var32 = (this.field_4801[var12] / 10.0 + 1.0) / 2.0;
                    if (var32 < 0.0) {
                        var24 = var28;
                    } else if (var32 > 1.0) {
                        var24 = var30;
                    } else {
                        var24 = var28 + (var30 - var28) * var32;
                    }

                    var24 -= var26;
                    if (var23 > var6 - 4) {
                        double var34 = (var23 - (var6 - 4)) / 3.0F;
                        var24 = var24 * (1.0 - var34) + -10.0 * var34;
                    }

                    if (var23 < var19) {
                        double var47 = (var19 - var23) / 4.0;
                        if (var47 < 0.0) {
                            var47 = 0.0;
                        }

                        if (var47 > 1.0) {
                            var47 = 1.0;
                        }

                        var24 = var24 * (1.0 - var47) + -10.0 * var47;
                    }

                    var1[var12] = var24;
                    var12++;
                }
            }
        }

        return var1;
    }

    @Override
    public boolean chunkExists(int var1, int var2) {
        return true;
    }

    @Override
    public void decorateChunk(ChunkProvider var1, int var2, int var3) {
        FallingBlock.instantFall = true;
        int var4 = var2 * 16;
        int var5 = var3 * 16;
        this.fortressFeature.method_48(this.world, this.random, var2, var3);

        for (int var6 = 0; var6 < 8; var6++) {
            int var7 = var4 + this.random.nextInt(16) + 8;
            int var8 = this.random.nextInt(120) + 4;
            int var9 = var5 + this.random.nextInt(16) + 8;
            new NetherSpringFeature(Blocks.FLOWING_LAVA, false).method_4028(this.world, this.random, var7, var8, var9);
        }

        int var12 = this.random.nextInt(this.random.nextInt(10) + 1) + 1;

        for (int var14 = 0; var14 < var12; var14++) {
            int var20 = var4 + this.random.nextInt(16) + 8;
            int var27 = this.random.nextInt(120) + 4;
            int var10 = var5 + this.random.nextInt(16) + 8;
            new NetherFireFeature().method_4028(this.world, this.random, var20, var27, var10);
        }

        var12 = this.random.nextInt(this.random.nextInt(10) + 1);

        for (int var15 = 0; var15 < var12; var15++) {
            int var21 = var4 + this.random.nextInt(16) + 8;
            int var28 = this.random.nextInt(120) + 4;
            int var34 = var5 + this.random.nextInt(16) + 8;
            new GlowstoneFeature().method_4028(this.world, this.random, var21, var28, var34);
        }

        for (int var16 = 0; var16 < 10; var16++) {
            int var22 = var4 + this.random.nextInt(16) + 8;
            int var29 = this.random.nextInt(128);
            int var35 = var5 + this.random.nextInt(16) + 8;
            new GlowstoneClusterFeature().method_4028(this.world, this.random, var22, var29, var35);
        }

        if (this.random.nextInt(1) == 0) {
            int var17 = var4 + this.random.nextInt(16) + 8;
            int var23 = this.random.nextInt(128);
            int var30 = var5 + this.random.nextInt(16) + 8;
            new FlowerPatchFeature(Blocks.BROWN_MUSHROOM).method_4028(this.world, this.random, var17, var23, var30);
        }

        if (this.random.nextInt(1) == 0) {
            int var18 = var4 + this.random.nextInt(16) + 8;
            int var24 = this.random.nextInt(128);
            int var31 = var5 + this.random.nextInt(16) + 8;
            new FlowerPatchFeature(Blocks.RED_MUSHROOM).method_4028(this.world, this.random, var18, var24, var31);
        }

        OreFeature var19 = new OreFeature(Blocks.NETHER_QUARTZ_ORE, 13, Blocks.NETHERRACK);

        for (int var25 = 0; var25 < 16; var25++) {
            int var32 = var4 + this.random.nextInt(16);
            int var36 = this.random.nextInt(108) + 10;
            int var11 = var5 + this.random.nextInt(16);
            var19.method_4028(this.world, this.random, var32, var36, var11);
        }

        for (int var26 = 0; var26 < 16; var26++) {
            int var33 = var4 + this.random.nextInt(16);
            int var37 = this.random.nextInt(108) + 10;
            int var38 = var5 + this.random.nextInt(16);
            new NetherSpringFeature(Blocks.FLOWING_LAVA, true).method_4028(this.world, this.random, var33, var37, var38);
        }

        FallingBlock.instantFall = false;
    }

    @Override
    public boolean saveChunks(boolean var1, ProgressListener var2) {
        return true;
    }

    @Override
    public void flushChunks() {
    }

    @Override
    public boolean tickChunks() {
        return false;
    }

    @Override
    public boolean isSavingEnabled() {
        return true;
    }

    @Override
    public String getChunkProviderName() {
        return "HellRandomLevelSource";
    }

    @Override
    public List method_3865(EntityCategory var1, int var2, int var3, int var4) {
        if (var1 == EntityCategory.MONSTER) {
            if (this.fortressFeature.method_46(var2, var3, var4)) {
                return this.fortressFeature.getMonsterSpawns();
            }

            if (this.fortressFeature.method_5517(var2, var3, var4) && this.world.getBlock(var2, var3 - 1, var4) == Blocks.NETHER_BRICKS) {
                return this.fortressFeature.getMonsterSpawns();
            }
        }

        Biome var5 = this.world.getBiome(var2, var4);
        return var5.getSpawnEntries(var1);
    }

    @Override
    public Vec3i getFeatureLocation(World var1, String var2, int var3, int var4, int var5) {
        return null;
    }

    @Override
    public int getLoadedChunksCount() {
        return 0;
    }

    @Override
    public void method_4702(int var1, int var2) {
        this.fortressFeature.method_4004(this, this.world, var1, var2, null);
    }
}

