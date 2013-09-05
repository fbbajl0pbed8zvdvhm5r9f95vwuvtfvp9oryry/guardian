package net.minecraft.world.gen.chunk;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.FallingBlock;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.util.ProgressListener;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.ChunkSource;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.gen.noise.PerlinNoise;

public class TheEndChunkGenerator implements ChunkSource {
    private Random random;
    private PerlinNoise minLimitPerlinNoise;
    private PerlinNoise maxLimitPerlinNoise;
    private PerlinNoise perlinNoise1;
    public PerlinNoise scaleNoise;
    public PerlinNoise depthNoise;
    private World world;
    private double[] heightMap;
    private Biome[] biomes;
    double[] perlinNoiseBuffer;
    double[] minLimitPerlinNoiseBuffer;
    double[] maxLimitPerlinNoiseBuffer;
    double[] scaleNoiseBuffer;
    double[] depthNoiseBuffer;
    int[][] waterDepths = new int[32][32];

    public TheEndChunkGenerator(World var1, long var2) {
        this.world = var1;
        this.random = new Random(var2);
        this.minLimitPerlinNoise = new PerlinNoise(this.random, 16);
        this.maxLimitPerlinNoise = new PerlinNoise(this.random, 16);
        this.perlinNoise1 = new PerlinNoise(this.random, 8);
        this.scaleNoise = new PerlinNoise(this.random, 10);
        this.depthNoise = new PerlinNoise(this.random, 16);
    }

    public void buildTerrain(int var1, int var2, byte[] var3, Biome[] var4) {
        byte var5 = 2;
        int var6 = var5 + 1;
        byte var7 = 33;
        int var8 = var5 + 1;
        this.heightMap = this.generateHeightMap(this.heightMap, var1 * var5, 0, var2 * var5, var6, var7, var8);

        for (int var9 = 0; var9 < var5; var9++) {
            for (int var10 = 0; var10 < var5; var10++) {
                for (int var11 = 0; var11 < 32; var11++) {
                    double var12 = 0.25;
                    double var14 = this.heightMap[((var9 + 0) * var8 + var10 + 0) * var7 + var11 + 0];
                    double var16 = this.heightMap[((var9 + 0) * var8 + var10 + 1) * var7 + var11 + 0];
                    double var18 = this.heightMap[((var9 + 1) * var8 + var10 + 0) * var7 + var11 + 0];
                    double var20 = this.heightMap[((var9 + 1) * var8 + var10 + 1) * var7 + var11 + 0];
                    double var22 = (this.heightMap[((var9 + 0) * var8 + var10 + 0) * var7 + var11 + 1] - var14) * var12;
                    double var24 = (this.heightMap[((var9 + 0) * var8 + var10 + 1) * var7 + var11 + 1] - var16) * var12;
                    double var26 = (this.heightMap[((var9 + 1) * var8 + var10 + 0) * var7 + var11 + 1] - var18) * var12;
                    double var28 = (this.heightMap[((var9 + 1) * var8 + var10 + 1) * var7 + var11 + 1] - var20) * var12;

                    for (int var30 = 0; var30 < 4; var30++) {
                        double var31 = 0.125;
                        double var33 = var14;
                        double var35 = var16;
                        double var37 = (var18 - var14) * var31;
                        double var39 = (var20 - var16) * var31;

                        for (int var41 = 0; var41 < 8; var41++) {
                            int var42 = var41 + var9 * 8 << 11 | 0 + var10 * 8 << 7 | var11 * 4 + var30;
                            short var43 = 128;
                            double var44 = 0.125;
                            double var46 = var33;
                            double var48 = (var35 - var33) * var44;

                            for (int var50 = 0; var50 < 8; var50++) {
                                Block var51 = null;
                                if (var46 > 0.0) {
                                    var51 = Blocks.END_STONE;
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

    public void buildSurfaces(int var1, int var2, byte[] var3, Biome[] var4) {
        for (int var5 = 0; var5 < 16; var5++) {
            for (int var6 = 0; var6 < 16; var6++) {
                byte var7 = 1;
                int var8 = -1;
                byte var9 = OverworldChunkGenerator.getBlockId(Blocks.END_STONE);
                byte var10 = OverworldChunkGenerator.getBlockId(Blocks.END_STONE);

                for (int var11 = 127; var11 >= 0; var11--) {
                    int var12 = (var6 * 16 + var5) * 128 + var11;
                    Block var13 = Block.byId(var3[var12]);
                    if (var13 == null) {
                        var8 = -1;
                    } else if (var13 == Blocks.STONE) {
                        if (var8 == -1) {
                            if (var7 <= 0) {
                                var9 = 0;
                                var10 = OverworldChunkGenerator.getBlockId(Blocks.END_STONE);
                            }

                            var8 = var7;
                            if (var11 >= 0) {
                                var3[var12] = var9;
                            } else {
                                var3[var12] = var10;
                            }
                        } else if (var8 > 0) {
                            var8--;
                            var3[var12] = var10;
                        }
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
        this.biomes = this.world.getBiomeSource().getBiomes(this.biomes, var1 * 16, var2 * 16, 16, 16);
        this.buildTerrain(var1, var2, var3, this.biomes);
        this.buildSurfaces(var1, var2, var3, this.biomes);
        WorldChunk var4 = new WorldChunk(this.world, var3, var1, var2);
        byte[] var5 = var4.getBiomes();

        for (int var6 = 0; var6 < var5.length; var6++) {
            var5[var6] = (byte)this.biomes[var6].id;
        }

        var4.populateHeightMap();
        return var4;
    }

    private double[] generateHeightMap(double[] var1, int var2, int var3, int var4, int var5, int var6, int var7) {
        if (var1 == null) {
            var1 = new double[var5 * var6 * var7];
        }

        double var8 = 684.412;
        double var10 = 684.412;
        this.scaleNoiseBuffer = this.scaleNoise.getRegion(this.scaleNoiseBuffer, var2, var4, var5, var7, 1.121, 1.121, 0.5);
        this.depthNoiseBuffer = this.depthNoise.getRegion(this.depthNoiseBuffer, var2, var4, var5, var7, 200.0, 200.0, 0.5);
        var8 *= 2.0;
        this.perlinNoiseBuffer = this.perlinNoise1
            .getRegion(this.perlinNoiseBuffer, var2, var3, var4, var5, var6, var7, var8 / 80.0, var10 / 160.0, var8 / 80.0);
        this.minLimitPerlinNoiseBuffer = this.minLimitPerlinNoise
            .getRegion(this.minLimitPerlinNoiseBuffer, var2, var3, var4, var5, var6, var7, var8, var10, var8);
        this.maxLimitPerlinNoiseBuffer = this.maxLimitPerlinNoise
            .getRegion(this.maxLimitPerlinNoiseBuffer, var2, var3, var4, var5, var6, var7, var8, var10, var8);
        int var12 = 0;
        int var13 = 0;

        for (int var14 = 0; var14 < var5; var14++) {
            for (int var15 = 0; var15 < var7; var15++) {
                double var16 = (this.scaleNoiseBuffer[var13] + 256.0) / 512.0;
                if (var16 > 1.0) {
                    var16 = 1.0;
                }

                double var18 = this.depthNoiseBuffer[var13] / 8000.0;
                if (var18 < 0.0) {
                    var18 = -var18 * 0.3;
                }

                var18 = var18 * 3.0 - 2.0;
                float var20 = (var14 + var2 - 0) / 1.0F;
                float var21 = (var15 + var4 - 0) / 1.0F;
                float var22 = 100.0F - MathHelper.sqrt(var20 * var20 + var21 * var21) * 8.0F;
                if (var22 > 80.0F) {
                    var22 = 80.0F;
                }

                if (var22 < -100.0F) {
                    var22 = -100.0F;
                }

                if (var18 > 1.0) {
                    var18 = 1.0;
                }

                var18 /= 8.0;
                var18 = 0.0;
                if (var16 < 0.0) {
                    var16 = 0.0;
                }

                var16 += 0.5;
                var18 = var18 * var6 / 16.0;
                var13++;
                double var23 = var6 / 2.0;

                for (int var25 = 0; var25 < var6; var25++) {
                    double var26 = 0.0;
                    double var28 = (var25 - var23) * 8.0 / var16;
                    if (var28 < 0.0) {
                        var28 *= -1.0;
                    }

                    double var30 = this.minLimitPerlinNoiseBuffer[var12] / 512.0;
                    double var32 = this.maxLimitPerlinNoiseBuffer[var12] / 512.0;
                    double var34 = (this.perlinNoiseBuffer[var12] / 10.0 + 1.0) / 2.0;
                    if (var34 < 0.0) {
                        var26 = var30;
                    } else if (var34 > 1.0) {
                        var26 = var32;
                    } else {
                        var26 = var30 + (var32 - var30) * var34;
                    }

                    var26 -= 8.0;
                    var26 += var22;
                    byte var36 = 2;
                    if (var25 > var6 / 2 - var36) {
                        double var37 = (var25 - (var6 / 2 - var36)) / 64.0F;
                        if (var37 < 0.0) {
                            var37 = 0.0;
                        }

                        if (var37 > 1.0) {
                            var37 = 1.0;
                        }

                        var26 = var26 * (1.0 - var37) + -3000.0 * var37;
                    }

                    var36 = 8;
                    if (var25 < var36) {
                        double var50 = (var36 - var25) / (var36 - 1.0F);
                        var26 = var26 * (1.0 - var50) + -30.0 * var50;
                    }

                    var1[var12] = var26;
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
        Biome var6 = this.world.getBiome(var4 + 16, var5 + 16);
        var6.decorate(this.world, this.world.random, var4, var5);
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
        return "RandomLevelSource";
    }

    @Override
    public List getSpawnEntries(MobCategory var1, int var2, int var3, int var4) {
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
    }
}

