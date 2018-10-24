package net.minecraft.world.gen.chunk;

import java.util.BitSet;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.chunk.ProtoChunk;
import net.minecraft.world.gen.WorldGenRandom;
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

    @Override
    protected void generate(int i, int j, ChunkAccess chunkAccess) {
        BitSet bitSet = chunkAccess.getNoiseMask();
        int[] is = new int[256];
        double[] ds = this.generateHeightMap(i * 2, 0, j * 2);
        this.m_55976499(bitSet, is, ds, 2, 32, 4, 8);
        HeightMap heightMap = ((ProtoChunk)chunkAccess).addHeightMap(HeightMap.Type.OCEAN_FLOOR_WORLDGEN);
        HeightMap heightMap2 = ((ProtoChunk)chunkAccess).addHeightMap(HeightMap.Type.WORLD_SURFACE_WORLDGEN);

        for (int k = 0; k < 16; k++) {
            for (int l = 0; l < 16; l++) {
                int m = is[l + k * 16];
                heightMap.update(k, m, l, this.defaultBlock);
                heightMap2.update(k, m, l, this.defaultBlock);
            }
        }
    }

    @Override
    protected void m_77550574(ChunkAccess chunkAccess) {
        BitSet bitSet = chunkAccess.getNoiseMask();
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int i = 0; i < 16; i++) {
            for (int j = 0; j < 16; j++) {
                for (int k = 0; k < 256; k++) {
                    mutable.set(i, k, j);
                    if (bitSet.get(i | j << 4 | k << 8)) {
                        chunkAccess.setBlockState(mutable, this.defaultBlock, false);
                    }
                }
            }
        }
    }

    @Override
    public void m_64016995(ChunkAccess chunkAccess) {
        ChunkPos chunkPos = chunkAccess.getPos();
        int i = chunkPos.x;
        int j = chunkPos.z;
        this.m_77550574(chunkAccess);
        chunkAccess.removeNoiseMask();
        WorldGenRandom worldGenRandom = new WorldGenRandom();
        worldGenRandom.setBaseChunkSeed(i, j);
        this.buildSurfaces(chunkAccess, worldGenRandom, 0);
        this.placeBedrock(chunkAccess, worldGenRandom);
        chunkAccess.addHeightMaps(HeightMap.Type.WORLD_SURFACE_WORLDGEN, HeightMap.Type.OCEAN_FLOOR_WORLDGEN);
    }

    @Override
    protected void placeBedrock(ChunkAccess chunkAccess, Random random) {
    }

    private double[] generateHeightMap(int i, int j, int k) {
        double[] ds = new double[297];
        double d = 684.412;
        double e = 684.412;
        d *= 2.0;
        double[] es = this.perlinNoise1.getRegion(i, j, k, 3, 33, 3, d / 80.0, 4.277575000000001, d / 80.0);
        double[] fs = this.maxLimitPerlinNoise.getRegion(i, j, k, 3, 33, 3, d, 684.412, d);
        double[] gs = this.minLimitPerlinNoise.getRegion(i, j, k, 3, 33, 3, d, 684.412, d);
        int l = i / 2;
        int m = k / 2;
        int n = 0;

        for (int o = 0; o < 3; o++) {
            for (int p = 0; p < 3; p++) {
                float f = this.biomeSource.getHeight(l, m, o, p);

                for (int q = 0; q < 33; q++) {
                    double g = fs[n] / 512.0;
                    double h = gs[n] / 512.0;
                    double r = (es[n] / 10.0 + 1.0) / 2.0;
                    double s;
                    if (r < 0.0) {
                        s = g;
                    } else if (r > 1.0) {
                        s = h;
                    } else {
                        s = g + (h - g) * r;
                    }

                    s -= 8.0;
                    s += f;
                    int v = 2;
                    if (q > 16 - v) {
                        double w = (q - (16 - v)) / 64.0F;
                        w = MathHelper.clamp(w, 0.0, 1.0);
                        s = s * (1.0 - w) - 3000.0 * w;
                    }

                    int var33 = 8;
                    if (q < var33) {
                        double x = (var33 - q) / (var33 - 1.0F);
                        s = s * (1.0 - x) - 30.0 * x;
                    }

                    ds[n] = s;
                    n++;
                }
            }
        }

        return ds;
    }

    public BlockPos getSpawnPoint() {
        return this.spawnPoint;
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

