package net.minecraft.world.chunk;

import java.util.List;
import java.util.Random;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.FallingBlock;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityCategory;
import net.minecraft.predicate.block.BlockPredicate;
import net.minecraft.structure.NetherFortressStructure;
import net.minecraft.util.ProgressListener;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.NoiseGenerator;
import net.minecraft.world.gen.carver.Carver;
import net.minecraft.world.gen.carver.NetherCaveCarver;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.GlowstoneClusterFeature;
import net.minecraft.world.gen.feature.GlowstoneFeature;
import net.minecraft.world.gen.feature.MushroomFeature;
import net.minecraft.world.gen.feature.NetherFireFeature;
import net.minecraft.world.gen.feature.NetherSpringFeature;
import net.minecraft.world.gen.feature.OreFeature;

public class NetherChunkGenerator implements ChunkProvider {
    private final World world;
    private final boolean hasStructures;
    private final Random random;
    private double[] field_4814 = new double[256];
    private double[] field_4815 = new double[256];
    private double[] field_4816 = new double[256];
    private double[] field_4813;
    private final NoiseGenerator field_4807;
    private final NoiseGenerator field_4808;
    private final NoiseGenerator field_4809;
    private final NoiseGenerator field_4810;
    private final NoiseGenerator field_4811;
    public final NoiseGenerator field_4798;
    public final NoiseGenerator field_4799;
    private final NetherFireFeature fireFeature = new NetherFireFeature();
    private final GlowstoneFeature glowstoneFeature = new GlowstoneFeature();
    private final GlowstoneClusterFeature glowstoneClusterFeature = new GlowstoneClusterFeature();
    private final Feature quartzFeature = new OreFeature(Blocks.NETHER_QUARTZ_ORE.getDefaultState(), 14, BlockPredicate.create(Blocks.NETHERRACK));
    private final NetherSpringFeature field_10130 = new NetherSpringFeature(Blocks.FLOWING_LAVA, true);
    private final NetherSpringFeature field_10131 = new NetherSpringFeature(Blocks.FLOWING_LAVA, false);
    private final MushroomFeature brownMushroomFeature = new MushroomFeature(Blocks.BROWN_MUSHROOM);
    private final MushroomFeature redMushroomFeature = new MushroomFeature(Blocks.RED_MUSHROOM);
    private final NetherFortressStructure fortressFeature = new NetherFortressStructure();
    private final Carver cave = new NetherCaveCarver();
    double[] field_4801;
    double[] field_4802;
    double[] field_4803;
    double[] field_4804;
    double[] field_4805;

    public NetherChunkGenerator(World var1, boolean var2, long var3) {
        this.world = var1;
        this.hasStructures = var2;
        this.random = new Random(var3);
        this.field_4807 = new NoiseGenerator(this.random, 16);
        this.field_4808 = new NoiseGenerator(this.random, 16);
        this.field_4809 = new NoiseGenerator(this.random, 8);
        this.field_4810 = new NoiseGenerator(this.random, 4);
        this.field_4811 = new NoiseGenerator(this.random, 4);
        this.field_4798 = new NoiseGenerator(this.random, 10);
        this.field_4799 = new NoiseGenerator(this.random, 16);
    }

    public void method_9191(int var1, int var2, ChunkBlockStateStorage var3) {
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
                            double var42 = 0.25;
                            double var44 = var33;
                            double var46 = (var35 - var33) * var42;

                            for (int var48 = 0; var48 < 4; var48++) {
                                BlockState var49 = null;
                                if (var11 * 8 + var30 < var5) {
                                    var49 = Blocks.LAVA.getDefaultState();
                                }

                                if (var44 > 0.0) {
                                    var49 = Blocks.NETHERRACK.getDefaultState();
                                }

                                int var50 = var41 + var9 * 4;
                                int var51 = var30 + var11 * 8;
                                int var52 = var48 + var10 * 4;
                                var3.set(var50, var51, var52, var49);
                                var44 += var46;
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

    public void method_9192(int var1, int var2, ChunkBlockStateStorage var3) {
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
                BlockState var13 = Blocks.NETHERRACK.getDefaultState();
                BlockState var14 = Blocks.NETHERRACK.getDefaultState();

                for (int var15 = 127; var15 >= 0; var15--) {
                    if (var15 < 127 - this.random.nextInt(5) && var15 > this.random.nextInt(5)) {
                        BlockState var16 = var3.get(var8, var15, var7);
                        if (var16.getBlock() == null || var16.getBlock().getMaterial() == Material.AIR) {
                            var12 = -1;
                        } else if (var16.getBlock() == Blocks.NETHERRACK) {
                            if (var12 == -1) {
                                if (var11 <= 0) {
                                    var13 = null;
                                    var14 = Blocks.NETHERRACK.getDefaultState();
                                } else if (var15 >= var4 - 4 && var15 <= var4 + 1) {
                                    var13 = Blocks.NETHERRACK.getDefaultState();
                                    var14 = Blocks.NETHERRACK.getDefaultState();
                                    if (var10) {
                                        var13 = Blocks.GRAVEL.getDefaultState();
                                        var14 = Blocks.NETHERRACK.getDefaultState();
                                    }

                                    if (var9) {
                                        var13 = Blocks.SOULSAND.getDefaultState();
                                        var14 = Blocks.SOULSAND.getDefaultState();
                                    }
                                }

                                if (var15 < var4 && (var13 == null || var13.getBlock().getMaterial() == Material.AIR)) {
                                    var13 = Blocks.LAVA.getDefaultState();
                                }

                                var12 = var11;
                                if (var15 >= var4 - 1) {
                                    var3.set(var8, var15, var7, var13);
                                } else {
                                    var3.set(var8, var15, var7, var14);
                                }
                            } else if (var12 > 0) {
                                var12--;
                                var3.set(var8, var15, var7, var14);
                            }
                        }
                    } else {
                        var3.set(var8, var15, var7, Blocks.BEDROCK.getDefaultState());
                    }
                }
            }
        }
    }

    @Override
    public Chunk getChunk(int var1, int var2) {
        this.random.setSeed(var1 * 341873128712L + var2 * 132897987541L);
        ChunkBlockStateStorage var3 = new ChunkBlockStateStorage();
        this.method_9191(var1, var2, var3);
        this.method_9192(var1, var2, var3);
        this.cave.carveRegion(this, this.world, var1, var2, var3);
        if (this.hasStructures) {
            this.fortressFeature.carveRegion(this, this.world, var1, var2, var3);
        }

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
        double[] var13 = new double[var6];

        for (int var14 = 0; var14 < var6; var14++) {
            var13[var14] = Math.cos(var14 * Math.PI * 6.0 / var6) * 2.0;
            double var15 = var14;
            if (var14 > var6 / 2) {
                var15 = var6 - 1 - var14;
            }

            if (var15 < 4.0) {
                var15 = 4.0 - var15;
                var13[var14] -= var15 * var15 * var15 * 10.0;
            }
        }

        for (int var31 = 0; var31 < var5; var31++) {
            for (int var33 = 0; var33 < var7; var33++) {
                double var16 = 0.0;

                for (int var18 = 0; var18 < var6; var18++) {
                    double var19 = 0.0;
                    double var21 = var13[var18];
                    double var23 = this.field_4802[var12] / 512.0;
                    double var25 = this.field_4803[var12] / 512.0;
                    double var27 = (this.field_4801[var12] / 10.0 + 1.0) / 2.0;
                    if (var27 < 0.0) {
                        var19 = var23;
                    } else if (var27 > 1.0) {
                        var19 = var25;
                    } else {
                        var19 = var23 + (var25 - var23) * var27;
                    }

                    var19 -= var21;
                    if (var18 > var6 - 4) {
                        double var29 = (var18 - (var6 - 4)) / 3.0F;
                        var19 = var19 * (1.0 - var29) + -10.0 * var29;
                    }

                    if (var18 < var16) {
                        double var36 = (var16 - var18) / 4.0;
                        var36 = MathHelper.clamp(var36, 0.0, 1.0);
                        var19 = var19 * (1.0 - var36) + -10.0 * var36;
                    }

                    var1[var12] = var19;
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
        BlockPos var4 = new BlockPos(var2 * 16, 0, var3 * 16);
        ChunkPos var5 = new ChunkPos(var2, var3);
        this.fortressFeature.populate(this.world, this.random, var5);

        for (int var6 = 0; var6 < 8; var6++) {
            this.field_10131
                .generate(this.world, this.random, var4.add(this.random.nextInt(16) + 8, this.random.nextInt(120) + 4, this.random.nextInt(16) + 8));
        }

        for (int var7 = 0; var7 < this.random.nextInt(this.random.nextInt(10) + 1) + 1; var7++) {
            this.fireFeature
                .generate(this.world, this.random, var4.add(this.random.nextInt(16) + 8, this.random.nextInt(120) + 4, this.random.nextInt(16) + 8));
        }

        for (int var8 = 0; var8 < this.random.nextInt(this.random.nextInt(10) + 1); var8++) {
            this.glowstoneFeature
                .generate(this.world, this.random, var4.add(this.random.nextInt(16) + 8, this.random.nextInt(120) + 4, this.random.nextInt(16) + 8));
        }

        for (int var9 = 0; var9 < 10; var9++) {
            this.glowstoneClusterFeature
                .generate(this.world, this.random, var4.add(this.random.nextInt(16) + 8, this.random.nextInt(128), this.random.nextInt(16) + 8));
        }

        if (this.random.nextBoolean()) {
            this.brownMushroomFeature
                .generate(this.world, this.random, var4.add(this.random.nextInt(16) + 8, this.random.nextInt(128), this.random.nextInt(16) + 8));
        }

        if (this.random.nextBoolean()) {
            this.redMushroomFeature
                .generate(this.world, this.random, var4.add(this.random.nextInt(16) + 8, this.random.nextInt(128), this.random.nextInt(16) + 8));
        }

        for (int var10 = 0; var10 < 16; var10++) {
            this.quartzFeature.generate(this.world, this.random, var4.add(this.random.nextInt(16), this.random.nextInt(108) + 10, this.random.nextInt(16)));
        }

        for (int var11 = 0; var11 < 16; var11++) {
            this.field_10130.generate(this.world, this.random, var4.add(this.random.nextInt(16), this.random.nextInt(108) + 10, this.random.nextInt(16)));
        }

        FallingBlock.instantFall = false;
    }

    @Override
    public boolean isChunkModified(ChunkProvider var1, Chunk var2, int var3, int var4) {
        return false;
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
    public List getSpawnEntries(EntityCategory var1, BlockPos var2) {
        if (var1 == EntityCategory.MONSTER) {
            if (this.fortressFeature.method_9270(var2)) {
                return this.fortressFeature.getMonsterSpawns();
            }

            if (this.fortressFeature.method_9267(this.world, var2) && this.world.getBlockState(var2.down()).getBlock() == Blocks.NETHER_BRICKS) {
                return this.fortressFeature.getMonsterSpawns();
            }
        }

        Biome var3 = this.world.getBiome(var2);
        return var3.getSpawnEntries(var1);
    }

    @Override
    public BlockPos getNearestStructurePos(World var1, String var2, BlockPos var3) {
        return null;
    }

    @Override
    public int getLoadedChunksCount() {
        return 0;
    }

    @Override
    public void handleInitialLoad(Chunk var1, int var2, int var3) {
        this.fortressFeature.carveRegion(this, this.world, var2, var3, null);
    }

    @Override
    public Chunk getChunk(BlockPos var1) {
        return this.getChunk(var1.getX() >> 4, var1.getZ() >> 4);
    }
}

