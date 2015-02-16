package net.minecraft.world.biome;

import java.util.Arrays;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.ColoredBlock;
import net.minecraft.block.DirtBlock;
import net.minecraft.block.SandBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.item.DyeColor;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.BlockStateStorage;
import net.minecraft.world.gen.feature.AbstractTreeFeature;
import net.minecraft.world.gen.noise.PerlinSimplexNoise;

public class MesaBiome extends Biome {
    private BlockState[] clayLayers;
    private long seed;
    private PerlinSimplexNoise clayPillarNoise;
    private PerlinSimplexNoise claySurfaceNoise;
    private PerlinSimplexNoise clayOffsetNoise;
    private boolean mutated;
    private boolean hasTrees;

    public MesaBiome(int i, boolean bl, boolean bl2) {
        super(i);
        this.mutated = bl;
        this.hasTrees = bl2;
        this.disableRain();
        this.setTemperatureAndDownfall(2.0F, 0.0F);
        this.passiveEntries.clear();
        this.surfaceBlock = Blocks.SAND.defaultState().set(SandBlock.VARIANT, SandBlock.Variant.RED_SAND);
        this.subsurfaceBlock = Blocks.STAINED_HARDENED_CLAY.defaultState();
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
    public AbstractTreeFeature pickTree(Random random) {
        return this.tree;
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
    public void decorate(World world, Random random, BlockPos blockPos) {
        super.decorate(world, random, blockPos);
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
                double h = Math.abs(this.claySurfaceNoise.getValue(k * g, l * g));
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
        BlockState blockState = Blocks.STAINED_HARDENED_CLAY.defaultState();
        BlockState blockState2 = this.subsurfaceBlock;
        int q = (int)(d / 3.0 + 3.0 + random.nextDouble() * 0.25);
        boolean bl = Math.cos(d / 3.0 * Math.PI) > 0.0;
        int r = -1;
        boolean bl2 = false;

        for (int s = 255; s >= 0; s--) {
            if (blockStateStorage.get(o, s, n).getBlock().getMaterial() == Material.AIR && s < (int)e) {
                blockStateStorage.set(o, s, n, Blocks.STONE.defaultState());
            }

            if (s <= random.nextInt(5)) {
                blockStateStorage.set(o, s, n, Blocks.BEDROCK.defaultState());
            } else {
                BlockState blockState3 = blockStateStorage.get(o, s, n);
                if (blockState3.getBlock().getMaterial() == Material.AIR) {
                    r = -1;
                } else if (blockState3.getBlock() == Blocks.STONE) {
                    if (r == -1) {
                        bl2 = false;
                        if (q <= 0) {
                            blockState = null;
                            blockState2 = Blocks.STONE.defaultState();
                        } else if (s >= p - 4 && s <= p + 1) {
                            blockState = Blocks.STAINED_HARDENED_CLAY.defaultState();
                            blockState2 = this.subsurfaceBlock;
                        }

                        if (s < p && (blockState == null || blockState.getBlock().getMaterial() == Material.AIR)) {
                            blockState = Blocks.WATER.defaultState();
                        }

                        r = q + Math.max(0, s - p);
                        if (s >= p - 1) {
                            if (!this.hasTrees || s <= 86 + q * 2) {
                                if (s > p + 3 + q) {
                                    BlockState blockState4;
                                    if (s < 64 || s > 127) {
                                        blockState4 = Blocks.STAINED_HARDENED_CLAY.defaultState().set(ColoredBlock.COLOR, DyeColor.ORANGE);
                                    } else if (bl) {
                                        blockState4 = Blocks.HARDENED_CLAY.defaultState();
                                    } else {
                                        blockState4 = this.getClayLayer(i, s, j);
                                    }

                                    blockStateStorage.set(o, s, n, blockState4);
                                } else {
                                    blockStateStorage.set(o, s, n, this.surfaceBlock);
                                    bl2 = true;
                                }
                            } else if (bl) {
                                blockStateStorage.set(o, s, n, Blocks.DIRT.defaultState().set(DirtBlock.VARIANT, DirtBlock.Variant.COARSE_DIRT));
                            } else {
                                blockStateStorage.set(o, s, n, Blocks.GRASS.defaultState());
                            }
                        } else {
                            blockStateStorage.set(o, s, n, blockState2);
                            if (blockState2.getBlock() == Blocks.STAINED_HARDENED_CLAY) {
                                blockStateStorage.set(o, s, n, blockState2.getBlock().defaultState().set(ColoredBlock.COLOR, DyeColor.ORANGE));
                            }
                        }
                    } else if (r > 0) {
                        r--;
                        if (bl2) {
                            blockStateStorage.set(o, s, n, Blocks.STAINED_HARDENED_CLAY.defaultState().set(ColoredBlock.COLOR, DyeColor.ORANGE));
                        } else {
                            BlockState blockState7 = this.getClayLayer(i, s, j);
                            blockStateStorage.set(o, s, n, blockState7);
                        }
                    }
                }
            }
        }
    }

    private void placeClayLayers(long l) {
        this.clayLayers = new BlockState[64];
        Arrays.fill(this.clayLayers, Blocks.HARDENED_CLAY.defaultState());
        Random random = new Random(l);
        this.clayOffsetNoise = new PerlinSimplexNoise(random, 1);

        for (int i = 0; i < 64; i++) {
            i += random.nextInt(5) + 1;
            if (i < 64) {
                this.clayLayers[i] = Blocks.STAINED_HARDENED_CLAY.defaultState().set(ColoredBlock.COLOR, DyeColor.ORANGE);
            }
        }

        int j = random.nextInt(4) + 2;

        for (int k = 0; k < j; k++) {
            int m = random.nextInt(3) + 1;
            int n = random.nextInt(64);

            for (int o = 0; n + o < 64 && o < m; o++) {
                this.clayLayers[n + o] = Blocks.STAINED_HARDENED_CLAY.defaultState().set(ColoredBlock.COLOR, DyeColor.YELLOW);
            }
        }

        int p = random.nextInt(4) + 2;

        for (int q = 0; q < p; q++) {
            int r = random.nextInt(3) + 2;
            int s = random.nextInt(64);

            for (int t = 0; s + t < 64 && t < r; t++) {
                this.clayLayers[s + t] = Blocks.STAINED_HARDENED_CLAY.defaultState().set(ColoredBlock.COLOR, DyeColor.BROWN);
            }
        }

        int u = random.nextInt(4) + 2;

        for (int v = 0; v < u; v++) {
            int w = random.nextInt(3) + 1;
            int x = random.nextInt(64);

            for (int y = 0; x + y < 64 && y < w; y++) {
                this.clayLayers[x + y] = Blocks.STAINED_HARDENED_CLAY.defaultState().set(ColoredBlock.COLOR, DyeColor.RED);
            }
        }

        int z = random.nextInt(3) + 3;
        int ab = 0;

        for (int bb = 0; bb < z; bb++) {
            int cb = 1;
            ab += random.nextInt(16) + 4;

            for (int db = 0; ab + db < 64 && db < cb; db++) {
                this.clayLayers[ab + db] = Blocks.STAINED_HARDENED_CLAY.defaultState().set(ColoredBlock.COLOR, DyeColor.WHITE);
                if (ab + db > 1 && random.nextBoolean()) {
                    this.clayLayers[ab + db - 1] = Blocks.STAINED_HARDENED_CLAY.defaultState().set(ColoredBlock.COLOR, DyeColor.SILVER);
                }

                if (ab + db < 63 && random.nextBoolean()) {
                    this.clayLayers[ab + db + 1] = Blocks.STAINED_HARDENED_CLAY.defaultState().set(ColoredBlock.COLOR, DyeColor.SILVER);
                }
            }
        }
    }

    private BlockState getClayLayer(int i, int j, int k) {
        int l = (int)Math.round(this.clayOffsetNoise.getValue(i * 1.0 / 512.0, i * 1.0 / 512.0) * 2.0);
        return this.clayLayers[(j + l + 64) % 64];
    }

    @Override
    protected Biome mutate(int i) {
        boolean bl = this.id == Biome.MESA.id;
        MesaBiome mesaBiome = new MesaBiome(i, bl, this.hasTrees);
        if (!bl) {
            mesaBiome.setHeight(HILLS_HEIGHT);
            mesaBiome.setName(this.name + " M");
        } else {
            mesaBiome.setName(this.name + " (Bryce)");
        }

        mesaBiome.setColor(this.biomeColor, true);
        return mesaBiome;
    }
}

