package net.minecraft.world.gen.chunk;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.ChorusFlowerBlock;
import net.minecraft.block.FallingBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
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
import net.minecraft.world.gen.feature.EndIslandFeature;
import net.minecraft.world.gen.noise.PerlinNoise;
import net.minecraft.world.gen.noise.SimplexNoise;
import net.minecraft.world.gen.structure.EndCityStructure;

public class TheEndChunkGenerator implements ChunkSource {
    private Random random;
    private PerlinNoise minLimitPerlinNoise;
    private PerlinNoise maxLimitPerlinNoise;
    private PerlinNoise perlinNoise1;
    public PerlinNoise scaleNoise;
    public PerlinNoise depthNoise;
    private World world;
    private EndCityStructure endCity = new EndCityStructure(this);
    private SimplexNoise islandNoise;
    private double[] heightMap;
    private Biome[] biomes;
    double[] perlinNoiseBuffer;
    double[] minLimitPerlinNoiseBuffer;
    double[] maxLimitPerlinNoiseBuffer;
    private EndIslandFeature endIsland = new EndIslandFeature();

    public TheEndChunkGenerator(World world, long l) {
        this.world = world;
        this.random = new Random(l);
        this.minLimitPerlinNoise = new PerlinNoise(this.random, 16);
        this.maxLimitPerlinNoise = new PerlinNoise(this.random, 16);
        this.perlinNoise1 = new PerlinNoise(this.random, 8);
        this.scaleNoise = new PerlinNoise(this.random, 10);
        this.depthNoise = new PerlinNoise(this.random, 16);
        this.islandNoise = new SimplexNoise(this.random);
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
        this.endCity.place(this, this.world, i, j, blockStateStorage);
        WorldChunk worldChunk = new WorldChunk(this.world, blockStateStorage, i, j);
        byte[] bs = worldChunk.getBiomes();

        for (int k = 0; k < bs.length; k++) {
            bs[k] = (byte)this.biomes[k].id;
        }

        worldChunk.populateHeightMap();
        return worldChunk;
    }

    private float getIslandNoise(int i, int j, int k, int l) {
        float f = i * 2 + k;
        float g = j * 2 + l;
        float h = 100.0F - MathHelper.sqrt(f * f + g * g) * 8.0F;
        if (h > 80.0F) {
            h = 80.0F;
        }

        if (h < -100.0F) {
            h = -100.0F;
        }

        for (int m = -12; m <= 12; m++) {
            for (int n = -12; n <= 12; n++) {
                int o = i + m;
                int p = j + n;
                if (o * o + p * p > 4096 && this.islandNoise.getValue(o, p) < -0.9F) {
                    float q = (MathHelper.abs(o) * 3439 + MathHelper.abs(p) * 147) % 13 + 9;
                    f = k - m * 2;
                    g = l - n * 2;
                    float r = 100.0F - MathHelper.sqrt(f * f + g * g) * q;
                    if (r > 80.0F) {
                        r = 80.0F;
                    }

                    if (r < -100.0F) {
                        r = -100.0F;
                    }

                    if (r > h) {
                        h = r;
                    }
                }
            }
        }

        return h;
    }

    public boolean isIsland(int i, int j) {
        return i * i + j * j > 4096 && this.getIslandNoise(i, j, 1, 1) >= 0.0F;
    }

    private double[] generateHeightMap(double[] ds, int i, int j, int k, int l, int m, int n) {
        if (ds == null) {
            ds = new double[l * m * n];
        }

        double d = 684.412;
        double e = 684.412;
        d *= 2.0;
        this.perlinNoiseBuffer = this.perlinNoise1.getRegion(this.perlinNoiseBuffer, i, j, k, l, m, n, d / 80.0, e / 160.0, d / 80.0);
        this.minLimitPerlinNoiseBuffer = this.minLimitPerlinNoise.getRegion(this.minLimitPerlinNoiseBuffer, i, j, k, l, m, n, d, e, d);
        this.maxLimitPerlinNoiseBuffer = this.maxLimitPerlinNoise.getRegion(this.maxLimitPerlinNoiseBuffer, i, j, k, l, m, n, d, e, d);
        int o = i / 2;
        int p = k / 2;
        int q = 0;

        for (int r = 0; r < l; r++) {
            for (int s = 0; s < n; s++) {
                float f = this.getIslandNoise(o, p, r, s);

                for (int t = 0; t < m; t++) {
                    double g = 0.0;
                    double h = this.minLimitPerlinNoiseBuffer[q] / 512.0;
                    double u = this.maxLimitPerlinNoiseBuffer[q] / 512.0;
                    double v = (this.perlinNoiseBuffer[q] / 10.0 + 1.0) / 2.0;
                    if (v < 0.0) {
                        g = h;
                    } else if (v > 1.0) {
                        g = u;
                    } else {
                        g = h + (u - h) * v;
                    }

                    g -= 8.0;
                    g += f;
                    int w = 2;
                    if (t > m / 2 - w) {
                        double x = (t - (m / 2 - w)) / 64.0F;
                        x = MathHelper.clamp(x, 0.0, 1.0);
                        g = g * (1.0 - x) + -3000.0 * x;
                    }

                    int var34 = 8;
                    if (t < var34) {
                        double y = (var34 - t) / (var34 - 1.0F);
                        g = g * (1.0 - y) + -30.0 * y;
                    }

                    ds[q] = g;
                    q++;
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
        this.endCity.place(this.world, this.random, new ChunkPos(i, j));
        this.world.getBiome(blockPos.add(16, 0, 16)).decorate(this.world, this.world.random, blockPos);
        if (i * i + j * j > 4096) {
            float f = this.getIslandNoise(i, j, 1, 1);
            if (f < -20.0F && this.random.nextInt(14) == 0) {
                this.endIsland
                    .place(this.world, this.random, blockPos.add(this.random.nextInt(16) + 8, 55 + this.random.nextInt(16), this.random.nextInt(16) + 8));
                if (this.random.nextInt(4) == 0) {
                    this.endIsland
                        .place(this.world, this.random, blockPos.add(this.random.nextInt(16) + 8, 55 + this.random.nextInt(16), this.random.nextInt(16) + 8));
                }
            }

            int k = this.random.nextInt(5);

            for (int l = 0; l < k; l++) {
                int m = this.random.nextInt(16) + 8;
                int n = this.random.nextInt(16) + 8;
                int o = this.world.getHeight(blockPos.add(m, 0, n)).getY();
                if (o > 0) {
                    int p = o - 1;
                    if (this.world.isAir(blockPos.add(m, p + 1, n)) && this.world.getBlockState(blockPos.add(m, p, n)).getBlock() == Blocks.END_STONE) {
                        ChorusFlowerBlock.generate(this.world, blockPos.add(m, p + 1, n), this.random, 8);
                    }
                }
            }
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

