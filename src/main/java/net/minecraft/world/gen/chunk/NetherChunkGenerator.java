package net.minecraft.world.gen.chunk;

import java.util.BitSet;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.chunk.ProtoChunk;
import net.minecraft.world.gen.WorldGenRandom;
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
        worldGenRandom.consumeCount(6812);
        world.setSeaLevel(63);
    }

    @Override
    protected void generate(int i, int j, ChunkAccess chunkAccess) {
        BitSet bitSet = chunkAccess.getNoiseMask();
        int[] is = new int[256];
        double[] ds = this.generateHeightMap(i * 4, 0, j * 4);
        this.m_55976499(bitSet, is, ds, 4, 16, 8, 4);
        HeightMap heightMap = ((ProtoChunk)chunkAccess).addHeightMap(HeightMap.Type.OCEAN_FLOOR_WORLDGEN);
        HeightMap heightMap2 = ((ProtoChunk)chunkAccess).addHeightMap(HeightMap.Type.WORLD_SURFACE_WORLDGEN);
        int k = this.world.getSeaLevel() / 2 + 1;

        for (int l = 0; l < 16; l++) {
            for (int m = 0; m < 16; m++) {
                int n = is[m + l * 16];
                heightMap.update(l, n, m, this.defaultBlock);
                if (n < k) {
                    heightMap2.update(l, k, m, this.defaultLiquid);
                } else {
                    heightMap2.update(l, n, m, this.defaultBlock);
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
    protected void m_77550574(ChunkAccess chunkAccess) {
        BitSet bitSet = chunkAccess.getNoiseMask();
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int i = 0; i < 16; i++) {
            for (int j = 0; j < 16; j++) {
                for (int k = 0; k < 256; k++) {
                    mutable.set(i, k, j);
                    if (bitSet.get(i | j << 4 | k << 8)) {
                        chunkAccess.setBlockState(mutable, this.defaultBlock, false);
                    } else if (k < this.world.getSeaLevel() / 2 + 1) {
                        chunkAccess.setBlockState(mutable, this.defaultLiquid, false);
                    }
                }
            }
        }
    }

    private double[] generateHeightMap(int i, int j, int k) {
        double[] ds = new double[425];
        double d = 684.412;
        double e = 2053.236;
        double[] es = this.perlinNoise1.getRegion(i, j, k, 5, 17, 5, 8.555150000000001, 34.2206, 8.555150000000001);
        double[] fs = this.maxLimitPerlinNoise.getRegion(i, j, k, 5, 17, 5, 684.412, 2053.236, 684.412);
        double[] gs = this.minLimitPerlinNoise.getRegion(i, j, k, 5, 17, 5, 684.412, 2053.236, 684.412);
        double[] hs = new double[17];

        for (int l = 0; l < 17; l++) {
            hs[l] = Math.cos(l * Math.PI * 6.0 / 17.0) * 2.0;
            double f = l;
            if (l > 8) {
                f = 16 - l;
            }

            if (f < 4.0) {
                f = 4.0 - f;
                hs[l] -= f * f * f * 10.0;
            }
        }

        int m = 0;

        for (int n = 0; n < 5; n++) {
            for (int o = 0; o < 5; o++) {
                double g = 0.0;

                for (int p = 0; p < 17; p++) {
                    double h = hs[p];
                    double q = fs[m] / 512.0;
                    double r = gs[m] / 512.0;
                    double s = (es[m] / 10.0 + 1.0) / 2.0;
                    double t;
                    if (s < 0.0) {
                        t = q;
                    } else if (s > 1.0) {
                        t = r;
                    } else {
                        t = q + (r - q) * s;
                    }

                    t -= h;
                    if (p > 13) {
                        double w = (p - 13) / 3.0F;
                        t = t * (1.0 - w) - 10.0 * w;
                    }

                    if (p < 0.0) {
                        double x = (0.0 - p) / 4.0;
                        x = MathHelper.clamp(x, 0.0, 1.0);
                        t = t * (1.0 - x) - 10.0 * x;
                    }

                    ds[m] = t;
                    m++;
                }
            }
        }

        return ds;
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

        return super.getSpawnEntries(mobCategory, blockPos);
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

