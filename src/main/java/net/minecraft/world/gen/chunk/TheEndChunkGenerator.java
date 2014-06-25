package net.minecraft.world.gen.chunk;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.FallingBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.util.ProgressListener;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.BlockStateStorage;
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

    public TheEndChunkGenerator(World var1, long var2) {
        this.world = var1;
        this.random = new Random(var2);
        this.minLimitPerlinNoise = new PerlinNoise(this.random, 16);
        this.maxLimitPerlinNoise = new PerlinNoise(this.random, 16);
        this.perlinNoise1 = new PerlinNoise(this.random, 8);
        this.scaleNoise = new PerlinNoise(this.random, 10);
        this.depthNoise = new PerlinNoise(this.random, 16);
    }

    public void buildTerrain(int var1, int var2, BlockStateStorage var3) {
        byte var4 = 2;
        int var5 = var4 + 1;
        byte var6 = 33;
        int var7 = var4 + 1;
        this.heightMap = this.generateHeightMap(this.heightMap, var1 * var4, 0, var2 * var4, var5, var6, var7);

        for (int var8 = 0; var8 < var4; var8++) {
            for (int var9 = 0; var9 < var4; var9++) {
                for (int var10 = 0; var10 < 32; var10++) {
                    double var11 = 0.25;
                    double var13 = this.heightMap[((var8 + 0) * var7 + var9 + 0) * var6 + var10 + 0];
                    double var15 = this.heightMap[((var8 + 0) * var7 + var9 + 1) * var6 + var10 + 0];
                    double var17 = this.heightMap[((var8 + 1) * var7 + var9 + 0) * var6 + var10 + 0];
                    double var19 = this.heightMap[((var8 + 1) * var7 + var9 + 1) * var6 + var10 + 0];
                    double var21 = (this.heightMap[((var8 + 0) * var7 + var9 + 0) * var6 + var10 + 1] - var13) * var11;
                    double var23 = (this.heightMap[((var8 + 0) * var7 + var9 + 1) * var6 + var10 + 1] - var15) * var11;
                    double var25 = (this.heightMap[((var8 + 1) * var7 + var9 + 0) * var6 + var10 + 1] - var17) * var11;
                    double var27 = (this.heightMap[((var8 + 1) * var7 + var9 + 1) * var6 + var10 + 1] - var19) * var11;

                    for (int var29 = 0; var29 < 4; var29++) {
                        double var30 = 0.125;
                        double var32 = var13;
                        double var34 = var15;
                        double var36 = (var17 - var13) * var30;
                        double var38 = (var19 - var15) * var30;

                        for (int var40 = 0; var40 < 8; var40++) {
                            int var41 = var40 + var8 * 8 << 11 | var9 * 8 << 7 | var10 * 4 + var29;
                            short var42 = 128;
                            double var43 = 0.125;
                            double var45 = var32;
                            double var47 = (var34 - var32) * var43;

                            for (int var49 = 0; var49 < 8; var49++) {
                                Block var50 = null;
                                if (var45 > 0.0) {
                                    var50 = Blocks.END_STONE;
                                }

                                var3.set(var41, var50);
                                var41 += var42;
                                var45 += var47;
                            }

                            var32 += var36;
                            var34 += var38;
                        }

                        var13 += var21;
                        var15 += var23;
                        var17 += var25;
                        var19 += var27;
                    }
                }
            }
        }
    }

    public void buildSurfaces(BlockStateStorage var1) {
        for (int var2 = 0; var2 < 16; var2++) {
            for (int var3 = 0; var3 < 16; var3++) {
                byte var4 = 1;
                int var5 = -1;
                BlockState var6 = Blocks.END_STONE.defaultState();
                BlockState var7 = Blocks.END_STONE.defaultState();

                for (int var8 = 127; var8 >= 0; var8--) {
                    BlockState var9 = var1.get(var2, var8, var3);
                    if (var9.getBlock().getMaterial() == Material.AIR) {
                        var5 = -1;
                    } else if (var9.getBlock() == Blocks.STONE) {
                        if (var5 == -1) {
                            if (var4 <= 0) {
                                var6 = Blocks.AIR.defaultState();
                                var7 = Blocks.END_STONE.defaultState();
                            }

                            var5 = var4;
                            if (var8 >= 0) {
                                var1.set(var2, var8, var3, var6);
                            } else {
                                var1.set(var2, var8, var3, var7);
                            }
                        } else if (var5 > 0) {
                            var5--;
                            var1.set(var2, var8, var3, var7);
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
        BlockStateStorage var3 = new BlockStateStorage();
        this.biomes = this.world.getBiomeSource().getBiomes(this.biomes, var1 * 16, var2 * 16, 16, 16);
        this.buildTerrain(var1, var2, var3);
        this.buildSurfaces(var3);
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

        for (int var13 = 0; var13 < var5; var13++) {
            for (int var14 = 0; var14 < var7; var14++) {
                float var15 = (var13 + var2) / 1.0F;
                float var16 = (var14 + var4) / 1.0F;
                float var17 = 100.0F - MathHelper.sqrt(var15 * var15 + var16 * var16) * 8.0F;
                if (var17 > 80.0F) {
                    var17 = 80.0F;
                }

                if (var17 < -100.0F) {
                    var17 = -100.0F;
                }

                for (int var18 = 0; var18 < var6; var18++) {
                    double var19 = 0.0;
                    double var21 = this.minLimitPerlinNoiseBuffer[var12] / 512.0;
                    double var23 = this.maxLimitPerlinNoiseBuffer[var12] / 512.0;
                    double var25 = (this.perlinNoiseBuffer[var12] / 10.0 + 1.0) / 2.0;
                    if (var25 < 0.0) {
                        var19 = var21;
                    } else if (var25 > 1.0) {
                        var19 = var23;
                    } else {
                        var19 = var21 + (var23 - var21) * var25;
                    }

                    var19 -= 8.0;
                    var19 += var17;
                    byte var27 = 2;
                    if (var18 > var6 / 2 - var27) {
                        double var28 = (var18 - (var6 / 2 - var27)) / 64.0F;
                        var28 = MathHelper.clamp(var28, 0.0, 1.0);
                        var19 = var19 * (1.0 - var28) + -3000.0 * var28;
                    }

                    var27 = 8;
                    if (var18 < var27) {
                        double var36 = (var27 - var18) / (var27 - 1.0F);
                        var19 = var19 * (1.0 - var36) + -30.0 * var36;
                    }

                    var1[var12] = var19;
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
        BlockPos var4 = new BlockPos(var2 * 16, 0, var3 * 16);
        this.world.getBiome(var4.add(16, 0, 16)).decorate(this.world, this.world.random, var4);
        FallingBlock.fallImmediately = false;
    }

    @Override
    public boolean populateChunkAfterTerrain(ChunkSource var1, WorldChunk var2, int var3, int var4) {
        return false;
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
    public List getSpawnEntries(MobCategory var1, BlockPos var2) {
        return this.world.getBiome(var2).getSpawnEntries(var1);
    }

    @Override
    public BlockPos findNearestStructure(World var1, String var2, BlockPos var3) {
        return null;
    }

    @Override
    public int size() {
        return 0;
    }

    @Override
    public void placeStructures(WorldChunk var1, int var2, int var3) {
    }

    @Override
    public WorldChunk getChunk(BlockPos var1) {
        return this.getChunk(var1.getX() >> 4, var1.getZ() >> 4);
    }
}

