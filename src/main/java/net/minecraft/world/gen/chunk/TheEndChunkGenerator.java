package net.minecraft.world.gen.chunk;

import java.util.List;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.gen.WorldGenRandom;
import net.minecraft.world.gen.WorldGenRegion;
import net.minecraft.world.gen.chunk.settings.TheEndGeneratorSettings;
import net.minecraft.world.gen.noise.PerlinNoise;
import net.minecraft.world.gen.noise.PerlinSimplexNoise;

public class TheEndChunkGenerator extends AbstractChunkGenerator<TheEndGeneratorSettings> {
    protected static final BlockState AIR = Blocks.AIR.defaultState();
    private final PerlinNoise maxLimitPerlinNoise;
    private final PerlinNoise minLimitPerlinNoise;
    private final PerlinNoise perlinNoise1;
    private final PerlinNoise scaleNoise;
    private final PerlinNoise depthNoise;
    private final PerlinSimplexNoise surfaceNoise;
    private final BlockPos spawnPoint;
    private final TheEndGeneratorSettings settings;
    private final BlockState defaultBlock;
    private final BlockState defaultLiquid;

    public TheEndChunkGenerator(WorldAccess worldAccess, BiomeSource biomeSource, TheEndGeneratorSettings theEndGeneratorSettings) {
        super(worldAccess, biomeSource);
        this.settings = theEndGeneratorSettings;
        this.defaultBlock = this.settings.getDefaultBlock();
        this.defaultLiquid = this.settings.getDefaultFluid();
        this.spawnPoint = theEndGeneratorSettings.getSpawnPoint();
        WorldGenRandom worldGenRandom = new WorldGenRandom(this.seed);
        this.maxLimitPerlinNoise = new PerlinNoise(worldGenRandom, 16);
        this.minLimitPerlinNoise = new PerlinNoise(worldGenRandom, 16);
        this.perlinNoise1 = new PerlinNoise(worldGenRandom, 8);
        this.scaleNoise = new PerlinNoise(worldGenRandom, 10);
        this.depthNoise = new PerlinNoise(worldGenRandom, 16);
        worldGenRandom.consumeCount(262);
        this.surfaceNoise = new PerlinSimplexNoise(new WorldGenRandom(this.seed), 4);
    }

    public void buildTerrain(int i, int j, ChunkAccess chunkAccess) {
        int k = 2;
        int l = 3;
        int m = 33;
        int n = 3;
        double[] ds = this.generateHeightMap(i * 2, 0, j * 2, 3, 33, 3);
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int o = 0; o < 2; o++) {
            for (int p = 0; p < 2; p++) {
                for (int q = 0; q < 32; q++) {
                    double d = 0.25;
                    double e = ds[((o + 0) * 3 + p + 0) * 33 + q + 0];
                    double f = ds[((o + 0) * 3 + p + 1) * 33 + q + 0];
                    double g = ds[((o + 1) * 3 + p + 0) * 33 + q + 0];
                    double h = ds[((o + 1) * 3 + p + 1) * 33 + q + 0];
                    double r = (ds[((o + 0) * 3 + p + 0) * 33 + q + 1] - e) * 0.25;
                    double s = (ds[((o + 0) * 3 + p + 1) * 33 + q + 1] - f) * 0.25;
                    double t = (ds[((o + 1) * 3 + p + 0) * 33 + q + 1] - g) * 0.25;
                    double u = (ds[((o + 1) * 3 + p + 1) * 33 + q + 1] - h) * 0.25;

                    for (int v = 0; v < 4; v++) {
                        double w = 0.125;
                        double x = e;
                        double y = f;
                        double z = (g - e) * 0.125;
                        double ab = (h - f) * 0.125;

                        for (int bb = 0; bb < 8; bb++) {
                            double cb = 0.125;
                            double db = x;
                            double eb = (y - x) * 0.125;

                            for (int fb = 0; fb < 8; fb++) {
                                BlockState blockState = AIR;
                                if (db > 0.0) {
                                    blockState = this.defaultBlock;
                                }

                                int gb = bb + o * 8;
                                int hb = v + q * 4;
                                int ib = fb + p * 8;
                                chunkAccess.setBlockState(mutable.set(gb, hb, ib), blockState, false);
                                db += eb;
                            }

                            x += z;
                            y += ab;
                        }

                        e += r;
                        f += s;
                        g += t;
                        h += u;
                    }
                }
            }
        }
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
        this.buildSurfaces(chunkAccess, biomes, worldGenRandom, 0);
        chunkAccess.addHeightMaps(HeightMap.Type.WORLD_SURFACE_WORLDGEN, HeightMap.Type.OCEAN_FLOOR_WORLDGEN);
        chunkAccess.setStatus(ChunkStatus.BASE);
    }

    private double[] generateHeightMap(int i, int j, int k, int l, int m, int n) {
        double[] ds = new double[l * m * n];
        double d = 684.412;
        double e = 684.412;
        d *= 2.0;
        double[] es = this.perlinNoise1.getRegion(i, j, k, l, m, n, d / 80.0, 4.277575000000001, d / 80.0);
        double[] fs = this.maxLimitPerlinNoise.getRegion(i, j, k, l, m, n, d, 684.412, d);
        double[] gs = this.minLimitPerlinNoise.getRegion(i, j, k, l, m, n, d, 684.412, d);
        int o = i / 2;
        int p = k / 2;
        int q = 0;

        for (int r = 0; r < l; r++) {
            for (int s = 0; s < n; s++) {
                float f = this.biomeSource.getHeight(o, p, r, s);

                for (int t = 0; t < m; t++) {
                    double g = fs[q] / 512.0;
                    double h = gs[q] / 512.0;
                    double u = (es[q] / 10.0 + 1.0) / 2.0;
                    double v;
                    if (u < 0.0) {
                        v = g;
                    } else if (u > 1.0) {
                        v = h;
                    } else {
                        v = g + (h - g) * u;
                    }

                    v -= 8.0;
                    v += f;
                    int y = 2;
                    if (t > m / 2 - y) {
                        double z = (t - (m / 2 - y)) / 64.0F;
                        z = MathHelper.clamp(z, 0.0, 1.0);
                        v = v * (1.0 - z) - 3000.0 * z;
                    }

                    int var36 = 8;
                    if (t < var36) {
                        double ab = (var36 - t) / (var36 - 1.0F);
                        v = v * (1.0 - ab) - 30.0 * ab;
                    }

                    ds[q] = v;
                    q++;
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
        return this.world.getBiome(blockPos).getSpawnEntries(mobCategory);
    }

    public BlockPos getSpawnPoint() {
        return this.spawnPoint;
    }

    @Override
    public int tickSpawners(World world, boolean bl, boolean bl2) {
        return 0;
    }

    public TheEndGeneratorSettings getSettings() {
        return this.settings;
    }

    @Override
    public double[] getSurfaceNoise(int i, int j) {
        double d = 0.03125;
        return this.surfaceNoise.getRegion(i << 4, j << 4, 16, 16, 0.0625, 0.0625, 1.0);
    }

    @Override
    public int getSpawnHeight() {
        return 50;
    }
}

