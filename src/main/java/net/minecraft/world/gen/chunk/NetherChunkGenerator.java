package net.minecraft.world.gen.chunk;

import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.Blocks;
import net.minecraft.block.FallingBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.predicate.BlockPredicate;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.BlockStateStorage;
import net.minecraft.world.chunk.ChunkGenerator;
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

public class NetherChunkGenerator implements ChunkGenerator {
    protected static final BlockState AIR = Blocks.AIR.defaultState();
    protected static final BlockState NETHERRACK = Blocks.NETHERRACK.defaultState();
    protected static final BlockState BEDROCK = Blocks.BEDROCK.defaultState();
    protected static final BlockState LAVA = Blocks.LAVA.defaultState();
    protected static final BlockState GRAVEL = Blocks.GRAVEL.defaultState();
    protected static final BlockState SOUL_SAND = Blocks.SOUL_SAND.defaultState();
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
    private final Feature quartzOreVein = new VeinFeature(Blocks.QUARTZ_ORE.defaultState(), 14, BlockPredicate.of(Blocks.NETHERRACK));
    private final Feature magmaVein = new VeinFeature(Blocks.MAGMA.defaultState(), 33, BlockPredicate.of(Blocks.NETHERRACK));
    private final LiquidPocketFeature exposedLavaPocket = new LiquidPocketFeature(Blocks.FLOWING_LAVA, true);
    private final LiquidPocketFeature lavaPocket = new LiquidPocketFeature(Blocks.FLOWING_LAVA, false);
    private final PlantFeature brownMushroom = new PlantFeature(Blocks.BROWN_MUSHROOM.defaultState());
    private final PlantFeature redMushroom = new PlantFeature(Blocks.RED_MUSHROOM.defaultState());
    private final FortressStructure fortress = new FortressStructure();
    private final Generator cave = new NetherCaveCarver();
    double[] perlinNoiseBuffer;
    double[] minLimitPerlinNoiseBuffer;
    double[] maxLimitPerlinNoiseBuffer;
    double[] scaleNoiseBuffer;
    double[] depthNoiseBuffer;

    public NetherChunkGenerator(World world, boolean bl, long l) {
        this.world = world;
        this.placeStructures = bl;
        this.random = new Random(l);
        this.minLimitPerlinNoise = new PerlinNoise(this.random, 16);
        this.maxLimitPerlinNoise = new PerlinNoise(this.random, 16);
        this.perlinNoise1 = new PerlinNoise(this.random, 8);
        this.perlinNoise2 = new PerlinNoise(this.random, 4);
        this.perlinNoise3 = new PerlinNoise(this.random, 4);
        this.scaleNoise = new PerlinNoise(this.random, 10);
        this.depthNoise = new PerlinNoise(this.random, 16);
        world.setSeaLevel(63);
    }

    public void buildTerrain(int i, int j, BlockStateStorage blockStateStorage) {
        int k = 4;
        int l = this.world.getSeaLevel() / 2 + 1;
        int m = 5;
        int n = 17;
        int o = 5;
        this.heightMap = this.generateHeightMap(this.heightMap, i * 4, 0, j * 4, 5, 17, 5);

        for (int p = 0; p < 4; p++) {
            for (int q = 0; q < 4; q++) {
                for (int r = 0; r < 16; r++) {
                    double d = 0.125;
                    double e = this.heightMap[((p + 0) * 5 + q + 0) * 17 + r + 0];
                    double f = this.heightMap[((p + 0) * 5 + q + 1) * 17 + r + 0];
                    double g = this.heightMap[((p + 1) * 5 + q + 0) * 17 + r + 0];
                    double h = this.heightMap[((p + 1) * 5 + q + 1) * 17 + r + 0];
                    double s = (this.heightMap[((p + 0) * 5 + q + 0) * 17 + r + 1] - e) * 0.125;
                    double t = (this.heightMap[((p + 0) * 5 + q + 1) * 17 + r + 1] - f) * 0.125;
                    double u = (this.heightMap[((p + 1) * 5 + q + 0) * 17 + r + 1] - g) * 0.125;
                    double v = (this.heightMap[((p + 1) * 5 + q + 1) * 17 + r + 1] - h) * 0.125;

                    for (int w = 0; w < 8; w++) {
                        double x = 0.25;
                        double y = e;
                        double z = f;
                        double ab = (g - e) * 0.25;
                        double bb = (h - f) * 0.25;

                        for (int cb = 0; cb < 4; cb++) {
                            double db = 0.25;
                            double eb = y;
                            double fb = (z - y) * 0.25;

                            for (int gb = 0; gb < 4; gb++) {
                                BlockState blockState = null;
                                if (r * 8 + w < l) {
                                    blockState = LAVA;
                                }

                                if (eb > 0.0) {
                                    blockState = NETHERRACK;
                                }

                                int hb = cb + p * 4;
                                int ib = w + r * 8;
                                int jb = gb + q * 4;
                                blockStateStorage.set(hb, ib, jb, blockState);
                                eb += fb;
                            }

                            y += ab;
                            z += bb;
                        }

                        e += s;
                        f += t;
                        g += u;
                        h += v;
                    }
                }
            }
        }
    }

    public void buildSurfaces(int i, int j, BlockStateStorage blockStateStorage) {
        int k = this.world.getSeaLevel() + 1;
        double d = 0.03125;
        this.sandBuffer = this.perlinNoise2.getRegion(this.sandBuffer, i * 16, j * 16, 0, 16, 16, 1, 0.03125, 0.03125, 1.0);
        this.gravelBuffer = this.perlinNoise2.getRegion(this.gravelBuffer, i * 16, 109, j * 16, 16, 1, 16, 0.03125, 1.0, 0.03125);
        this.depthBuffer = this.perlinNoise3.getRegion(this.depthBuffer, i * 16, j * 16, 0, 16, 16, 1, 0.0625, 0.0625, 0.0625);

        for (int l = 0; l < 16; l++) {
            for (int m = 0; m < 16; m++) {
                boolean bl = this.sandBuffer[l + m * 16] + this.random.nextDouble() * 0.2 > 0.0;
                boolean bl2 = this.gravelBuffer[l + m * 16] + this.random.nextDouble() * 0.2 > 0.0;
                int n = (int)(this.depthBuffer[l + m * 16] / 3.0 + 3.0 + this.random.nextDouble() * 0.25);
                int o = -1;
                BlockState blockState = NETHERRACK;
                BlockState blockState2 = NETHERRACK;

                for (int p = 127; p >= 0; p--) {
                    if (p < 127 - this.random.nextInt(5) && p > this.random.nextInt(5)) {
                        BlockState blockState3 = blockStateStorage.get(m, p, l);
                        if (blockState3.getBlock() != null && !blockState3.isAir()) {
                            if (blockState3.getBlock() == Blocks.NETHERRACK) {
                                if (o == -1) {
                                    if (n <= 0) {
                                        blockState = AIR;
                                        blockState2 = NETHERRACK;
                                    } else if (p >= k - 4 && p <= k + 1) {
                                        blockState = NETHERRACK;
                                        blockState2 = NETHERRACK;
                                        if (bl2) {
                                            blockState = GRAVEL;
                                            blockState2 = NETHERRACK;
                                        }

                                        if (bl) {
                                            blockState = SOUL_SAND;
                                            blockState2 = SOUL_SAND;
                                        }
                                    }

                                    if (p < k && (blockState == null || blockState.isAir())) {
                                        blockState = LAVA;
                                    }

                                    o = n;
                                    if (p >= k - 1) {
                                        blockStateStorage.set(m, p, l, blockState);
                                    } else {
                                        blockStateStorage.set(m, p, l, blockState2);
                                    }
                                } else if (o > 0) {
                                    o--;
                                    blockStateStorage.set(m, p, l, blockState2);
                                }
                            }
                        } else {
                            o = -1;
                        }
                    } else {
                        blockStateStorage.set(m, p, l, BEDROCK);
                    }
                }
            }
        }
    }

    @Override
    public WorldChunk generateChunk(int i, int j) {
        this.random.setSeed(i * 341873128712L + j * 132897987541L);
        BlockStateStorage blockStateStorage = new BlockStateStorage();
        this.buildTerrain(i, j, blockStateStorage);
        this.buildSurfaces(i, j, blockStateStorage);
        this.cave.place(this.world, i, j, blockStateStorage);
        if (this.placeStructures) {
            this.fortress.place(this.world, i, j, blockStateStorage);
        }

        WorldChunk worldChunk = new WorldChunk(this.world, blockStateStorage, i, j);
        Biome[] biomes = this.world.getBiomeSource().getBiomes(null, i * 16, j * 16, 16, 16);
        byte[] bs = worldChunk.getBiomes();

        for (int k = 0; k < bs.length; k++) {
            bs[k] = (byte)Biome.getId(biomes[k]);
        }

        worldChunk.resetBorderLightChecks();
        return worldChunk;
    }

    private double[] generateHeightMap(double[] ds, int i, int j, int k, int l, int m, int n) {
        if (ds == null) {
            ds = new double[l * m * n];
        }

        double d = 684.412;
        double e = 2053.236;
        this.scaleNoiseBuffer = this.scaleNoise.getRegion(this.scaleNoiseBuffer, i, j, k, l, 1, n, 1.0, 0.0, 1.0);
        this.depthNoiseBuffer = this.depthNoise.getRegion(this.depthNoiseBuffer, i, j, k, l, 1, n, 100.0, 0.0, 100.0);
        this.perlinNoiseBuffer = this.perlinNoise1.getRegion(this.perlinNoiseBuffer, i, j, k, l, m, n, 8.555150000000001, 34.2206, 8.555150000000001);
        this.minLimitPerlinNoiseBuffer = this.minLimitPerlinNoise.getRegion(this.minLimitPerlinNoiseBuffer, i, j, k, l, m, n, 684.412, 2053.236, 684.412);
        this.maxLimitPerlinNoiseBuffer = this.maxLimitPerlinNoise.getRegion(this.maxLimitPerlinNoiseBuffer, i, j, k, l, m, n, 684.412, 2053.236, 684.412);
        int o = 0;
        double[] es = new double[m];

        for (int p = 0; p < m; p++) {
            es[p] = Math.cos(p * Math.PI * 6.0 / m) * 2.0;
            double f = p;
            if (p > m / 2) {
                f = m - 1 - p;
            }

            if (f < 4.0) {
                f = 4.0 - f;
                es[p] -= f * f * f * 10.0;
            }
        }

        for (int q = 0; q < l; q++) {
            for (int r = 0; r < n; r++) {
                double g = 0.0;

                for (int s = 0; s < m; s++) {
                    double h = es[s];
                    double t = this.minLimitPerlinNoiseBuffer[o] / 512.0;
                    double u = this.maxLimitPerlinNoiseBuffer[o] / 512.0;
                    double v = (this.perlinNoiseBuffer[o] / 10.0 + 1.0) / 2.0;
                    double w;
                    if (v < 0.0) {
                        w = t;
                    } else if (v > 1.0) {
                        w = u;
                    } else {
                        w = t + (u - t) * v;
                    }

                    w -= h;
                    if (s > m - 4) {
                        double z = (s - (m - 4)) / 3.0F;
                        w = w * (1.0 - z) + -10.0 * z;
                    }

                    if (s < 0.0) {
                        double ab = (0.0 - s) / 4.0;
                        ab = MathHelper.clamp(ab, 0.0, 1.0);
                        w = w * (1.0 - ab) + -10.0 * ab;
                    }

                    ds[o] = w;
                    o++;
                }
            }
        }

        return ds;
    }

    @Override
    public void populateChunk(int i, int j) {
        FallingBlock.fallImmediately = true;
        int k = i * 16;
        int l = j * 16;
        BlockPos blockPos = new BlockPos(k, 0, l);
        Biome biome = this.world.getBiome(blockPos.add(16, 0, 16));
        ChunkPos chunkPos = new ChunkPos(i, j);
        this.fortress.place(this.world, this.random, chunkPos);

        for (int m = 0; m < 8; m++) {
            this.lavaPocket
                .place(this.world, this.random, blockPos.add(this.random.nextInt(16) + 8, this.random.nextInt(120) + 4, this.random.nextInt(16) + 8));
        }

        for (int n = 0; n < this.random.nextInt(this.random.nextInt(10) + 1) + 1; n++) {
            this.firePatch.place(this.world, this.random, blockPos.add(this.random.nextInt(16) + 8, this.random.nextInt(120) + 4, this.random.nextInt(16) + 8));
        }

        for (int o = 0; o < this.random.nextInt(this.random.nextInt(10) + 1); o++) {
            this.upsideDownGlowstoneCluster
                .place(this.world, this.random, blockPos.add(this.random.nextInt(16) + 8, this.random.nextInt(120) + 4, this.random.nextInt(16) + 8));
        }

        for (int p = 0; p < 10; p++) {
            this.glowstoneCluster
                .place(this.world, this.random, blockPos.add(this.random.nextInt(16) + 8, this.random.nextInt(128), this.random.nextInt(16) + 8));
        }

        if (this.random.nextBoolean()) {
            this.brownMushroom.place(this.world, this.random, blockPos.add(this.random.nextInt(16) + 8, this.random.nextInt(128), this.random.nextInt(16) + 8));
        }

        if (this.random.nextBoolean()) {
            this.redMushroom.place(this.world, this.random, blockPos.add(this.random.nextInt(16) + 8, this.random.nextInt(128), this.random.nextInt(16) + 8));
        }

        for (int q = 0; q < 16; q++) {
            this.quartzOreVein.place(this.world, this.random, blockPos.add(this.random.nextInt(16), this.random.nextInt(108) + 10, this.random.nextInt(16)));
        }

        int r = this.world.getSeaLevel() / 2 + 1;

        for (int s = 0; s < 4; s++) {
            this.magmaVein.place(this.world, this.random, blockPos.add(this.random.nextInt(16), r - 5 + this.random.nextInt(10), this.random.nextInt(16)));
        }

        for (int t = 0; t < 16; t++) {
            this.exposedLavaPocket
                .place(this.world, this.random, blockPos.add(this.random.nextInt(16), this.random.nextInt(108) + 10, this.random.nextInt(16)));
        }

        biome.decorate(this.world, this.random, new BlockPos(k, 0, l));
        FallingBlock.fallImmediately = false;
    }

    @Override
    public boolean populateChunkAfterTerrain(WorldChunk worldChunk, int i, int j) {
        return false;
    }

    @Override
    public List<Biome.SpawnEntry> getSpawnEntries(MobCategory mobCategory, BlockPos blockPos) {
        if (mobCategory == MobCategory.MONSTER) {
            if (this.fortress.isInside(blockPos)) {
                return this.fortress.getMonsterSpawnEntries();
            }

            if (this.fortress.isInsideBounds(this.world, blockPos) && this.world.getBlockState(blockPos.down()).getBlock() == Blocks.NETHER_BRICKS) {
                return this.fortress.getMonsterSpawnEntries();
            }
        }

        Biome biome = this.world.getBiome(blockPos);
        return biome.getSpawnEntries(mobCategory);
    }

    @Nullable
    @Override
    public BlockPos findNearestStructure(World world, String string, BlockPos blockPos, boolean bl) {
        return "Fortress".equals(string) && this.fortress != null ? this.fortress.findNearestPosition(world, blockPos, bl) : null;
    }

    @Override
    public boolean isInsideStructure(World world, String string, BlockPos blockPos) {
        return "Fortress".equals(string) && this.fortress != null ? this.fortress.isInside(blockPos) : false;
    }

    @Override
    public void placeStructures(WorldChunk worldChunk, int i, int j) {
        this.fortress.place(this.world, i, j, null);
    }
}

