package net.minecraft.world.gen.chunk;

import java.util.List;
import java.util.Random;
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

    public TheEndChunkGenerator(World world, long l) {
        this.world = world;
        this.random = new Random(l);
        this.minLimitPerlinNoise = new PerlinNoise(this.random, 16);
        this.maxLimitPerlinNoise = new PerlinNoise(this.random, 16);
        this.perlinNoise1 = new PerlinNoise(this.random, 8);
        this.scaleNoise = new PerlinNoise(this.random, 10);
        this.depthNoise = new PerlinNoise(this.random, 16);
    }

    public void buildTerrain(int i, int j, BlockStateStorage blockStateStorage) {
        int k = 2;
        int l = k + 1;
        int m = 33;
        int n = k + 1;
        this.heightMap = this.generateHeightMap(this.heightMap, i * k, 0, j * k, l, m, n);

        for (int o = 0; o < k; o++) {
            for (int p = 0; p < k; p++) {
                for (int q = 0; q < 32; q++) {
                    double d = 0.25;
                    double e = this.heightMap[((o + 0) * n + p + 0) * m + q + 0];
                    double f = this.heightMap[((o + 0) * n + p + 1) * m + q + 0];
                    double g = this.heightMap[((o + 1) * n + p + 0) * m + q + 0];
                    double h = this.heightMap[((o + 1) * n + p + 1) * m + q + 0];
                    double r = (this.heightMap[((o + 0) * n + p + 0) * m + q + 1] - e) * d;
                    double s = (this.heightMap[((o + 0) * n + p + 1) * m + q + 1] - f) * d;
                    double t = (this.heightMap[((o + 1) * n + p + 0) * m + q + 1] - g) * d;
                    double u = (this.heightMap[((o + 1) * n + p + 1) * m + q + 1] - h) * d;

                    for (int v = 0; v < 4; v++) {
                        double w = 0.125;
                        double x = e;
                        double y = f;
                        double z = (g - e) * w;
                        double ab = (h - f) * w;

                        for (int bb = 0; bb < 8; bb++) {
                            double cb = 0.125;
                            double db = x;
                            double eb = (y - x) * cb;

                            for (int fb = 0; fb < 8; fb++) {
                                BlockState blockState = null;
                                if (db > 0.0) {
                                    blockState = Blocks.END_STONE.defaultState();
                                }

                                int gb = bb + o * 8;
                                int hb = v + q * 4;
                                int ib = fb + p * 8;
                                blockStateStorage.set(gb, hb, ib, blockState);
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

    public void buildSurfaces(BlockStateStorage blockStateStorage) {
        for (int i = 0; i < 16; i++) {
            for (int j = 0; j < 16; j++) {
                int k = 1;
                int l = -1;
                BlockState blockState = Blocks.END_STONE.defaultState();
                BlockState blockState2 = Blocks.END_STONE.defaultState();

                for (int m = 127; m >= 0; m--) {
                    BlockState blockState3 = blockStateStorage.get(i, m, j);
                    if (blockState3.getBlock().getMaterial() == Material.AIR) {
                        l = -1;
                    } else if (blockState3.getBlock() == Blocks.STONE) {
                        if (l == -1) {
                            if (k <= 0) {
                                blockState = Blocks.AIR.defaultState();
                                blockState2 = Blocks.END_STONE.defaultState();
                            }

                            l = k;
                            if (m >= 0) {
                                blockStateStorage.set(i, m, j, blockState);
                            } else {
                                blockStateStorage.set(i, m, j, blockState2);
                            }
                        } else if (l > 0) {
                            l--;
                            blockStateStorage.set(i, m, j, blockState2);
                        }
                    }
                }
            }
        }
    }

    @Override
    public WorldChunk getChunk(int i, int j) {
        this.random.setSeed(i * 341873128712L + j * 132897987541L);
        BlockStateStorage blockStateStorage = new BlockStateStorage();
        this.biomes = this.world.getBiomeSource().getBiomes(this.biomes, i * 16, j * 16, 16, 16);
        this.buildTerrain(i, j, blockStateStorage);
        this.buildSurfaces(blockStateStorage);
        WorldChunk worldChunk = new WorldChunk(this.world, blockStateStorage, i, j);
        byte[] bs = worldChunk.getBiomes();

        for (int k = 0; k < bs.length; k++) {
            bs[k] = (byte)this.biomes[k].id;
        }

        worldChunk.populateHeightMap();
        return worldChunk;
    }

    private double[] generateHeightMap(double[] ds, int i, int j, int k, int l, int m, int n) {
        if (ds == null) {
            ds = new double[l * m * n];
        }

        double d = 684.412;
        double e = 684.412;
        this.scaleNoiseBuffer = this.scaleNoise.getRegion(this.scaleNoiseBuffer, i, k, l, n, 1.121, 1.121, 0.5);
        this.depthNoiseBuffer = this.depthNoise.getRegion(this.depthNoiseBuffer, i, k, l, n, 200.0, 200.0, 0.5);
        d *= 2.0;
        this.perlinNoiseBuffer = this.perlinNoise1.getRegion(this.perlinNoiseBuffer, i, j, k, l, m, n, d / 80.0, e / 160.0, d / 80.0);
        this.minLimitPerlinNoiseBuffer = this.minLimitPerlinNoise.getRegion(this.minLimitPerlinNoiseBuffer, i, j, k, l, m, n, d, e, d);
        this.maxLimitPerlinNoiseBuffer = this.maxLimitPerlinNoise.getRegion(this.maxLimitPerlinNoiseBuffer, i, j, k, l, m, n, d, e, d);
        int o = 0;

        for (int p = 0; p < l; p++) {
            for (int q = 0; q < n; q++) {
                float f = (p + i) / 1.0F;
                float g = (q + k) / 1.0F;
                float h = 100.0F - MathHelper.sqrt(f * f + g * g) * 8.0F;
                if (h > 80.0F) {
                    h = 80.0F;
                }

                if (h < -100.0F) {
                    h = -100.0F;
                }

                for (int r = 0; r < m; r++) {
                    double s = 0.0;
                    double t = this.minLimitPerlinNoiseBuffer[o] / 512.0;
                    double u = this.maxLimitPerlinNoiseBuffer[o] / 512.0;
                    double v = (this.perlinNoiseBuffer[o] / 10.0 + 1.0) / 2.0;
                    if (v < 0.0) {
                        s = t;
                    } else if (v > 1.0) {
                        s = u;
                    } else {
                        s = t + (u - t) * v;
                    }

                    s -= 8.0;
                    s += h;
                    int w = 2;
                    if (r > m / 2 - w) {
                        double x = (r - (m / 2 - w)) / 64.0F;
                        x = MathHelper.clamp(x, 0.0, 1.0);
                        s = s * (1.0 - x) + -3000.0 * x;
                    }

                    int var34 = 8;
                    if (r < var34) {
                        double y = (var34 - r) / (var34 - 1.0F);
                        s = s * (1.0 - y) + -30.0 * y;
                    }

                    ds[o] = s;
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
        this.world.getBiome(blockPos.add(16, 0, 16)).decorate(this.world, this.world.random, blockPos);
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
        return "RandomLevelSource";
    }

    @Override
    public List<Biome.SpawnEntry> getSpawnEntries(MobCategory mobCategory, BlockPos blockPos) {
        return this.world.getBiome(blockPos).getSpawnEntries(mobCategory);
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
    }

    @Override
    public WorldChunk getChunk(BlockPos blockPos) {
        return this.getChunk(blockPos.getX() >> 4, blockPos.getZ() >> 4);
    }
}

