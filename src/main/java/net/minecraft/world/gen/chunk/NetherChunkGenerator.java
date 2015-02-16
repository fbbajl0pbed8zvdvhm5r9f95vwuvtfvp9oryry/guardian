package net.minecraft.world.gen.chunk;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.FallingBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.predicate.BlockPredicate;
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
    private final Feature quartzOreVein = new VeinFeature(Blocks.QUARTZ_ORE.defaultState(), 14, BlockPredicate.of(Blocks.NETHERRACK));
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
        int m = k + 1;
        int n = 17;
        int o = k + 1;
        this.heightMap = this.generateHeightMap(this.heightMap, i * k, 0, j * k, m, n, o);

        for (int p = 0; p < k; p++) {
            for (int q = 0; q < k; q++) {
                for (int r = 0; r < 16; r++) {
                    double d = 0.125;
                    double e = this.heightMap[((p + 0) * o + q + 0) * n + r + 0];
                    double f = this.heightMap[((p + 0) * o + q + 1) * n + r + 0];
                    double g = this.heightMap[((p + 1) * o + q + 0) * n + r + 0];
                    double h = this.heightMap[((p + 1) * o + q + 1) * n + r + 0];
                    double s = (this.heightMap[((p + 0) * o + q + 0) * n + r + 1] - e) * d;
                    double t = (this.heightMap[((p + 0) * o + q + 1) * n + r + 1] - f) * d;
                    double u = (this.heightMap[((p + 1) * o + q + 0) * n + r + 1] - g) * d;
                    double v = (this.heightMap[((p + 1) * o + q + 1) * n + r + 1] - h) * d;

                    for (int w = 0; w < 8; w++) {
                        double x = 0.25;
                        double y = e;
                        double z = f;
                        double ab = (g - e) * x;
                        double bb = (h - f) * x;

                        for (int cb = 0; cb < 4; cb++) {
                            double db = 0.25;
                            double eb = y;
                            double fb = (z - y) * db;

                            for (int gb = 0; gb < 4; gb++) {
                                BlockState blockState = null;
                                if (r * 8 + w < l) {
                                    blockState = Blocks.LAVA.defaultState();
                                }

                                if (eb > 0.0) {
                                    blockState = Blocks.NETHERRACK.defaultState();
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
        this.sandBuffer = this.perlinNoise2.getRegion(this.sandBuffer, i * 16, j * 16, 0, 16, 16, 1, d, d, 1.0);
        this.gravelBuffer = this.perlinNoise2.getRegion(this.gravelBuffer, i * 16, 109, j * 16, 16, 1, 16, d, 1.0, d);
        this.depthBuffer = this.perlinNoise3.getRegion(this.depthBuffer, i * 16, j * 16, 0, 16, 16, 1, d * 2.0, d * 2.0, d * 2.0);

        for (int l = 0; l < 16; l++) {
            for (int m = 0; m < 16; m++) {
                boolean bl = this.sandBuffer[l + m * 16] + this.random.nextDouble() * 0.2 > 0.0;
                boolean bl2 = this.gravelBuffer[l + m * 16] + this.random.nextDouble() * 0.2 > 0.0;
                int n = (int)(this.depthBuffer[l + m * 16] / 3.0 + 3.0 + this.random.nextDouble() * 0.25);
                int o = -1;
                BlockState blockState = Blocks.NETHERRACK.defaultState();
                BlockState blockState2 = Blocks.NETHERRACK.defaultState();

                for (int p = 127; p >= 0; p--) {
                    if (p < 127 - this.random.nextInt(5) && p > this.random.nextInt(5)) {
                        BlockState blockState3 = blockStateStorage.get(m, p, l);
                        if (blockState3.getBlock() == null || blockState3.getBlock().getMaterial() == Material.AIR) {
                            o = -1;
                        } else if (blockState3.getBlock() == Blocks.NETHERRACK) {
                            if (o == -1) {
                                if (n <= 0) {
                                    blockState = null;
                                    blockState2 = Blocks.NETHERRACK.defaultState();
                                } else if (p >= k - 4 && p <= k + 1) {
                                    blockState = Blocks.NETHERRACK.defaultState();
                                    blockState2 = Blocks.NETHERRACK.defaultState();
                                    if (bl2) {
                                        blockState = Blocks.GRAVEL.defaultState();
                                        blockState2 = Blocks.NETHERRACK.defaultState();
                                    }

                                    if (bl) {
                                        blockState = Blocks.SOUL_SAND.defaultState();
                                        blockState2 = Blocks.SOUL_SAND.defaultState();
                                    }
                                }

                                if (p < k && (blockState == null || blockState.getBlock().getMaterial() == Material.AIR)) {
                                    blockState = Blocks.LAVA.defaultState();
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
                        blockStateStorage.set(m, p, l, Blocks.BEDROCK.defaultState());
                    }
                }
            }
        }
    }

    @Override
    public WorldChunk getChunk(int i, int j) {
        this.random.setSeed(i * 341873128712L + j * 132897987541L);
        BlockStateStorage blockStateStorage = new BlockStateStorage();
        this.buildTerrain(i, j, blockStateStorage);
        this.buildSurfaces(i, j, blockStateStorage);
        this.cave.place(this, this.world, i, j, blockStateStorage);
        if (this.placeStructures) {
            this.fortress.place(this, this.world, i, j, blockStateStorage);
        }

        WorldChunk worldChunk = new WorldChunk(this.world, blockStateStorage, i, j);
        Biome[] biomes = this.world.getBiomeSource().getBiomes(null, i * 16, j * 16, 16, 16);
        byte[] bs = worldChunk.getBiomes();

        for (int k = 0; k < bs.length; k++) {
            bs[k] = (byte)biomes[k].id;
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
        this.perlinNoiseBuffer = this.perlinNoise1.getRegion(this.perlinNoiseBuffer, i, j, k, l, m, n, d / 80.0, e / 60.0, d / 80.0);
        this.minLimitPerlinNoiseBuffer = this.minLimitPerlinNoise.getRegion(this.minLimitPerlinNoiseBuffer, i, j, k, l, m, n, d, e, d);
        this.maxLimitPerlinNoiseBuffer = this.maxLimitPerlinNoise.getRegion(this.maxLimitPerlinNoiseBuffer, i, j, k, l, m, n, d, e, d);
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
                    double h = 0.0;
                    double t = es[s];
                    double u = this.minLimitPerlinNoiseBuffer[o] / 512.0;
                    double v = this.maxLimitPerlinNoiseBuffer[o] / 512.0;
                    double w = (this.perlinNoiseBuffer[o] / 10.0 + 1.0) / 2.0;
                    if (w < 0.0) {
                        h = u;
                    } else if (w > 1.0) {
                        h = v;
                    } else {
                        h = u + (v - u) * w;
                    }

                    h -= t;
                    if (s > m - 4) {
                        double x = (s - (m - 4)) / 3.0F;
                        h = h * (1.0 - x) + -10.0 * x;
                    }

                    if (s < g) {
                        double y = (g - s) / 4.0;
                        y = MathHelper.clamp(y, 0.0, 1.0);
                        h = h * (1.0 - y) + -10.0 * y;
                    }

                    ds[o] = h;
                    o++;
                }
            }
        }

        return ds;
    }

    @Override
    public boolean hasChunk(int i, int j) {
        return true;
    }

    @Override
    public void populateChunk(ChunkSource chunkSource, int i, int j) {
        FallingBlock.fallImmediately = true;
        BlockPos blockPos = new BlockPos(i * 16, 0, j * 16);
        ChunkPos chunkPos = new ChunkPos(i, j);
        this.fortress.place(this.world, this.random, chunkPos);

        for (int k = 0; k < 8; k++) {
            this.lavaPocket
                .place(this.world, this.random, blockPos.add(this.random.nextInt(16) + 8, this.random.nextInt(120) + 4, this.random.nextInt(16) + 8));
        }

        for (int l = 0; l < this.random.nextInt(this.random.nextInt(10) + 1) + 1; l++) {
            this.firePatch.place(this.world, this.random, blockPos.add(this.random.nextInt(16) + 8, this.random.nextInt(120) + 4, this.random.nextInt(16) + 8));
        }

        for (int m = 0; m < this.random.nextInt(this.random.nextInt(10) + 1); m++) {
            this.upsideDownGlowstoneCluster
                .place(this.world, this.random, blockPos.add(this.random.nextInt(16) + 8, this.random.nextInt(120) + 4, this.random.nextInt(16) + 8));
        }

        for (int n = 0; n < 10; n++) {
            this.glowstoneCluster
                .place(this.world, this.random, blockPos.add(this.random.nextInt(16) + 8, this.random.nextInt(128), this.random.nextInt(16) + 8));
        }

        if (this.random.nextBoolean()) {
            this.brownMushroom.place(this.world, this.random, blockPos.add(this.random.nextInt(16) + 8, this.random.nextInt(128), this.random.nextInt(16) + 8));
        }

        if (this.random.nextBoolean()) {
            this.redMushroom.place(this.world, this.random, blockPos.add(this.random.nextInt(16) + 8, this.random.nextInt(128), this.random.nextInt(16) + 8));
        }

        for (int o = 0; o < 16; o++) {
            this.quartzOreVein.place(this.world, this.random, blockPos.add(this.random.nextInt(16), this.random.nextInt(108) + 10, this.random.nextInt(16)));
        }

        for (int p = 0; p < 16; p++) {
            this.exposedLavaPocket
                .place(this.world, this.random, blockPos.add(this.random.nextInt(16), this.random.nextInt(108) + 10, this.random.nextInt(16)));
        }

        FallingBlock.fallImmediately = false;
    }

    @Override
    public boolean populateChunkAfterTerrain(ChunkSource chunkSource, WorldChunk worldChunk, int i, int j) {
        return false;
    }

    @Override
    public boolean save(boolean bl, ProgressListener progressListener) {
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

    @Override
    public BlockPos findNearestStructure(World world, String string, BlockPos blockPos) {
        return null;
    }

    @Override
    public int size() {
        return 0;
    }

    @Override
    public void placeStructures(WorldChunk worldChunk, int i, int j) {
        this.fortress.place(this, this.world, i, j, null);
    }

    @Override
    public WorldChunk getChunk(BlockPos blockPos) {
        return this.getChunk(blockPos.getX() >> 4, blockPos.getZ() >> 4);
    }
}

