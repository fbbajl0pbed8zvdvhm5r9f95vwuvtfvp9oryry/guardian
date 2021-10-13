package net.minecraft.world.gen.surfacebuilder;

import java.util.Arrays;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.Material;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.noise.DoublePerlinNoiseSampler;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.registry.RegistryKey;
import net.minecraft.world.Heightmap;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeKeys;
import net.minecraft.world.biome.source.BiomeAccess;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.HeightContext;
import net.minecraft.world.gen.NoiseColumnSampler;
import net.minecraft.world.gen.carver.CarverContext;
import net.minecraft.world.gen.chunk.BlockColumn;
import net.minecraft.world.gen.chunk.ChunkNoiseSampler;
import net.minecraft.world.gen.random.AbstractRandom;
import net.minecraft.world.gen.random.ChunkRandom;
import net.minecraft.world.gen.random.RandomDeriver;

public class SurfaceBuilder {
    private static final DoublePerlinNoiseSampler.NoiseParameters TERRACOTTA_BANDS_OFFSET_NOISE_PARAMETERS = new DoublePerlinNoiseSampler.NoiseParameters(
        -9, 1.0
    );
    private static final DoublePerlinNoiseSampler.NoiseParameters SURFACE_NOISE_PARAMETERS = new DoublePerlinNoiseSampler.NoiseParameters(
        -7, 1.0, 1.0, 1.0, 1.0
    );
    private static final DoublePerlinNoiseSampler.NoiseParameters ICEBERG_AND_BADLANDS_PILLAR_NOISE_PARAMETERS = new DoublePerlinNoiseSampler.NoiseParameters(
        -3, 1.0, 1.0, 1.0, 1.0
    );
    private static final DoublePerlinNoiseSampler.NoiseParameters ICEBERG_AND_BADLANDS_PILLAR_ROOF_NOISE_PARAMETERS = new DoublePerlinNoiseSampler.NoiseParameters(
        0, 1.0
    );
    private static final int field_35273 = 8;
    private static final int field_35274 = 15;
    private static final BlockState WHITE_TERRACOTTA = Blocks.WHITE_TERRACOTTA.getDefaultState();
    private static final BlockState ORANGE_TERRACOTTA = Blocks.ORANGE_TERRACOTTA.getDefaultState();
    private static final BlockState TERRACOTTA = Blocks.TERRACOTTA.getDefaultState();
    private static final BlockState YELLOW_TERRACOTTA = Blocks.YELLOW_TERRACOTTA.getDefaultState();
    private static final BlockState BROWN_TERRACOTTA = Blocks.BROWN_TERRACOTTA.getDefaultState();
    private static final BlockState RED_TERRACOTTA = Blocks.RED_TERRACOTTA.getDefaultState();
    private static final BlockState LIGHT_GRAY_TERRACOTTA = Blocks.LIGHT_GRAY_TERRACOTTA.getDefaultState();
    private static final BlockState PACKED_ICE = Blocks.PACKED_ICE.getDefaultState();
    private static final BlockState SNOW_BLOCK = Blocks.SNOW_BLOCK.getDefaultState();
    private final NoiseColumnSampler noiseColumnSampler;
    private final BlockState defaultBlock;
    private final int seaLevel;
    private final BlockState[] terracottaBands;
    private final DoublePerlinNoiseSampler terracottaBandsOffsetNoise;
    private final DoublePerlinNoiseSampler icebergAndBadlandsPillarNoise;
    private final DoublePerlinNoiseSampler icebergAndBadlandsPillarRoofNoise;
    private final Map<String, DoublePerlinNoiseSampler> noiseSamplers = new ConcurrentHashMap<>();
    private final RandomDeriver randomDeriver;
    private final DoublePerlinNoiseSampler surfaceNoise;

    public SurfaceBuilder(NoiseColumnSampler noiseColumnSampler, BlockState defaultBlock, int seaLevel, long seed, ChunkRandom.RandomProvider randomProvider) {
        this.noiseColumnSampler = noiseColumnSampler;
        this.defaultBlock = defaultBlock;
        this.seaLevel = seaLevel;
        this.randomDeriver = randomProvider.create(seed).createBlockPosRandomDeriver();
        this.terracottaBandsOffsetNoise = DoublePerlinNoiseSampler.create(
            this.randomDeriver.createRandom("clay_bands_offset"), TERRACOTTA_BANDS_OFFSET_NOISE_PARAMETERS
        );
        this.terracottaBands = createTerracottaBands(this.randomDeriver.createRandom("clay_bands"));
        this.surfaceNoise = DoublePerlinNoiseSampler.create(this.randomDeriver.createRandom("surface"), SURFACE_NOISE_PARAMETERS);
        this.icebergAndBadlandsPillarNoise = DoublePerlinNoiseSampler.create(
            this.randomDeriver.createRandom("iceberg_and_badlands_pillar"), ICEBERG_AND_BADLANDS_PILLAR_NOISE_PARAMETERS
        );
        this.icebergAndBadlandsPillarRoofNoise = DoublePerlinNoiseSampler.create(
            this.randomDeriver.createRandom("iceberg_and_badlands_pillar_roof"), ICEBERG_AND_BADLANDS_PILLAR_ROOF_NOISE_PARAMETERS
        );
    }

    protected DoublePerlinNoiseSampler getNoiseSampler(String name, DoublePerlinNoiseSampler.NoiseParameters noiseParameters) {
        return this.noiseSamplers
            .computeIfAbsent(name, namex -> DoublePerlinNoiseSampler.create(this.randomDeriver.createRandom(new Identifier(namex)), noiseParameters));
    }

    public void buildSurface(
        BiomeAccess biomeAccess,
        Registry<Biome> biomeRegistry,
        boolean useLegacyRandom,
        HeightContext context,
        final Chunk chunk,
        ChunkNoiseSampler chunkNoiseSampler,
        MaterialRules.MaterialRule surfaceRule
    ) {
        final BlockPos.Mutable mutable = new BlockPos.Mutable();
        final ChunkPos chunkPos = chunk.getPos();
        int i = chunkPos.getStartX();
        int j = chunkPos.getStartZ();
        BlockColumn blockColumn = new BlockColumn() {
            @Override
            public BlockState getState(int y) {
                return chunk.getBlockState(mutable.setY(y));
            }

            @Override
            public void setState(int y, BlockState state) {
                chunk.setBlockState(mutable.setY(y), state, false);
            }

            @Override
            public String toString() {
                return "ChunkBlockColumn " + chunkPos;
            }
        };
        MaterialRules.MaterialRuleContext materialRuleContext = new MaterialRules.MaterialRuleContext(this, context);
        MaterialRules.BlockStateRule blockStateRule = surfaceRule.apply(materialRuleContext);
        BlockPos.Mutable mutable2 = new BlockPos.Mutable();

        for (int k = 0; k < 16; k++) {
            for (int l = 0; l < 16; l++) {
                int m = i + k;
                int n = j + l;
                int o = chunk.sampleHeightmap(Heightmap.Type.WORLD_SURFACE_WG, k, l) + 1;
                AbstractRandom abstractRandom = this.randomDeriver.createRandom(m, 0, n);
                double d = this.surfaceNoise.sample(m, 0.0, n);
                mutable.setX(m).setZ(n);
                int p = this.noiseColumnSampler.method_38383(m, n, chunkNoiseSampler.getInterpolatedTerrainNoisePoint(m, n));
                int q = p - 8;
                Biome biome = biomeAccess.getBiome(mutable2.set(m, useLegacyRandom ? 0 : o, n));
                RegistryKey<Biome> registryKey = biomeRegistry.getKey(biome).orElseThrow(() -> new IllegalStateException("Unregistered biome: " + biome));
                if (registryKey == BiomeKeys.ERODED_BADLANDS) {
                    this.method_39102(q, d, blockColumn, m, n, o);
                }

                int r = chunk.sampleHeightmap(Heightmap.Type.WORLD_SURFACE_WG, k, l) + 1;
                int s = (int)(d * 2.75 + 3.0 + abstractRandom.nextDouble() * 0.25);
                int v;
                int w;
                if (registryKey != BiomeKeys.BASALT_DELTAS
                    && registryKey != BiomeKeys.SOUL_SAND_VALLEY
                    && registryKey != BiomeKeys.WARPED_FOREST
                    && registryKey != BiomeKeys.CRIMSON_FOREST
                    && registryKey != BiomeKeys.NETHER_WASTES) {
                    v = r;
                    w = q;
                } else {
                    v = 127;
                    w = 0;
                }

                int x = registryKey != BiomeKeys.WOODED_BADLANDS && registryKey != BiomeKeys.BADLANDS ? Integer.MAX_VALUE : 15;
                materialRuleContext.initWorldDependentPredicates(chunk, m, n, s);
                int y = 0;
                int z = 0;
                int ab = Integer.MIN_VALUE;
                int bb = Integer.MAX_VALUE;

                for (int cb = v; cb >= w && z < x; cb--) {
                    BlockState blockState = blockColumn.getState(cb);
                    if (blockState.isAir()) {
                        y = 0;
                        ab = Integer.MIN_VALUE;
                    } else if (!blockState.isOf(this.defaultBlock.getBlock())) {
                        if (ab == Integer.MIN_VALUE) {
                            ab = cb + 1;
                        }
                    } else {
                        if (materialRuleContext.needsCeilingStoneDepth() && bb >= cb) {
                            bb = Integer.MIN_VALUE;

                            for (int db = cb - 1; db >= w; db--) {
                                BlockState blockState2 = blockColumn.getState(db);
                                if (!blockState2.isOf(this.defaultBlock.getBlock())) {
                                    bb = db + 1;
                                    break;
                                }
                            }
                        }

                        y++;
                        z++;
                        int eb = cb - bb + 1;
                        Biome biome2 = biomeAccess.getBiome(mutable2.set(m, cb, n));
                        RegistryKey<Biome> registryKey2 = biomeRegistry.getKey(biome2)
                            .orElseThrow(() -> new IllegalStateException("Unregistered biome: " + biome));
                        materialRuleContext.initContextDependentPredicates(registryKey2, biome2, s, y, eb, ab, m, cb, n);
                        BlockState blockState3 = blockStateRule.tryApply(m, cb, n);
                        if (blockState3 != null) {
                            blockColumn.setState(cb, this.getBlockStateToPlace(blockColumn, cb, blockState3, ab));
                        }
                    }
                }

                if (registryKey == BiomeKeys.FROZEN_OCEAN || registryKey == BiomeKeys.DEEP_FROZEN_OCEAN) {
                    this.method_39104(q, biome, d, blockColumn, mutable2, m, n, o);
                }
            }
        }
    }

    @Deprecated
    public Optional<BlockState> method_39110(
        MaterialRules.MaterialRule rule, CarverContext context, Biome biome, RegistryKey<Biome> biomeKey, Chunk chunk, BlockPos pos, boolean bl
    ) {
        MaterialRules.MaterialRuleContext materialRuleContext = new MaterialRules.MaterialRuleContext(this, context);
        MaterialRules.BlockStateRule blockStateRule = rule.apply(materialRuleContext);
        AbstractRandom abstractRandom = this.randomDeriver.createRandom(pos.getX(), 0, pos.getZ());
        double d = this.surfaceNoise.sample(pos.getX(), 0.0, pos.getZ());
        int i = (int)(d * 2.75 + 3.0 + abstractRandom.nextDouble() * 0.25);
        materialRuleContext.initWorldDependentPredicates(chunk, pos.getX(), pos.getZ(), i);
        materialRuleContext.initContextDependentPredicates(
            biomeKey, biome, i, 1, 1, bl ? pos.getY() + 1 : Integer.MIN_VALUE, pos.getX(), pos.getY(), pos.getZ()
        );
        BlockState blockState = blockStateRule.tryApply(pos.getX(), pos.getY(), pos.getZ());
        return Optional.ofNullable(blockState);
    }

    private void method_39102(int i, double d, BlockColumn chunk, int x, int z, int j) {
        double e = Math.min(Math.abs(d * 8.25), this.icebergAndBadlandsPillarNoise.sample(x * 0.25, 0.0, z * 0.25) * 15.0);
        if (!(e <= 0.0)) {
            double f = 0.001953125;
            double g = Math.abs(this.icebergAndBadlandsPillarRoofNoise.sample(x * 0.001953125, 0.0, z * 0.001953125));
            double h = 64.0 + Math.min(e * e * 2.5, Math.ceil(g * 50.0) + 14.0);
            int k = Math.max(j, (int)h + 1);

            for (int l = k; l >= i; l--) {
                BlockState blockState = chunk.getState(l);
                if (blockState.isOf(this.defaultBlock.getBlock())) {
                    break;
                }

                if (blockState.isOf(Blocks.WATER)) {
                    return;
                }
            }

            for (int m = k; m >= i; m--) {
                if (chunk.getState(m).isAir() && m < (int)h) {
                    chunk.setState(m, this.defaultBlock);
                }
            }
        }
    }

    private void method_39104(int i, Biome biome, double d, BlockColumn chunk, BlockPos.Mutable mutablePos, int x, int z, int surfaceY) {
        float f = biome.getTemperature(mutablePos.set(x, 63, z));
        double e = Math.min(Math.abs(d * 8.25), this.icebergAndBadlandsPillarNoise.sample(x * 0.1, 0.0, z * 0.1) * 15.0);
        if (!(e <= 1.8)) {
            double g = 0.09765625;
            double h = Math.abs(this.icebergAndBadlandsPillarRoofNoise.sample(x * 0.09765625, 0.0, z * 0.09765625));
            double j = Math.min(e * e * 1.2, Math.ceil(h * 40.0) + 14.0);
            if (f > 0.1F) {
                j -= 2.0;
            }

            double k;
            if (j > 2.0) {
                j += this.seaLevel;
                k = this.seaLevel - j - 7.0;
            } else {
                j = 0.0;
                k = 0.0;
            }

            double m = j;
            AbstractRandom abstractRandom = this.randomDeriver.createRandom(x, 0, z);
            int n = 2 + abstractRandom.nextInt(4);
            int o = this.seaLevel + 18 + abstractRandom.nextInt(10);
            int p = 0;

            for (int q = Math.max(surfaceY, (int)m + 1); q >= i; q--) {
                if (chunk.getState(q).isAir() && q < (int)m && abstractRandom.nextDouble() > 0.01
                    || chunk.getState(q).getMaterial() == Material.WATER && q > (int)k && q < this.seaLevel && k != 0.0 && abstractRandom.nextDouble() > 0.15) {
                    if (p <= n && q > o) {
                        chunk.setState(q, SNOW_BLOCK);
                        p++;
                    } else {
                        chunk.setState(q, PACKED_ICE);
                    }
                }
            }
        }
    }

    private BlockState getBlockStateToPlace(BlockColumn chunk, int y, BlockState state, double waterHeight) {
        if (y <= waterHeight && state.isOf(Blocks.GRASS_BLOCK)) {
            return Blocks.DIRT.getDefaultState();
        } else if (chunk.getState(y - 1).isOf(this.defaultBlock.getBlock())) {
            return state;
        } else if (state.isOf(Blocks.SAND)) {
            return Blocks.SANDSTONE.getDefaultState();
        } else if (state.isOf(Blocks.RED_SAND)) {
            return Blocks.RED_SANDSTONE.getDefaultState();
        } else {
            return state.isOf(Blocks.GRAVEL) ? Blocks.STONE.getDefaultState() : state;
        }
    }

    private static BlockState[] createTerracottaBands(AbstractRandom random) {
        BlockState[] blockStates = new BlockState[64];
        Arrays.fill(blockStates, TERRACOTTA);

        for (int i = 0; i < blockStates.length; i++) {
            i += random.nextInt(5) + 1;
            if (i < blockStates.length) {
                blockStates[i] = ORANGE_TERRACOTTA;
            }
        }

        addTerracottaBands(random, blockStates, 1, YELLOW_TERRACOTTA);
        addTerracottaBands(random, blockStates, 2, BROWN_TERRACOTTA);
        addTerracottaBands(random, blockStates, 1, RED_TERRACOTTA);
        int j = random.nextInt(3) + 3;
        int k = 0;

        for (int l = 0; k < j && l < blockStates.length; l += random.nextInt(16) + 4) {
            blockStates[l] = WHITE_TERRACOTTA;
            if (l - 1 > 0 && random.nextBoolean()) {
                blockStates[l - 1] = LIGHT_GRAY_TERRACOTTA;
            }

            if (l + 1 < blockStates.length && random.nextBoolean()) {
                blockStates[l + 1] = LIGHT_GRAY_TERRACOTTA;
            }

            k++;
        }

        return blockStates;
    }

    private static void addTerracottaBands(AbstractRandom random, BlockState[] terracottaBands, int minBandSize, BlockState state) {
        int i = random.nextInt(4) + 2;

        for (int j = 0; j < i; j++) {
            int k = minBandSize + random.nextInt(3);
            int l = random.nextInt(terracottaBands.length);

            for (int m = 0; l + m < terracottaBands.length && m < k; m++) {
                terracottaBands[l + m] = state;
            }
        }
    }

    protected BlockState getTerracottaBlock(int x, int y, int z) {
        int i = (int)Math.round(this.terracottaBandsOffsetNoise.sample(x, 0.0, z) * 2.0);
        return this.terracottaBands[(y + i + this.terracottaBands.length) % this.terracottaBands.length];
    }
}

