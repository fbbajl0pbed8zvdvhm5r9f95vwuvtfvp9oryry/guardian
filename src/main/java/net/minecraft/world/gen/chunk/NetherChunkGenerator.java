package net.minecraft.world.gen.chunk;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.FallingBlock;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.util.ProgressListener;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.ChunkSource;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.gen.Generator;
import net.minecraft.world.gen.carver.NetherCaveCarver;
import net.minecraft.world.gen.feature.FirePatchFeature;
import net.minecraft.world.gen.feature.GlowstoneClusterFeature;
import net.minecraft.world.gen.feature.LiquidPocketFeature;
import net.minecraft.world.gen.feature.PlantFeature;
import net.minecraft.world.gen.feature.UpsideDownGlowstoneClusterFeature;
import net.minecraft.world.gen.feature.VeinFeature;
import net.minecraft.world.gen.noise.PerlinNoise;
import net.minecraft.world.gen.structure.FortressStructure;

public class NetherChunkGenerator implements ChunkSource {
    private Random random;
    private PerlinNoise minLimitPerlinNoise;
    private PerlinNoise maxLimitPerlinNoise;
    private PerlinNoise perlinNoise1;
    private PerlinNoise perlinNoise2;
    private PerlinNoise perlinNoise3;
    public PerlinNoise scaleNoise;
    public PerlinNoise depthNoise;
    private World world;
    private double[] heightMap;
    public FortressStructure fortress = new FortressStructure();
    private double[] sandBuffer = new double[256];
    private double[] gravelBuffer = new double[256];
    private double[] depthBuffer = new double[256];
    private Generator cave = new NetherCaveCarver();
    double[] perlinNoiseBuffer;
    double[] minLimitPerlinNoiseBuffer;
    double[] maxLimitPerlinNoiseBuffer;
    double[] scaleNoiseBuffer;
    double[] depthNoiseBuffer;

    public NetherChunkGenerator(World var1, long var2) {
        this.world = var1;
        this.random = new Random(var2);
        this.minLimitPerlinNoise = new PerlinNoise(this.random, 16);
        this.maxLimitPerlinNoise = new PerlinNoise(this.random, 16);
        this.perlinNoise1 = new PerlinNoise(this.random, 8);
        this.perlinNoise2 = new PerlinNoise(this.random, 4);
        this.perlinNoise3 = new PerlinNoise(this.random, 4);
        this.scaleNoise = new PerlinNoise(this.random, 10);
        this.depthNoise = new PerlinNoise(this.random, 16);
    }

    public void buildTerrain(int var1, int var2, byte[] var3) {
        byte var4 = 4;
        byte var5 = 32;
        int var6 = var4 + 1;
        byte var7 = 17;
        int var8 = var4 + 1;
        this.heightMap = this.generateHeightMap(this.heightMap, var1 * var4, 0, var2 * var4, var6, var7, var8);

        for (int var9 = 0; var9 < var4; var9++) {
            for (int var10 = 0; var10 < var4; var10++) {
                for (int var11 = 0; var11 < 16; var11++) {
                    double var12 = 0.125;
                    double var14 = this.heightMap[((var9 + 0) * var8 + var10 + 0) * var7 + var11 + 0];
                    double var16 = this.heightMap[((var9 + 0) * var8 + var10 + 1) * var7 + var11 + 0];
                    double var18 = this.heightMap[((var9 + 1) * var8 + var10 + 0) * var7 + var11 + 0];
                    double var20 = this.heightMap[((var9 + 1) * var8 + var10 + 1) * var7 + var11 + 0];
                    double var22 = (this.heightMap[((var9 + 0) * var8 + var10 + 0) * var7 + var11 + 1] - var14) * var12;
                    double var24 = (this.heightMap[((var9 + 0) * var8 + var10 + 1) * var7 + var11 + 1] - var16) * var12;
                    double var26 = (this.heightMap[((var9 + 1) * var8 + var10 + 0) * var7 + var11 + 1] - var18) * var12;
                    double var28 = (this.heightMap[((var9 + 1) * var8 + var10 + 1) * var7 + var11 + 1] - var20) * var12;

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

                                var3[var42] = OverworldChunkGenerator.getBlockId(var51);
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

    public void buildSurfaces(int var1, int var2, byte[] var3) {
        byte var4 = 64;
        double var5 = 0.03125;
        this.sandBuffer = this.perlinNoise2.getRegion(this.sandBuffer, var1 * 16, var2 * 16, 0, 16, 16, 1, var5, var5, 1.0);
        this.gravelBuffer = this.perlinNoise2.getRegion(this.gravelBuffer, var1 * 16, 109, var2 * 16, 16, 1, 16, var5, 1.0, var5);
        this.depthBuffer = this.perlinNoise3.getRegion(this.depthBuffer, var1 * 16, var2 * 16, 0, 16, 16, 1, var5 * 2.0, var5 * 2.0, var5 * 2.0);

        for (int var7 = 0; var7 < 16; var7++) {
            for (int var8 = 0; var8 < 16; var8++) {
                boolean var9 = this.sandBuffer[var7 + var8 * 16] + this.random.nextDouble() * 0.2 > 0.0;
                boolean var10 = this.gravelBuffer[var7 + var8 * 16] + this.random.nextDouble() * 0.2 > 0.0;
                int var11 = (int)(this.depthBuffer[var7 + var8 * 16] / 3.0 + 3.0 + this.random.nextDouble() * 0.25);
                int var12 = -1;
                byte var13 = OverworldChunkGenerator.getBlockId(Blocks.NETHERRACK);
                byte var14 = OverworldChunkGenerator.getBlockId(Blocks.NETHERRACK);

                for (int var15 = 127; var15 >= 0; var15--) {
                    int var16 = (var8 * 16 + var7) * 128 + var15;
                    if (var15 < 127 - this.random.nextInt(5) && var15 > 0 + this.random.nextInt(5)) {
                        Block var17 = Block.byId(var3[var16]);
                        if (var17 == null) {
                            var12 = -1;
                        } else if (var17 == Blocks.NETHERRACK) {
                            if (var12 == -1) {
                                if (var11 <= 0) {
                                    var13 = 0;
                                    var14 = OverworldChunkGenerator.getBlockId(Blocks.NETHERRACK);
                                } else if (var15 >= var4 - 4 && var15 <= var4 + 1) {
                                    var13 = OverworldChunkGenerator.getBlockId(Blocks.NETHERRACK);
                                    var14 = OverworldChunkGenerator.getBlockId(Blocks.NETHERRACK);
                                    if (var10) {
                                        var13 = OverworldChunkGenerator.getBlockId(Blocks.GRAVEL);
                                        var14 = OverworldChunkGenerator.getBlockId(Blocks.NETHERRACK);
                                    }

                                    if (var9) {
                                        var13 = OverworldChunkGenerator.getBlockId(Blocks.SOUL_SAND);
                                        var14 = OverworldChunkGenerator.getBlockId(Blocks.SOUL_SAND);
                                    }
                                }

                                if (var15 < var4 && var13 == 0) {
                                    var13 = OverworldChunkGenerator.getBlockId(Blocks.LAVA);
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
                        var3[var16] = OverworldChunkGenerator.getBlockId(Blocks.BEDROCK);
                    }
                }
            }
        }
    }

    @Override
    public WorldChunk loadChunk(int var1, int var2) {
        return this.getChunk(var1, var2);
    }

    @Override
    public WorldChunk getChunk(int var1, int var2) {
        this.random.setSeed(var1 * 341873128712L + var2 * 132897987541L);
        byte[] var3 = new byte[32768];
        this.buildTerrain(var1, var2, var3);
        this.buildSurfaces(var1, var2, var3);
        this.cave.place(this, this.world, var1, var2, var3);
        this.fortress.place(this, this.world, var1, var2, var3);
        WorldChunk var4 = new WorldChunk(this.world, var3, var1, var2);
        Biome[] var5 = this.world.getBiomeSource().getBiomes(null, var1 * 16, var2 * 16, 16, 16);
        byte[] var6 = var4.getBiomes();

        for (int var7 = 0; var7 < var6.length; var7++) {
            var6[var7] = (byte)var5[var7].id;
        }

        var4.resetBorderLightChecks();
        return var4;
    }

    private double[] generateHeightMap(double[] var1, int var2, int var3, int var4, int var5, int var6, int var7) {
        if (var1 == null) {
            var1 = new double[var5 * var6 * var7];
        }

        double var8 = 684.412;
        double var10 = 2053.236;
        this.scaleNoiseBuffer = this.scaleNoise.getRegion(this.scaleNoiseBuffer, var2, var3, var4, var5, 1, var7, 1.0, 0.0, 1.0);
        this.depthNoiseBuffer = this.depthNoise.getRegion(this.depthNoiseBuffer, var2, var3, var4, var5, 1, var7, 100.0, 0.0, 100.0);
        this.perlinNoiseBuffer = this.perlinNoise1
            .getRegion(this.perlinNoiseBuffer, var2, var3, var4, var5, var6, var7, var8 / 80.0, var10 / 60.0, var8 / 80.0);
        this.minLimitPerlinNoiseBuffer = this.minLimitPerlinNoise
            .getRegion(this.minLimitPerlinNoiseBuffer, var2, var3, var4, var5, var6, var7, var8, var10, var8);
        this.maxLimitPerlinNoiseBuffer = this.maxLimitPerlinNoise
            .getRegion(this.maxLimitPerlinNoiseBuffer, var2, var3, var4, var5, var6, var7, var8, var10, var8);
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
                double var17 = (this.scaleNoiseBuffer[var13] + 256.0) / 512.0;
                if (var17 > 1.0) {
                    var17 = 1.0;
                }

                double var19 = 0.0;
                double var21 = this.depthNoiseBuffer[var13] / 8000.0;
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
                    double var28 = this.minLimitPerlinNoiseBuffer[var12] / 512.0;
                    double var30 = this.maxLimitPerlinNoiseBuffer[var12] / 512.0;
                    double var32 = (this.perlinNoiseBuffer[var12] / 10.0 + 1.0) / 2.0;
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
    public boolean hasChunk(int var1, int var2) {
        return true;
    }

    @Override
    public void populateChunk(ChunkSource var1, int var2, int var3) {
        FallingBlock.fallImmediately = true;
        int var4 = var2 * 16;
        int var5 = var3 * 16;
        this.fortress.place(this.world, this.random, var2, var3);

        for (int var6 = 0; var6 < 8; var6++) {
            int var7 = var4 + this.random.nextInt(16) + 8;
            int var8 = this.random.nextInt(120) + 4;
            int var9 = var5 + this.random.nextInt(16) + 8;
            new LiquidPocketFeature(Blocks.FLOWING_LAVA, false).place(this.world, this.random, var7, var8, var9);
        }

        int var12 = this.random.nextInt(this.random.nextInt(10) + 1) + 1;

        for (int var14 = 0; var14 < var12; var14++) {
            int var20 = var4 + this.random.nextInt(16) + 8;
            int var27 = this.random.nextInt(120) + 4;
            int var10 = var5 + this.random.nextInt(16) + 8;
            new FirePatchFeature().place(this.world, this.random, var20, var27, var10);
        }

        var12 = this.random.nextInt(this.random.nextInt(10) + 1);

        for (int var15 = 0; var15 < var12; var15++) {
            int var21 = var4 + this.random.nextInt(16) + 8;
            int var28 = this.random.nextInt(120) + 4;
            int var34 = var5 + this.random.nextInt(16) + 8;
            new UpsideDownGlowstoneClusterFeature().place(this.world, this.random, var21, var28, var34);
        }

        for (int var16 = 0; var16 < 10; var16++) {
            int var22 = var4 + this.random.nextInt(16) + 8;
            int var29 = this.random.nextInt(128);
            int var35 = var5 + this.random.nextInt(16) + 8;
            new GlowstoneClusterFeature().place(this.world, this.random, var22, var29, var35);
        }

        if (this.random.nextInt(1) == 0) {
            int var17 = var4 + this.random.nextInt(16) + 8;
            int var23 = this.random.nextInt(128);
            int var30 = var5 + this.random.nextInt(16) + 8;
            new PlantFeature(Blocks.BROWN_MUSHROOM).place(this.world, this.random, var17, var23, var30);
        }

        if (this.random.nextInt(1) == 0) {
            int var18 = var4 + this.random.nextInt(16) + 8;
            int var24 = this.random.nextInt(128);
            int var31 = var5 + this.random.nextInt(16) + 8;
            new PlantFeature(Blocks.RED_MUSHROOM).place(this.world, this.random, var18, var24, var31);
        }

        VeinFeature var19 = new VeinFeature(Blocks.QUARTZ_ORE, 13, Blocks.NETHERRACK);

        for (int var25 = 0; var25 < 16; var25++) {
            int var32 = var4 + this.random.nextInt(16);
            int var36 = this.random.nextInt(108) + 10;
            int var11 = var5 + this.random.nextInt(16);
            var19.place(this.world, this.random, var32, var36, var11);
        }

        for (int var26 = 0; var26 < 16; var26++) {
            int var33 = var4 + this.random.nextInt(16);
            int var37 = this.random.nextInt(108) + 10;
            int var38 = var5 + this.random.nextInt(16);
            new LiquidPocketFeature(Blocks.FLOWING_LAVA, true).place(this.world, this.random, var33, var37, var38);
        }

        FallingBlock.fallImmediately = false;
    }

    @Override
    public boolean save(boolean var1, ProgressListener var2) {
        return true;
    }

    @Override
    public void flush() {
    }

    @Override
    public boolean tick() {
        return false;
    }

    @Override
    public boolean shouldSave() {
        return true;
    }

    @Override
    public String getDebugInfo() {
        return "HellRandomLevelSource";
    }

    @Override
    public List getSpawnEntries(MobCategory var1, int var2, int var3, int var4) {
        if (var1 == MobCategory.MONSTER) {
            if (this.fortress.isInside(var2, var3, var4)) {
                return this.fortress.getMonsterSpawnEntries();
            }

            if (this.fortress.isInsideBounds(var2, var3, var4) && this.world.getBlock(var2, var3 - 1, var4) == Blocks.NETHER_BRICKS) {
                return this.fortress.getMonsterSpawnEntries();
            }
        }

        Biome var5 = this.world.getBiome(var2, var4);
        return var5 == null ? null : var5.getSpawnEntries(var1);
    }

    @Override
    public BlockPos findNearestStructure(World var1, String var2, int var3, int var4, int var5) {
        return null;
    }

    @Override
    public int size() {
        return 0;
    }

    @Override
    public void placeStructures(int var1, int var2) {
        this.fortress.place(this, this.world, var1, var2, null);
    }
}

