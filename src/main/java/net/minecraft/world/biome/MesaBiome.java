package net.minecraft.world.biome;

import java.util.Arrays;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.BlockStateStorage;
import net.minecraft.world.gen.feature.AbstractTreeFeature;
import net.minecraft.world.gen.feature.decorator.FeatureDecorator;
import net.minecraft.world.gen.noise.PerlinSimplexNoise;

public class MesaBiome extends Biome {
    protected static final BlockState COARSE_DIRT = Blocks.COARSE_DIRT.defaultState();
    protected static final BlockState GRASS_BLOCK = Blocks.GRASS_BLOCK.defaultState();
    protected static final BlockState HARDENED_CLAY = Blocks.HARDENED_CLAY.defaultState();
    protected static final BlockState ORANGE_TERRACOTTA = Blocks.ORANGE_TERRACOTTA.defaultState();
    protected static final BlockState RED_SAND = Blocks.RED_SAND.defaultState();
    private BlockState[] clayLayers;
    private long seed;
    private PerlinSimplexNoise clayPillarNoise;
    private PerlinSimplexNoise claySurfaceNoise;
    private PerlinSimplexNoise clayOffsetNoise;
    private final boolean mutated;
    private final boolean hasTrees;

    public MesaBiome(boolean bl, boolean bl2, Biome.Settings settings) {
        super(settings);
        this.mutated = bl;
        this.hasTrees = bl2;
        this.passiveEntries.clear();
        this.surfaceBlock = RED_SAND;
        this.subsurfaceBlock = Blocks.WHITE_TERRACOTTA.defaultState();
        this.decorator.treeAttempts = -999;
        this.decorator.deadBushAttempts = 20;
        this.decorator.sugarcaneAttempts = 3;
        this.decorator.cactusAttempts = 5;
        this.decorator.flowerAttempts = 0;
        this.passiveEntries.clear();
        if (bl2) {
            this.decorator.treeAttempts = 5;
        }
    }

    @Override
    protected FeatureDecorator createDecorator() {
        return new MesaBiome.Decorator();
    }

    @Override
    public AbstractTreeFeature pickTree(Random random) {
        return TREE;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getFoliageColor(BlockPos blockPos) {
        return 10387789;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getGrassColor(BlockPos blockPos) {
        return 9470285;
    }

    @Override
    public void prepareAndBuildSurfaces(World world, Random random, BlockStateStorage blockStateStorage, int i, int j, double d) {
        if (this.clayLayers == null || this.seed != world.getSeed()) {
            this.placeClayLayers(world.getSeed());
        }

        if (this.clayPillarNoise == null || this.claySurfaceNoise == null || this.seed != world.getSeed()) {
            Random random2 = new Random(this.seed);
            this.clayPillarNoise = new PerlinSimplexNoise(random2, 4);
            this.claySurfaceNoise = new PerlinSimplexNoise(random2, 1);
        }

        this.seed = world.getSeed();
        double e = 0.0;
        if (this.mutated) {
            int k = (i & -16) + (j & 15);
            int l = (j & -16) + (i & 15);
            double f = Math.min(Math.abs(d), this.clayPillarNoise.getValue(k * 0.25, l * 0.25));
            if (f > 0.0) {
                double g = 0.001953125;
                double h = Math.abs(this.claySurfaceNoise.getValue(k * 0.001953125, l * 0.001953125));
                e = f * f * 2.5;
                double m = Math.ceil(h * 50.0) + 14.0;
                if (e > m) {
                    e = m;
                }

                e += 64.0;
            }
        }

        int n = i & 15;
        int o = j & 15;
        int p = world.getSeaLevel();
        BlockState blockState = Blocks.WHITE_TERRACOTTA.defaultState();
        BlockState blockState2 = this.subsurfaceBlock;
        int q = (int)(d / 3.0 + 3.0 + random.nextDouble() * 0.25);
        boolean bl = Math.cos(d / 3.0 * Math.PI) > 0.0;
        int r = -1;
        boolean bl2 = false;
        int s = 0;

        for (int t = 255; t >= 0; t--) {
            if (blockStateStorage.get(o, t, n).isAir() && t < (int)e) {
                blockStateStorage.set(o, t, n, STONE);
            }

            if (t <= random.nextInt(5)) {
                blockStateStorage.set(o, t, n, BEDROCK);
            } else if (s < 15 || this.mutated) {
                BlockState blockState3 = blockStateStorage.get(o, t, n);
                if (blockState3.isAir()) {
                    r = -1;
                } else if (Block.isStone(blockState3.getBlock())) {
                    if (r == -1) {
                        bl2 = false;
                        if (q <= 0) {
                            blockState = AIR;
                            blockState2 = STONE;
                        } else if (t >= p - 4 && t <= p + 1) {
                            blockState = Blocks.WHITE_TERRACOTTA.defaultState();
                            blockState2 = this.subsurfaceBlock;
                        }

                        if (t < p && (blockState == null || blockState.isAir())) {
                            blockState = WATER;
                        }

                        r = q + Math.max(0, t - p);
                        if (t < p - 1) {
                            blockStateStorage.set(o, t, n, blockState2);
                            Block block = blockState2.getBlock();
                            if (block == Blocks.WHITE_TERRACOTTA
                                || block == Blocks.ORANGE_TERRACOTTA
                                || block == Blocks.MAGENTA_TERRACOTTA
                                || block == Blocks.LIGHT_BLUE_TERRACOTTA
                                || block == Blocks.YELLOW_TERRACOTTA
                                || block == Blocks.LIME_TERRACOTTA
                                || block == Blocks.PINK_TERRACOTTA
                                || block == Blocks.GRAY_TERRACOTTA
                                || block == Blocks.LIGHT_GRAY_TERRACOTTA
                                || block == Blocks.CYAN_TERRACOTTA
                                || block == Blocks.PURPLE_TERRACOTTA
                                || block == Blocks.BLUE_TERRACOTTA
                                || block == Blocks.BROWN_TERRACOTTA
                                || block == Blocks.GREEN_TERRACOTTA
                                || block == Blocks.RED_TERRACOTTA
                                || block == Blocks.BLACK_TERRACOTTA) {
                                blockStateStorage.set(o, t, n, ORANGE_TERRACOTTA);
                            }
                        } else if (!this.hasTrees || t <= 86 + q * 2) {
                            if (t <= p + 3 + q) {
                                blockStateStorage.set(o, t, n, this.surfaceBlock);
                                bl2 = true;
                            } else {
                                BlockState blockState4;
                                if (t < 64 || t > 127) {
                                    blockState4 = ORANGE_TERRACOTTA;
                                } else if (bl) {
                                    blockState4 = HARDENED_CLAY;
                                } else {
                                    blockState4 = this.getClayLayer(i, t, j);
                                }

                                blockStateStorage.set(o, t, n, blockState4);
                            }
                        } else if (bl) {
                            blockStateStorage.set(o, t, n, COARSE_DIRT);
                        } else {
                            blockStateStorage.set(o, t, n, GRASS_BLOCK);
                        }
                    } else if (r > 0) {
                        r--;
                        if (bl2) {
                            blockStateStorage.set(o, t, n, ORANGE_TERRACOTTA);
                        } else {
                            blockStateStorage.set(o, t, n, this.getClayLayer(i, t, j));
                        }
                    }

                    s++;
                }
            }
        }
    }

    private void placeClayLayers(long l) {
        this.clayLayers = new BlockState[64];
        Arrays.fill(this.clayLayers, HARDENED_CLAY);
        Random random = new Random(l);
        this.clayOffsetNoise = new PerlinSimplexNoise(random, 1);

        for (int i = 0; i < 64; i++) {
            i += random.nextInt(5) + 1;
            if (i < 64) {
                this.clayLayers[i] = ORANGE_TERRACOTTA;
            }
        }

        int j = random.nextInt(4) + 2;

        for (int k = 0; k < j; k++) {
            int m = random.nextInt(3) + 1;
            int n = random.nextInt(64);

            for (int o = 0; n + o < 64 && o < m; o++) {
                this.clayLayers[n + o] = Blocks.YELLOW_TERRACOTTA.defaultState();
            }
        }

        int p = random.nextInt(4) + 2;

        for (int q = 0; q < p; q++) {
            int r = random.nextInt(3) + 2;
            int s = random.nextInt(64);

            for (int t = 0; s + t < 64 && t < r; t++) {
                this.clayLayers[s + t] = Blocks.BROWN_TERRACOTTA.defaultState();
            }
        }

        int u = random.nextInt(4) + 2;

        for (int v = 0; v < u; v++) {
            int w = random.nextInt(3) + 1;
            int x = random.nextInt(64);

            for (int y = 0; x + y < 64 && y < w; y++) {
                this.clayLayers[x + y] = Blocks.RED_TERRACOTTA.defaultState();
            }
        }

        int z = random.nextInt(3) + 3;
        int ab = 0;

        for (int bb = 0; bb < z; bb++) {
            int cb = 1;
            ab += random.nextInt(16) + 4;

            for (int db = 0; ab + db < 64 && db < 1; db++) {
                this.clayLayers[ab + db] = Blocks.WHITE_TERRACOTTA.defaultState();
                if (ab + db > 1 && random.nextBoolean()) {
                    this.clayLayers[ab + db - 1] = Blocks.LIGHT_GRAY_TERRACOTTA.defaultState();
                }

                if (ab + db < 63 && random.nextBoolean()) {
                    this.clayLayers[ab + db + 1] = Blocks.LIGHT_GRAY_TERRACOTTA.defaultState();
                }
            }
        }
    }

    private BlockState getClayLayer(int i, int j, int k) {
        int l = (int)Math.round(this.clayOffsetNoise.getValue(i / 512.0, i / 512.0) * 2.0);
        return this.clayLayers[(j + l + 64) % 64];
    }

    class Decorator extends FeatureDecorator {
        private Decorator() {
        }

        @Override
        protected void placeVeins(World world, Random random) {
            super.placeVeins(world, random);
            this.placeVeinLinear(world, random, 20, this.goldOreVein, 32, 80);
        }
    }
}

