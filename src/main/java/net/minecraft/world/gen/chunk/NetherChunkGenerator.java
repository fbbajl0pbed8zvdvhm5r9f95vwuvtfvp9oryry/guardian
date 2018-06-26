package net.minecraft.world.gen.chunk;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.gen.WorldGenRandom;
import net.minecraft.world.gen.WorldGenRegion;
import net.minecraft.world.gen.chunk.settings.NetherGeneratorSettings;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.noise.PerlinNoise;

public class NetherChunkGenerator extends AbstractChunkGenerator<NetherGeneratorSettings> {
    protected static final BlockState AIR = Blocks.AIR.defaultState();
    protected static final BlockState NETHERRACK = Blocks.NETHERRACK.defaultState();
    protected static final BlockState LAVA = Blocks.LAVA.defaultState();
    private final PerlinNoise maxLimitPerlinNoise;
    private final PerlinNoise minLimitPerlinNoise;
    private final PerlinNoise perlinNoise1;
    private final PerlinNoise lavaLakeNoise;
    private final PerlinNoise scaleNoise;
    private final PerlinNoise depthNoise;
    private final NetherGeneratorSettings settings;
    private final BlockState defaultBlock;
    private final BlockState defaultLiquid;

    public NetherChunkGenerator(World world, BiomeSource biomeSource, NetherGeneratorSettings netherGeneratorSettings) {
        super(world, biomeSource);
        this.settings = netherGeneratorSettings;
        this.defaultBlock = this.settings.getDefaultBlock();
        this.defaultLiquid = this.settings.getDefaultFluid();
        WorldGenRandom worldGenRandom = new WorldGenRandom(this.seed);
        this.maxLimitPerlinNoise = new PerlinNoise(worldGenRandom, 16);
        this.minLimitPerlinNoise = new PerlinNoise(worldGenRandom, 16);
        this.perlinNoise1 = new PerlinNoise(worldGenRandom, 8);
        worldGenRandom.consumeCount(1048);
        this.lavaLakeNoise = new PerlinNoise(worldGenRandom, 4);
        this.scaleNoise = new PerlinNoise(worldGenRandom, 10);
        this.depthNoise = new PerlinNoise(worldGenRandom, 16);
        world.setSeaLevel(63);
    }

    public void buildTerrain(int i, int j, ChunkAccess chunkAccess) {
        int k = 4;
        int l = this.world.getSeaLevel() / 2 + 1;
        int m = 5;
        int n = 17;
        int o = 5;
        double[] ds = this.generateHeightMap(i * 4, 0, j * 4, 5, 17, 5);
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int p = 0; p < 4; p++) {
            for (int q = 0; q < 4; q++) {
                for (int r = 0; r < 16; r++) {
                    double d = 0.125;
                    double e = ds[((p + 0) * 5 + q + 0) * 17 + r + 0];
                    double f = ds[((p + 0) * 5 + q + 1) * 17 + r + 0];
                    double g = ds[((p + 1) * 5 + q + 0) * 17 + r + 0];
                    double h = ds[((p + 1) * 5 + q + 1) * 17 + r + 0];
                    double s = (ds[((p + 0) * 5 + q + 0) * 17 + r + 1] - e) * 0.125;
                    double t = (ds[((p + 0) * 5 + q + 1) * 17 + r + 1] - f) * 0.125;
                    double u = (ds[((p + 1) * 5 + q + 0) * 17 + r + 1] - g) * 0.125;
                    double v = (ds[((p + 1) * 5 + q + 1) * 17 + r + 1] - h) * 0.125;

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
                                BlockState blockState = AIR;
                                if (r * 8 + w < l) {
                                    blockState = this.defaultLiquid;
                                }

                                if (eb > 0.0) {
                                    blockState = this.defaultBlock;
                                }

                                int hb = cb + p * 4;
                                int ib = w + r * 8;
                                int jb = gb + q * 4;
                                chunkAccess.setBlockState(mutable.set(hb, ib, jb), blockState, false);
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

    @Override
    protected void placeBedrock(ChunkAccess chunkAccess, Random random) {
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        int i = chunkAccess.getPos().getMinBlockPosX();
        int j = chunkAccess.getPos().getMinBlockPosZ();

        for (BlockPos blockPos : BlockPos.iterateRegion(i, 0, j, i + 16, 0, j + 16)) {
            for (int k = 127; k > 122; k--) {
                if (k >= 127 - random.nextInt(5)) {
                    chunkAccess.setBlockState(mutable.set(blockPos.getX(), k, blockPos.getZ()), Blocks.BEDROCK.defaultState(), false);
                }
            }

            for (int l = 4; l >= 0; l--) {
                if (l <= random.nextInt(5)) {
                    chunkAccess.setBlockState(mutable.set(blockPos.getX(), l, blockPos.getZ()), Blocks.BEDROCK.defaultState(), false);
                }
            }
        }
    }

    @Override
    public double[] getSurfaceNoise(int i, int j) {
        double d = 0.03125;
        return this.lavaLakeNoise.getRegion(i << 4, j << 4, 0, 16, 16, 1, 0.0625, 0.0625, 0.0625);
    }

    @Override
    public void generate(ChunkAccess chunkAccess) {
        ChunkPos chunkPos = chunkAccess.getPos();
        int i = chunkPos.x;
        int j = chunkPos.z;
        WorldGenRandom worldGenRandom = new WorldGenRandom();
        worldGenRandom.setBaseChunkSeed(i, j);
        Biome[] biomes = this.biomeSource.getBiomes(i * 16, j * 16, 16, 16);
        chunkAccess.setBiomes(biomes);
        this.buildTerrain(i, j, chunkAccess);
        this.buildSurfaces(chunkAccess, biomes, worldGenRandom, this.world.getSeaLevel());
        this.placeBedrock(chunkAccess, worldGenRandom);
        chunkAccess.addHeightMaps(HeightMap.Type.WORLD_SURFACE_WORLDGEN, HeightMap.Type.OCEAN_FLOOR_WORLDGEN);
        chunkAccess.setStatus(ChunkStatus.BASE);
    }

    private double[] generateHeightMap(int i, int j, int k, int l, int m, int n) {
        double[] ds = new double[l * m * n];
        double d = 684.412;
        double e = 2053.236;
        double[] es = this.scaleNoise.getRegion(i, j, k, l, 1, n, 1.0, 0.0, 1.0);
        double[] fs = this.depthNoise.getRegion(i, j, k, l, 1, n, 100.0, 0.0, 100.0);
        double[] gs = this.perlinNoise1.getRegion(i, j, k, l, m, n, 8.555150000000001, 34.2206, 8.555150000000001);
        double[] hs = this.maxLimitPerlinNoise.getRegion(i, j, k, l, m, n, 684.412, 2053.236, 684.412);
        double[] is = this.minLimitPerlinNoise.getRegion(i, j, k, l, m, n, 684.412, 2053.236, 684.412);
        double[] js = new double[m];

        for (int o = 0; o < m; o++) {
            js[o] = Math.cos(o * Math.PI * 6.0 / m) * 2.0;
            double f = o;
            if (o > m / 2) {
                f = m - 1 - o;
            }

            if (f < 4.0) {
                f = 4.0 - f;
                js[o] -= f * f * f * 10.0;
            }
        }

        int p = 0;

        for (int q = 0; q < l; q++) {
            for (int r = 0; r < n; r++) {
                double g = 0.0;

                for (int s = 0; s < m; s++) {
                    double h = js[s];
                    double t = hs[p] / 512.0;
                    double u = is[p] / 512.0;
                    double v = (gs[p] / 10.0 + 1.0) / 2.0;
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
                        w = w * (1.0 - z) - 10.0 * z;
                    }

                    if (s < 0.0) {
                        double ab = (0.0 - s) / 4.0;
                        ab = MathHelper.clamp(ab, 0.0, 1.0);
                        w = w * (1.0 - ab) - 10.0 * ab;
                    }

                    ds[p] = w;
                    p++;
                }
            }
        }

        return ds;
    }

    @Override
    public void populate(WorldGenRegion worldGenRegion) {
    }

    @Override
    public List<Biome.SpawnEntry> getSpawnEntries(MobCategory mobCategory, BlockPos blockPos) {
        if (mobCategory == MobCategory.MONSTER) {
            if (Feature.FORTRESS.isValid(this.world, blockPos)) {
                return Feature.FORTRESS.getSpawnEntries();
            }

            if (Feature.FORTRESS.isInsideBounds(this.world, blockPos) && this.world.getBlockState(blockPos.down()).getBlock() == Blocks.NETHER_BRICKS) {
                return Feature.FORTRESS.getSpawnEntries();
            }
        }

        Biome biome = this.world.getBiome(blockPos);
        return biome.getSpawnEntries(mobCategory);
    }

    @Override
    public int tickSpawners(World world, boolean bl, boolean bl2) {
        return 0;
    }

    public NetherGeneratorSettings getSettings() {
        return this.settings;
    }

    @Override
    public int getSpawnHeight() {
        return this.world.getSeaLevel() + 1;
    }

    @Override
    public int getGenerationDepth() {
        return 128;
    }
}

