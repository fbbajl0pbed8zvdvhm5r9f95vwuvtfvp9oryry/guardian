package net.minecraft.world.gen.chunk;

import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.Blocks;
import net.minecraft.block.ChorusFlowerBlock;
import net.minecraft.block.FallingBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.EndGatewayBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.BlockStateStorage;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.gen.feature.EndGatewayFeature;
import net.minecraft.world.gen.feature.EndIslandFeature;
import net.minecraft.world.gen.noise.PerlinNoise;
import net.minecraft.world.gen.noise.SimplexNoise;
import net.minecraft.world.gen.structure.EndCityStructure;

public class TheEndChunkGenerator implements ChunkGenerator {
    private final Random random;
    protected static final BlockState END_STONE = Blocks.END_STONE.defaultState();
    protected static final BlockState AIR = Blocks.AIR.defaultState();
    private final PerlinNoise minLimitPerlinNoise;
    private final PerlinNoise maxLimitPerlinNoise;
    private final PerlinNoise perlinNoise1;
    public PerlinNoise scaleNoise;
    public PerlinNoise depthNoise;
    private final World world;
    private final boolean placeStructures;
    private final BlockPos spawnPoint;
    private final EndCityStructure endCity = new EndCityStructure(this);
    private final SimplexNoise islandNoise;
    private double[] heightMap;
    private Biome[] biomes;
    double[] perlinNoiseBuffer;
    double[] minLimitPerlinNoiseBuffer;
    double[] maxLimitPerlinNoiseBuffer;
    private final EndIslandFeature endIsland = new EndIslandFeature();

    public TheEndChunkGenerator(World world, boolean bl, long l, BlockPos blockPos) {
        this.world = world;
        this.placeStructures = bl;
        this.spawnPoint = blockPos;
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
        int l = 3;
        int m = 33;
        int n = 3;
        this.heightMap = this.generateHeightMap(this.heightMap, i * 2, 0, j * 2, 3, 33, 3);

        for (int o = 0; o < 2; o++) {
            for (int p = 0; p < 2; p++) {
                for (int q = 0; q < 32; q++) {
                    double d = 0.25;
                    double e = this.heightMap[((o + 0) * 3 + p + 0) * 33 + q + 0];
                    double f = this.heightMap[((o + 0) * 3 + p + 1) * 33 + q + 0];
                    double g = this.heightMap[((o + 1) * 3 + p + 0) * 33 + q + 0];
                    double h = this.heightMap[((o + 1) * 3 + p + 1) * 33 + q + 0];
                    double r = (this.heightMap[((o + 0) * 3 + p + 0) * 33 + q + 1] - e) * 0.25;
                    double s = (this.heightMap[((o + 0) * 3 + p + 1) * 33 + q + 1] - f) * 0.25;
                    double t = (this.heightMap[((o + 1) * 3 + p + 0) * 33 + q + 1] - g) * 0.25;
                    double u = (this.heightMap[((o + 1) * 3 + p + 1) * 33 + q + 1] - h) * 0.25;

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
                                    blockState = END_STONE;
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
                BlockState blockState = END_STONE;
                BlockState blockState2 = END_STONE;

                for (int m = 127; m >= 0; m--) {
                    BlockState blockState3 = blockStateStorage.get(i, m, j);
                    if (blockState3.getMaterial() == Material.AIR) {
                        l = -1;
                    } else if (blockState3.getBlock() == Blocks.STONE) {
                        if (l == -1) {
                            l = 1;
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
    public WorldChunk generateChunk(int i, int j) {
        this.random.setSeed(i * 341873128712L + j * 132897987541L);
        BlockStateStorage blockStateStorage = new BlockStateStorage();
        this.biomes = this.world.getBiomeSource().getBiomes(this.biomes, i * 16, j * 16, 16, 16);
        this.buildTerrain(i, j, blockStateStorage);
        this.buildSurfaces(blockStateStorage);
        if (this.placeStructures) {
            this.endCity.place(this.world, i, j, blockStateStorage);
        }

        WorldChunk worldChunk = new WorldChunk(this.world, blockStateStorage, i, j);
        byte[] bs = worldChunk.getBiomes();

        for (int k = 0; k < bs.length; k++) {
            bs[k] = (byte)Biome.getId(this.biomes[k]);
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
                long o = i + m;
                long p = j + n;
                if (o * o + p * p > 4096L && this.islandNoise.getValue(o, p) < -0.9F) {
                    float q = (MathHelper.abs((float)o) * 3439.0F + MathHelper.abs((float)p) * 147.0F) % 13.0F + 9.0F;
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
        return (long)i * i + (long)j * j > 4096L && this.getIslandNoise(i, j, 1, 1) >= 0.0F;
    }

    private double[] generateHeightMap(double[] ds, int i, int j, int k, int l, int m, int n) {
        if (ds == null) {
            ds = new double[l * m * n];
        }

        double d = 684.412;
        double e = 684.412;
        d *= 2.0;
        this.perlinNoiseBuffer = this.perlinNoise1.getRegion(this.perlinNoiseBuffer, i, j, k, l, m, n, d / 80.0, 4.277575000000001, d / 80.0);
        this.minLimitPerlinNoiseBuffer = this.minLimitPerlinNoise.getRegion(this.minLimitPerlinNoiseBuffer, i, j, k, l, m, n, d, 684.412, d);
        this.maxLimitPerlinNoiseBuffer = this.maxLimitPerlinNoise.getRegion(this.maxLimitPerlinNoiseBuffer, i, j, k, l, m, n, d, 684.412, d);
        int o = i / 2;
        int p = k / 2;
        int q = 0;

        for (int r = 0; r < l; r++) {
            for (int s = 0; s < n; s++) {
                float f = this.getIslandNoise(o, p, r, s);

                for (int t = 0; t < m; t++) {
                    double g = this.minLimitPerlinNoiseBuffer[q] / 512.0;
                    double h = this.maxLimitPerlinNoiseBuffer[q] / 512.0;
                    double u = (this.perlinNoiseBuffer[q] / 10.0 + 1.0) / 2.0;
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
                        v = v * (1.0 - z) + -3000.0 * z;
                    }

                    int var33 = 8;
                    if (t < var33) {
                        double ab = (var33 - t) / (var33 - 1.0F);
                        v = v * (1.0 - ab) + -30.0 * ab;
                    }

                    ds[q] = v;
                    q++;
                }
            }
        }

        return ds;
    }

    @Override
    public void populateChunk(int i, int j) {
        FallingBlock.fallImmediately = true;
        BlockPos blockPos = new BlockPos(i * 16, 0, j * 16);
        if (this.placeStructures) {
            this.endCity.place(this.world, this.random, new ChunkPos(i, j));
        }

        this.world.getBiome(blockPos.add(16, 0, 16)).decorate(this.world, this.world.random, blockPos);
        long l = (long)i * i + (long)j * j;
        if (l > 4096L) {
            float f = this.getIslandNoise(i, j, 1, 1);
            if (f < -20.0F && this.random.nextInt(14) == 0) {
                this.endIsland
                    .place(this.world, this.random, blockPos.add(this.random.nextInt(16) + 8, 55 + this.random.nextInt(16), this.random.nextInt(16) + 8));
                if (this.random.nextInt(4) == 0) {
                    this.endIsland
                        .place(this.world, this.random, blockPos.add(this.random.nextInt(16) + 8, 55 + this.random.nextInt(16), this.random.nextInt(16) + 8));
                }
            }

            if (this.getIslandNoise(i, j, 1, 1) > 40.0F) {
                int k = this.random.nextInt(5);

                for (int m = 0; m < k; m++) {
                    int n = this.random.nextInt(16) + 8;
                    int o = this.random.nextInt(16) + 8;
                    int p = this.world.getHeight(blockPos.add(n, 0, o)).getY();
                    if (p > 0) {
                        int q = p - 1;
                        if (this.world.isAir(blockPos.add(n, q + 1, o)) && this.world.getBlockState(blockPos.add(n, q, o)).getBlock() == Blocks.END_STONE) {
                            ChorusFlowerBlock.generate(this.world, blockPos.add(n, q + 1, o), this.random, 8);
                        }
                    }
                }

                if (this.random.nextInt(700) == 0) {
                    int r = this.random.nextInt(16) + 8;
                    int s = this.random.nextInt(16) + 8;
                    int t = this.world.getHeight(blockPos.add(r, 0, s)).getY();
                    if (t > 0) {
                        int u = t + 3 + this.random.nextInt(7);
                        BlockPos blockPos2 = blockPos.add(r, u, s);
                        new EndGatewayFeature().place(this.world, this.random, blockPos2);
                        BlockEntity blockEntity = this.world.getBlockEntity(blockPos2);
                        if (blockEntity instanceof EndGatewayBlockEntity) {
                            EndGatewayBlockEntity endGatewayBlockEntity = (EndGatewayBlockEntity)blockEntity;
                            endGatewayBlockEntity.setExitPos(this.spawnPoint);
                        }
                    }
                }
            }
        }

        FallingBlock.fallImmediately = false;
    }

    @Override
    public boolean populateChunkAfterTerrain(WorldChunk worldChunk, int i, int j) {
        return false;
    }

    @Override
    public List<Biome.SpawnEntry> getSpawnEntries(MobCategory mobCategory, BlockPos blockPos) {
        return this.world.getBiome(blockPos).getSpawnEntries(mobCategory);
    }

    @Nullable
    @Override
    public BlockPos findNearestStructure(World world, String string, BlockPos blockPos, boolean bl) {
        return "EndCity".equals(string) && this.endCity != null ? this.endCity.findNearestPosition(world, blockPos, bl) : null;
    }

    @Override
    public boolean isInsideStructure(World world, String string, BlockPos blockPos) {
        return "EndCity".equals(string) && this.endCity != null ? this.endCity.isInside(blockPos) : false;
    }

    @Override
    public void placeStructures(WorldChunk worldChunk, int i, int j) {
    }
}

