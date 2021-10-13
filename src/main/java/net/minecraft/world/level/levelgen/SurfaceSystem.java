package net.minecraft.world.level.levelgen;

import java.util.Arrays;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.BlockColumn;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.carver.CarvingContext;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import net.minecraft.world.level.material.Material;

public class SurfaceSystem {
    private static final NormalNoise.NoiseParameters NOISE_CLAY_BANDS_OFFSET = new NormalNoise.NoiseParameters(-9, 1.0, new double[0]);
    private static final NormalNoise.NoiseParameters NOISE_SURFACE = new NormalNoise.NoiseParameters(-7, 1.0, new double[]{1.0, 1.0, 1.0});
    private static final NormalNoise.NoiseParameters NOISE_ICEBERG_AND_BADLANDS_PILLAR = new NormalNoise.NoiseParameters(-3, 1.0, new double[]{1.0, 1.0, 1.0});
    private static final NormalNoise.NoiseParameters NOISE_ICEBERG_AND_BADLANDS_PILLAR_ROOF = new NormalNoise.NoiseParameters(0, 1.0, new double[0]);
    private static final int HOW_FAR_BELOW_PRELIMINARY_SURFACE_LEVEL_TO_BUILD_SURFACE = 8;
    private static final int MAX_CLAY_DEPTH = 15;
    private static final BlockState WHITE_TERRACOTTA;
    private static final BlockState ORANGE_TERRACOTTA;
    private static final BlockState TERRACOTTA;
    private static final BlockState YELLOW_TERRACOTTA;
    private static final BlockState BROWN_TERRACOTTA;
    private static final BlockState RED_TERRACOTTA;
    private static final BlockState LIGHT_GRAY_TERRACOTTA;
    private static final BlockState PACKED_ICE;
    private static final BlockState SNOW_BLOCK;
    private final NoiseSampler sampler;
    private final BlockState defaultBlock;
    private final int seaLevel;
    private final BlockState[] clayBands;
    private final NormalNoise clayBandsOffsetNoise;
    private final NormalNoise icebergAndBadlandsPillarNoise;
    private final NormalNoise icebergAndBadlandsPillarRoofNoise;
    private final Map<String, NormalNoise> noises = new ConcurrentHashMap();
    private final PositionalRandomFactory randomFactory;
    private final NormalNoise surfaceNoise;

    public SurfaceSystem(NoiseSampler noiseSampler, BlockState blockState, int i, long l, WorldgenRandom.Algorithm algorithm) {
        this.sampler = noiseSampler;
        this.defaultBlock = blockState;
        this.seaLevel = i;
        this.randomFactory = algorithm.newInstance(l).forkPositional();
        this.clayBandsOffsetNoise = NormalNoise.create(this.randomFactory.fromHashOf("clay_bands_offset"), NOISE_CLAY_BANDS_OFFSET);
        this.clayBands = generateBands(this.randomFactory.fromHashOf("clay_bands"));
        this.surfaceNoise = NormalNoise.create(this.randomFactory.fromHashOf("surface"), NOISE_SURFACE);
        this.icebergAndBadlandsPillarNoise = NormalNoise.create(this.randomFactory.fromHashOf("iceberg_and_badlands_pillar"), NOISE_ICEBERG_AND_BADLANDS_PILLAR);
        this.icebergAndBadlandsPillarRoofNoise = NormalNoise.create(this.randomFactory.fromHashOf("iceberg_and_badlands_pillar_roof"), NOISE_ICEBERG_AND_BADLANDS_PILLAR_ROOF);
    }

    protected NormalNoise getOrCreateNoise(String string, NormalNoise.NoiseParameters noiseParameters) {
        return (NormalNoise)this.noises.computeIfAbsent(string, (stringx) -> {
            return NormalNoise.create(this.randomFactory.fromHashOf(new ResourceLocation(stringx)), noiseParameters);
        });
    }

    public void buildSurface(BiomeManager biomeManager, Registry<Biome> registry, boolean bl, WorldGenerationContext worldGenerationContext, final ChunkAccess chunkAccess, NoiseChunk noiseChunk, SurfaceRules.RuleSource ruleSource) {
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        final ChunkPos chunkPos = chunkAccess.getPos();
        int i = chunkPos.getMinBlockX();
        int j = chunkPos.getMinBlockZ();
        BlockColumn blockColumn = new BlockColumn() {
            public BlockState getBlock(int i) {
                return chunkAccess.getBlockState(mutableBlockPos.setY(i));
            }

            public void setBlock(int i, BlockState blockState) {
                chunkAccess.setBlockState(mutableBlockPos.setY(i), blockState, false);
            }

            public String toString() {
                return "ChunkBlockColumn " + chunkPos;
            }
        };
        SurfaceRules.Context context = new SurfaceRules.Context(this, worldGenerationContext);
        SurfaceRules.SurfaceRule surfaceRule = (SurfaceRules.SurfaceRule)ruleSource.apply(context);
        BlockPos.MutableBlockPos mutableBlockPos2 = new BlockPos.MutableBlockPos();

        for(int k = 0; k < 16; ++k) {
            for(int l = 0; l < 16; ++l) {
                int m = i + k;
                int n = j + l;
                int o = chunkAccess.getHeight(Heightmap.Types.WORLD_SURFACE_WG, k, l) + 1;
                RandomSource randomSource = this.randomFactory.at(m, 0, n);
                double d = this.surfaceNoise.getValue((double)m, 0.0, (double)n);
                mutableBlockPos.setX(m).setZ(n);
                int p = this.sampler.getPreliminarySurfaceLevel(m, n, noiseChunk.terrainInfoInterpolated(m, n));
                int q = p - 8;
                Biome biome = biomeManager.getBiome(mutableBlockPos2.set(m, bl ? 0 : o, n));
                ResourceKey<Biome> resourceKey = (ResourceKey)registry.getResourceKey(biome).orElseThrow(() -> {
                    return new IllegalStateException("Unregistered biome: " + biome);
                });
                if (resourceKey == Biomes.ERODED_BADLANDS) {
                    this.erodedBadlandsExtension(q, d, blockColumn, m, n, o);
                }

                int r = chunkAccess.getHeight(Heightmap.Types.WORLD_SURFACE_WG, k, l) + 1;
                int s = (int)(d * 2.75 + 3.0 + randomSource.nextDouble() * 0.25);
                int v;
                int w;
                if (resourceKey != Biomes.BASALT_DELTAS && resourceKey != Biomes.SOUL_SAND_VALLEY && resourceKey != Biomes.WARPED_FOREST && resourceKey != Biomes.CRIMSON_FOREST && resourceKey != Biomes.NETHER_WASTES) {
                    v = r;
                    w = q;
                } else {
                    v = 127;
                    w = 0;
                }

                int x = resourceKey != Biomes.WOODED_BADLANDS && resourceKey != Biomes.BADLANDS ? Integer.MAX_VALUE : 15;
                context.updateXZ(chunkAccess, m, n, s);
                int y = 0;
                int z = 0;
                int ab = Integer.MIN_VALUE;
                int bb = Integer.MAX_VALUE;

                for(int cb = v; cb >= w && z < x; --cb) {
                    BlockState blockState = blockColumn.getBlock(cb);
                    if (blockState.isAir()) {
                        y = 0;
                        ab = Integer.MIN_VALUE;
                    } else if (!blockState.is(this.defaultBlock.getBlock())) {
                        if (ab == Integer.MIN_VALUE) {
                            ab = cb + 1;
                        }
                    } else {
                        int db;
                        if (context.hasCeilingRules() && bb >= cb) {
                            bb = Integer.MIN_VALUE;

                            for(db = cb - 1; db >= w; --db) {
                                BlockState blockState2 = blockColumn.getBlock(db);
                                if (!blockState2.is(this.defaultBlock.getBlock())) {
                                    bb = db + 1;
                                    break;
                                }
                            }
                        }

                        ++y;
                        ++z;
                        db = cb - bb + 1;
                        Biome biome2 = biomeManager.getBiome(mutableBlockPos2.set(m, cb, n));
                        ResourceKey<Biome> resourceKey2 = (ResourceKey)registry.getResourceKey(biome2).orElseThrow(() -> {
                            return new IllegalStateException("Unregistered biome: " + biome);
                        });
                        context.updateY(resourceKey2, biome2, s, y, db, ab, m, cb, n);
                        BlockState blockState3 = surfaceRule.tryApply(m, cb, n);
                        if (blockState3 != null) {
                            blockColumn.setBlock(cb, this.supportState(blockColumn, cb, blockState3, (double)ab));
                        }
                    }
                }

                if (resourceKey == Biomes.FROZEN_OCEAN || resourceKey == Biomes.DEEP_FROZEN_OCEAN) {
                    this.frozenOceanExtension(q, biome, d, blockColumn, mutableBlockPos2, m, n, o);
                }
            }
        }

    }

    @Deprecated
    public Optional<BlockState> topMaterial(SurfaceRules.RuleSource ruleSource, CarvingContext carvingContext, Biome biome, ResourceKey<Biome> resourceKey, ChunkAccess chunkAccess, BlockPos blockPos, boolean bl) {
        SurfaceRules.Context context = new SurfaceRules.Context(this, carvingContext);
        SurfaceRules.SurfaceRule surfaceRule = (SurfaceRules.SurfaceRule)ruleSource.apply(context);
        RandomSource randomSource = this.randomFactory.at(blockPos.getX(), 0, blockPos.getZ());
        double d = this.surfaceNoise.getValue((double)blockPos.getX(), 0.0, (double)blockPos.getZ());
        int i = (int)(d * 2.75 + 3.0 + randomSource.nextDouble() * 0.25);
        context.updateXZ(chunkAccess, blockPos.getX(), blockPos.getZ(), i);
        context.updateY(resourceKey, biome, i, 1, 1, bl ? blockPos.getY() + 1 : Integer.MIN_VALUE, blockPos.getX(), blockPos.getY(), blockPos.getZ());
        BlockState blockState = surfaceRule.tryApply(blockPos.getX(), blockPos.getY(), blockPos.getZ());
        return Optional.ofNullable(blockState);
    }

    private void erodedBadlandsExtension(int i, double d, BlockColumn blockColumn, int j, int k, int l) {
        double e = Math.min(Math.abs(d * 8.25), this.icebergAndBadlandsPillarNoise.getValue((double)j * 0.25, 0.0, (double)k * 0.25) * 15.0);
        if (!(e <= 0.0)) {
            double f = 0.001953125;
            double g = Math.abs(this.icebergAndBadlandsPillarRoofNoise.getValue((double)j * 0.001953125, 0.0, (double)k * 0.001953125));
            double h = 64.0 + Math.min(e * e * 2.5, Math.ceil(g * 50.0) + 14.0);
            int m = Math.max(l, (int)h + 1);

            int o;
            for(o = m; o >= i; --o) {
                BlockState blockState = blockColumn.getBlock(o);
                if (blockState.is(this.defaultBlock.getBlock())) {
                    break;
                }

                if (blockState.is(Blocks.WATER)) {
                    return;
                }
            }

            for(o = m; o >= i; --o) {
                if (blockColumn.getBlock(o).isAir() && o < (int)h) {
                    blockColumn.setBlock(o, this.defaultBlock);
                }
            }

        }
    }

    private void frozenOceanExtension(int i, Biome biome, double d, BlockColumn blockColumn, BlockPos.MutableBlockPos mutableBlockPos, int j, int k, int l) {
        float f = biome.getTemperature(mutableBlockPos.set(j, 63, k));
        double e = Math.min(Math.abs(d * 8.25), this.icebergAndBadlandsPillarNoise.getValue((double)j * 0.1, 0.0, (double)k * 0.1) * 15.0);
        if (!(e <= 1.8)) {
            double g = 0.09765625;
            double h = Math.abs(this.icebergAndBadlandsPillarRoofNoise.getValue((double)j * 0.09765625, 0.0, (double)k * 0.09765625));
            double m = Math.min(e * e * 1.2, Math.ceil(h * 40.0) + 14.0);
            if (f > 0.1F) {
                m -= 2.0;
            }

            double o;
            if (m > 2.0) {
                m += (double)this.seaLevel;
                o = (double)this.seaLevel - m - 7.0;
            } else {
                m = 0.0;
                o = 0.0;
            }

            double p = m;
            RandomSource randomSource = this.randomFactory.at(j, 0, k);
            int q = 2 + randomSource.nextInt(4);
            int r = this.seaLevel + 18 + randomSource.nextInt(10);
            int s = 0;

            for(int t = Math.max(l, (int)m + 1); t >= i; --t) {
                if (blockColumn.getBlock(t).isAir() && t < (int)p && randomSource.nextDouble() > 0.01 || blockColumn.getBlock(t).getMaterial() == Material.WATER && t > (int)o && t < this.seaLevel && o != 0.0 && randomSource.nextDouble() > 0.15) {
                    if (s <= q && t > r) {
                        blockColumn.setBlock(t, SNOW_BLOCK);
                        ++s;
                    } else {
                        blockColumn.setBlock(t, PACKED_ICE);
                    }
                }
            }

        }
    }

    private BlockState supportState(BlockColumn blockColumn, int i, BlockState blockState, double d) {
        if ((double)i <= d && blockState.is(Blocks.GRASS_BLOCK)) {
            return Blocks.DIRT.defaultBlockState();
        } else if (blockColumn.getBlock(i - 1).is(this.defaultBlock.getBlock())) {
            return blockState;
        } else if (blockState.is(Blocks.SAND)) {
            return Blocks.SANDSTONE.defaultBlockState();
        } else if (blockState.is(Blocks.RED_SAND)) {
            return Blocks.RED_SANDSTONE.defaultBlockState();
        } else {
            return blockState.is(Blocks.GRAVEL) ? Blocks.STONE.defaultBlockState() : blockState;
        }
    }

    private static BlockState[] generateBands(RandomSource randomSource) {
        BlockState[] blockStates = new BlockState[64];
        Arrays.fill(blockStates, TERRACOTTA);

        int j;
        for(j = 0; j < blockStates.length; ++j) {
            j += randomSource.nextInt(5) + 1;
            if (j < blockStates.length) {
                blockStates[j] = ORANGE_TERRACOTTA;
            }
        }

        makeBands(randomSource, blockStates, 1, YELLOW_TERRACOTTA);
        makeBands(randomSource, blockStates, 2, BROWN_TERRACOTTA);
        makeBands(randomSource, blockStates, 1, RED_TERRACOTTA);
        j = randomSource.nextInt(3) + 3;
        int k = 0;

        for(int l = 0; k < j && l < blockStates.length; l += randomSource.nextInt(16) + 4) {
            blockStates[l] = WHITE_TERRACOTTA;
            if (l - 1 > 0 && randomSource.nextBoolean()) {
                blockStates[l - 1] = LIGHT_GRAY_TERRACOTTA;
            }

            if (l + 1 < blockStates.length && randomSource.nextBoolean()) {
                blockStates[l + 1] = LIGHT_GRAY_TERRACOTTA;
            }

            ++k;
        }

        return blockStates;
    }

    private static void makeBands(RandomSource randomSource, BlockState[] blockStates, int i, BlockState blockState) {
        int j = randomSource.nextInt(4) + 2;

        for(int k = 0; k < j; ++k) {
            int l = i + randomSource.nextInt(3);
            int m = randomSource.nextInt(blockStates.length);

            for(int n = 0; m + n < blockStates.length && n < l; ++n) {
                blockStates[m + n] = blockState;
            }
        }

    }

    protected BlockState getBand(int i, int j, int k) {
        int l = (int)Math.round(this.clayBandsOffsetNoise.getValue((double)i, 0.0, (double)k) * 2.0);
        return this.clayBands[(j + l + this.clayBands.length) % this.clayBands.length];
    }

    static {
        WHITE_TERRACOTTA = Blocks.WHITE_TERRACOTTA.defaultBlockState();
        ORANGE_TERRACOTTA = Blocks.ORANGE_TERRACOTTA.defaultBlockState();
        TERRACOTTA = Blocks.TERRACOTTA.defaultBlockState();
        YELLOW_TERRACOTTA = Blocks.YELLOW_TERRACOTTA.defaultBlockState();
        BROWN_TERRACOTTA = Blocks.BROWN_TERRACOTTA.defaultBlockState();
        RED_TERRACOTTA = Blocks.RED_TERRACOTTA.defaultBlockState();
        LIGHT_GRAY_TERRACOTTA = Blocks.LIGHT_GRAY_TERRACOTTA.defaultBlockState();
        PACKED_ICE = Blocks.PACKED_ICE.defaultBlockState();
        SNOW_BLOCK = Blocks.SNOW_BLOCK.defaultBlockState();
    }
}

