package net.minecraft.world.gen.chunk;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.FallingBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.predicate.BlockStatePredicate;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.util.ProgressListener;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.BlockStateStorage;
import net.minecraft.world.chunk.ChunkSource;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.gen.Generator;
import net.minecraft.world.gen.carver.NetherCaveCarver;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.FirePatchFeature;
import net.minecraft.world.gen.feature.GlowstoneClusterFeature;
import net.minecraft.world.gen.feature.LiquidPocketFeature;
import net.minecraft.world.gen.feature.PlantFeature;
import net.minecraft.world.gen.feature.UpsideDownGlowstoneClusterFeature;
import net.minecraft.world.gen.feature.VeinFeature;
import net.minecraft.world.gen.noise.PerlinNoise;
import net.minecraft.world.gen.structure.FortressStructure;

public class NetherChunkGenerator implements ChunkSource {
    private final World world;
    private final boolean placeStructures;
    private final Random random;
    private double[] sandBuffer = new double[256];
    private double[] gravelBuffer = new double[256];
    private double[] depthBuffer = new double[256];
    private double[] heightMap;
    private final PerlinNoise minLimitPerlinNoise;
    private final PerlinNoise maxLimitPerlinNoise;
    private final PerlinNoise perlinNoise1;
    private final PerlinNoise perlinNoise2;
    private final PerlinNoise perlinNoise3;
    public final PerlinNoise scaleNoise;
    public final PerlinNoise depthNoise;
    private final FirePatchFeature firePatch = new FirePatchFeature();
    private final UpsideDownGlowstoneClusterFeature upsideDownGlowstoneCluster = new UpsideDownGlowstoneClusterFeature();
    private final GlowstoneClusterFeature glowstoneCluster = new GlowstoneClusterFeature();
    private final Feature quartzOreVein = new VeinFeature(Blocks.QUARTZ_ORE.defaultState(), 14, BlockStatePredicate.of(Blocks.NETHERRACK));
    private final LiquidPocketFeature exposedLavaPocket = new LiquidPocketFeature(Blocks.FLOWING_LAVA, true);
    private final LiquidPocketFeature lavaPocket = new LiquidPocketFeature(Blocks.FLOWING_LAVA, false);
    private final PlantFeature brownMushroom = new PlantFeature(Blocks.BROWN_MUSHROOM);
    private final PlantFeature redMushroom = new PlantFeature(Blocks.RED_MUSHROOM);
    private final FortressStructure fortress = new FortressStructure();
    private final Generator cave = new NetherCaveCarver();
    double[] perlinNoiseBuffer;
    double[] minLimitPerlinNoiseBuffer;
    double[] maxLimitPerlinNoiseBuffer;
    double[] scaleNoiseBuffer;
    double[] depthNoiseBuffer;

    public NetherChunkGenerator(World var1, boolean var2, long var3) {
        this.world = var1;
        this.placeStructures = var2;
        this.random = new Random(var3);
        this.minLimitPerlinNoise = new PerlinNoise(this.random, 16);
        this.maxLimitPerlinNoise = new PerlinNoise(this.random, 16);
        this.perlinNoise1 = new PerlinNoise(this.random, 8);
        this.perlinNoise2 = new PerlinNoise(this.random, 4);
        this.perlinNoise3 = new PerlinNoise(this.random, 4);
        this.scaleNoise = new PerlinNoise(this.random, 10);
        this.depthNoise = new PerlinNoise(this.random, 16);
    }

    public void buildTerrain(int var1, int var2, BlockStateStorage var3) {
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
                            double var42 = 0.25;
                            double var44 = var33;
                            double var46 = (var35 - var33) * var42;

                            for (int var48 = 0; var48 < 4; var48++) {
                                BlockState var49 = null;
                                if (var11 * 8 + var30 < var5) {
                                    var49 = Blocks.LAVA.defaultState();
                                }

                                if (var44 > 0.0) {
                                    var49 = Blocks.NETHERRACK.defaultState();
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

    public void buildSurfaces(int var1, int var2, BlockStateStorage var3) {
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
                BlockState var13 = Blocks.NETHERRACK.defaultState();
                BlockState var14 = Blocks.NETHERRACK.defaultState();

                for (int var15 = 127; var15 >= 0; var15--) {
                    if (var15 < 127 - this.random.nextInt(5) && var15 > this.random.nextInt(5)) {
                        BlockState var16 = var3.get(var8, var15, var7);
                        if (var16.getBlock() == null || var16.getBlock().getMaterial() == Material.AIR) {
                            var12 = -1;
                        } else if (var16.getBlock() == Blocks.NETHERRACK) {
                            if (var12 == -1) {
                                if (var11 <= 0) {
                                    var13 = null;
                                    var14 = Blocks.NETHERRACK.defaultState();
                                } else if (var15 >= var4 - 4 && var15 <= var4 + 1) {
                                    var13 = Blocks.NETHERRACK.defaultState();
                                    var14 = Blocks.NETHERRACK.defaultState();
                                    if (var10) {
                                        var13 = Blocks.GRAVEL.defaultState();
                                        var14 = Blocks.NETHERRACK.defaultState();
                                    }

                                    if (var9) {
                                        var13 = Blocks.SOUL_SAND.defaultState();
                                        var14 = Blocks.SOUL_SAND.defaultState();
                                    }
                                }

                                if (var15 < var4 && (var13 == null || var13.getBlock().getMaterial() == Material.AIR)) {
                                    var13 = Blocks.LAVA.defaultState();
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
                        var3.set(var8, var15, var7, Blocks.BEDROCK.defaultState());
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
        this.buildTerrain(var1, var2, var3);
        this.buildSurfaces(var1, var2, var3);
        this.cave.place(this, this.world, var1, var2, var3);
        if (this.placeStructures) {
            this.fortress.place(this, this.world, var1, var2, var3);
        }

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
                    double var23 = this.minLimitPerlinNoiseBuffer[var12] / 512.0;
                    double var25 = this.maxLimitPerlinNoiseBuffer[var12] / 512.0;
                    double var27 = (this.perlinNoiseBuffer[var12] / 10.0 + 1.0) / 2.0;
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
    public boolean hasChunk(int var1, int var2) {
        return true;
    }

    @Override
    public void populateChunk(ChunkSource var1, int var2, int var3) {
        FallingBlock.fallImmediately = true;
        BlockPos var4 = new BlockPos(var2 * 16, 0, var3 * 16);
        ChunkPos var5 = new ChunkPos(var2, var3);
        this.fortress.place(this.world, this.random, var5);

        for (int var6 = 0; var6 < 8; var6++) {
            this.lavaPocket.place(this.world, this.random, var4.add(this.random.nextInt(16) + 8, this.random.nextInt(120) + 4, this.random.nextInt(16) + 8));
        }

        for (int var7 = 0; var7 < this.random.nextInt(this.random.nextInt(10) + 1) + 1; var7++) {
            this.firePatch.place(this.world, this.random, var4.add(this.random.nextInt(16) + 8, this.random.nextInt(120) + 4, this.random.nextInt(16) + 8));
        }

        for (int var8 = 0; var8 < this.random.nextInt(this.random.nextInt(10) + 1); var8++) {
            this.upsideDownGlowstoneCluster
                .place(this.world, this.random, var4.add(this.random.nextInt(16) + 8, this.random.nextInt(120) + 4, this.random.nextInt(16) + 8));
        }

        for (int var9 = 0; var9 < 10; var9++) {
            this.glowstoneCluster.place(this.world, this.random, var4.add(this.random.nextInt(16) + 8, this.random.nextInt(128), this.random.nextInt(16) + 8));
        }

        if (this.random.nextBoolean()) {
            this.brownMushroom.place(this.world, this.random, var4.add(this.random.nextInt(16) + 8, this.random.nextInt(128), this.random.nextInt(16) + 8));
        }

        if (this.random.nextBoolean()) {
            this.redMushroom.place(this.world, this.random, var4.add(this.random.nextInt(16) + 8, this.random.nextInt(128), this.random.nextInt(16) + 8));
        }

        for (int var10 = 0; var10 < 16; var10++) {
            this.quartzOreVein.place(this.world, this.random, var4.add(this.random.nextInt(16), this.random.nextInt(108) + 10, this.random.nextInt(16)));
        }

        for (int var11 = 0; var11 < 16; var11++) {
            this.exposedLavaPocket.place(this.world, this.random, var4.add(this.random.nextInt(16), this.random.nextInt(108) + 10, this.random.nextInt(16)));
        }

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
        return "HellRandomLevelSource";
    }

    @Override
    public List getSpawnEntries(MobCategory var1, BlockPos var2) {
        if (var1 == MobCategory.MONSTER) {
            if (this.fortress.isInside(var2)) {
                return this.fortress.getMonsterSpawnEntries();
            }

            if (this.fortress.isInsideBounds(this.world, var2) && this.world.getBlockState(var2.down()).getBlock() == Blocks.NETHER_BRICKS) {
                return this.fortress.getMonsterSpawnEntries();
            }
        }

        Biome var3 = this.world.getBiome(var2);
        return var3.getSpawnEntries(var1);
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
        this.fortress.place(this, this.world, var2, var3, null);
    }

    @Override
    public WorldChunk getChunk(BlockPos var1) {
        return this.getChunk(var1.getX() >> 4, var1.getZ() >> 4);
    }
}

