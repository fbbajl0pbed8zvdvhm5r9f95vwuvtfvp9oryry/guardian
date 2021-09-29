package net.minecraft.world.gen.chunk;

import java.util.Arrays;
import javax.annotation.Nullable;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.noise.DoublePerlinNoiseSampler;
import net.minecraft.world.biome.source.BiomeCoords;
import net.minecraft.world.gen.NoiseColumnSampler;
import net.minecraft.world.gen.random.AbstractRandom;
import net.minecraft.world.gen.random.BlockPosRandomDeriver;

public interface AquiferSampler {
    static AquiferSampler aquifer(
        ChunkNoiseSampler chunkNoiseSampler,
        ChunkPos chunkPos,
        DoublePerlinNoiseSampler doublePerlinNoiseSampler,
        DoublePerlinNoiseSampler doublePerlinNoiseSampler2,
        DoublePerlinNoiseSampler doublePerlinNoiseSampler3,
        BlockPosRandomDeriver blockPosRandomDeriver,
        NoiseColumnSampler noiseColumnSampler,
        int i,
        int j,
        AquiferSampler.FluidLevelSampler fluidLevelSampler
    ) {
        return new AquiferSampler.Impl(
            chunkNoiseSampler,
            chunkPos,
            doublePerlinNoiseSampler,
            doublePerlinNoiseSampler2,
            doublePerlinNoiseSampler3,
            blockPosRandomDeriver,
            noiseColumnSampler,
            i,
            j,
            fluidLevelSampler
        );
    }

    static AquiferSampler seaLevel(final AquiferSampler.FluidLevelSampler fluidLevelSampler) {
        return new AquiferSampler() {
            @Nullable
            @Override
            public BlockState apply(int x, int y, int z, double d, double e) {
                return e > 0.0 ? null : fluidLevelSampler.getFluidLevel(x, y, z).getBlockState(y);
            }

            @Override
            public boolean needsFluidTick() {
                return false;
            }
        };
    }

    @Nullable
    BlockState apply(int x, int y, int z, double d, double e);

    boolean needsFluidTick();

    final class FluidLevel {
        final int y;
        final BlockState state;

        public FluidLevel(int y, BlockState state) {
            this.y = y;
            this.state = state;
        }

        public BlockState getBlockState(int y) {
            return y < this.y ? this.state : Blocks.AIR.getDefaultState();
        }
    }

    interface FluidLevelSampler {
        AquiferSampler.FluidLevel getFluidLevel(int x, int y, int z);
    }

    class Impl implements AquiferSampler, AquiferSampler.FluidLevelSampler {
        private static final int field_31451 = 10;
        private static final int field_31452 = 9;
        private static final int field_31453 = 10;
        private static final int field_31454 = 6;
        private static final int field_31455 = 3;
        private static final int field_31456 = 6;
        private static final int field_31457 = 16;
        private static final int field_31458 = 12;
        private static final int field_31459 = 16;
        private final ChunkNoiseSampler field_34578;
        private final DoublePerlinNoiseSampler edgeDensityNoise;
        private final DoublePerlinNoiseSampler fluidLevelNoise;
        private final DoublePerlinNoiseSampler fluidTypeNoise;
        private final BlockPosRandomDeriver field_34579;
        private final AquiferSampler.FluidLevel[] waterLevels;
        private final long[] blockPositions;
        private final AquiferSampler.FluidLevelSampler field_34580;
        private boolean needsFluidTick;
        private final NoiseColumnSampler columnSampler;
        private final int startX;
        private final int startY;
        private final int startZ;
        private final int sizeX;
        private final int sizeZ;
        private static final int[][] field_34581 = new int[][]{
            {0, 0}, {1, 0}, {-1, 0}, {0, 1}, {0, -1}, {3, 0}, {-3, 0}, {0, 3}, {0, -3}, {2, 2}, {2, -2}, {-2, 2}, {-2, 2}
        };

        Impl(
            ChunkNoiseSampler chunkNoiseSampler,
            ChunkPos chunkPos,
            DoublePerlinNoiseSampler doublePerlinNoiseSampler,
            DoublePerlinNoiseSampler doublePerlinNoiseSampler2,
            DoublePerlinNoiseSampler doublePerlinNoiseSampler3,
            BlockPosRandomDeriver blockPosRandomDeriver,
            NoiseColumnSampler noiseColumnSampler,
            int i,
            int j,
            AquiferSampler.FluidLevelSampler fluidLevelSampler
        ) {
            this.field_34578 = chunkNoiseSampler;
            this.edgeDensityNoise = doublePerlinNoiseSampler;
            this.fluidLevelNoise = doublePerlinNoiseSampler2;
            this.fluidTypeNoise = doublePerlinNoiseSampler3;
            this.field_34579 = blockPosRandomDeriver;
            this.columnSampler = noiseColumnSampler;
            this.startX = this.getLocalX(chunkPos.getStartX()) - 1;
            this.field_34580 = fluidLevelSampler;
            int k = this.getLocalX(chunkPos.getEndX()) + 1;
            this.sizeX = k - this.startX + 1;
            this.startY = this.getLocalY(i) - 1;
            int l = this.getLocalY(i + j) + 1;
            int m = l - this.startY + 1;
            this.startZ = this.getLocalZ(chunkPos.getStartZ()) - 1;
            int n = this.getLocalZ(chunkPos.getEndZ()) + 1;
            this.sizeZ = n - this.startZ + 1;
            int o = this.sizeX * m * this.sizeZ;
            this.waterLevels = new AquiferSampler.FluidLevel[o];
            this.blockPositions = new long[o];
            Arrays.fill(this.blockPositions, Long.MAX_VALUE);
        }

        private int index(int x, int y, int z) {
            int i = x - this.startX;
            int j = y - this.startY;
            int k = z - this.startZ;
            return (j * this.sizeZ + k) * this.sizeX + i;
        }

        @Nullable
        @Override
        public BlockState apply(int x, int y, int z, double d, double e) {
            if (d <= -64.0) {
                return this.field_34580.getFluidLevel(x, y, z).getBlockState(y);
            }

            if (e <= 0.0) {
                AquiferSampler.FluidLevel fluidLevel = this.field_34580.getFluidLevel(x, y, z);
                double f;
                BlockState blockState;
                boolean bl;
                if (fluidLevel.getBlockState(y).isOf(Blocks.LAVA)) {
                    blockState = Blocks.LAVA.getDefaultState();
                    f = 0.0;
                    bl = false;
                } else {
                    int i = Math.floorDiv(x - 5, 16);
                    int j = Math.floorDiv(y + 1, 12);
                    int k = Math.floorDiv(z - 5, 16);
                    int l = Integer.MAX_VALUE;
                    int m = Integer.MAX_VALUE;
                    int n = Integer.MAX_VALUE;
                    long o = 0L;
                    long p = 0L;
                    long q = 0L;

                    for (int r = 0; r <= 1; r++) {
                        for (int s = -1; s <= 1; s++) {
                            for (int t = 0; t <= 1; t++) {
                                int u = i + r;
                                int v = j + s;
                                int w = k + t;
                                int ab = this.index(u, v, w);
                                long bb = this.blockPositions[ab];
                                long cb;
                                if (bb != Long.MAX_VALUE) {
                                    cb = bb;
                                } else {
                                    AbstractRandom abstractRandom = this.field_34579.createRandom(u, v, w);
                                    cb = BlockPos.asLong(
                                        u * 16 + abstractRandom.nextInt(10), v * 12 + abstractRandom.nextInt(9), w * 16 + abstractRandom.nextInt(10)
                                    );
                                    this.blockPositions[ab] = cb;
                                }

                                int eb = BlockPos.unpackLongX(cb) - x;
                                int fb = BlockPos.unpackLongY(cb) - y;
                                int gb = BlockPos.unpackLongZ(cb) - z;
                                int hb = eb * eb + fb * fb + gb * gb;
                                if (l >= hb) {
                                    q = p;
                                    p = o;
                                    o = cb;
                                    n = m;
                                    m = l;
                                    l = hb;
                                } else if (m >= hb) {
                                    q = p;
                                    p = cb;
                                    n = m;
                                    m = hb;
                                } else if (n >= hb) {
                                    q = cb;
                                    n = hb;
                                }
                            }
                        }
                    }

                    AquiferSampler.FluidLevel fluidLevel2 = this.getWaterLevel(o);
                    AquiferSampler.FluidLevel fluidLevel3 = this.getWaterLevel(p);
                    AquiferSampler.FluidLevel fluidLevel4 = this.getWaterLevel(q);
                    double g = this.maxDistance(l, m);
                    double h = this.maxDistance(l, n);
                    double ib = this.maxDistance(m, n);
                    bl = g > 0.0;
                    if (fluidLevel2.getBlockState(y).isOf(Blocks.WATER) && this.field_34580.getFluidLevel(x, y - 1, z).getBlockState(y - 1).isOf(Blocks.LAVA)) {
                        f = 1.0;
                    } else if (g > -1.0) {
                        double kb = 1.0 + (this.edgeDensityNoise.sample(x, y, z) + 0.05) / 4.0;
                        double lb = this.calculateDensity(y, kb, fluidLevel2, fluidLevel3);
                        double mb = this.calculateDensity(y, kb, fluidLevel2, fluidLevel4);
                        double nb = this.calculateDensity(y, kb, fluidLevel3, fluidLevel4);
                        double ob = Math.max(0.0, g);
                        double pb = Math.max(0.0, h);
                        double qb = Math.max(0.0, ib);
                        double rb = 2.0 * ob * Math.max(lb, Math.max(mb * pb, nb * qb));
                        float sb = 0.5F;
                        if (y <= fluidLevel2.y
                            && y <= fluidLevel3.y
                            && fluidLevel2.y != fluidLevel3.y
                            && Math.abs(this.edgeDensityNoise.sample(x * 0.5F, y * 0.5F, z * 0.5F)) < 0.3) {
                            f = 1.0;
                        } else {
                            f = Math.max(0.0, rb);
                        }
                    } else {
                        f = 0.0;
                    }

                    blockState = fluidLevel2.getBlockState(y);
                }

                if (e + f <= 0.0) {
                    this.needsFluidTick = bl;
                    return blockState;
                }
            }

            this.needsFluidTick = false;
            return null;
        }

        @Override
        public boolean needsFluidTick() {
            return this.needsFluidTick;
        }

        private double maxDistance(int a, int b) {
            double d = 25.0;
            return 1.0 - Math.abs(b - a) / 25.0;
        }

        private double calculateDensity(int y, double noise, AquiferSampler.FluidLevel first, AquiferSampler.FluidLevel second) {
            BlockState blockState = first.getBlockState(y);
            BlockState blockState2 = second.getBlockState(y);
            if ((!blockState.isOf(Blocks.LAVA) || !blockState2.isOf(Blocks.WATER)) && (!blockState.isOf(Blocks.WATER) || !blockState2.isOf(Blocks.LAVA))) {
                int i = Math.abs(first.y - second.y);
                double d = 0.5 * (first.y + second.y);
                double e = Math.abs(d - y - 0.5);
                return 0.5 * i * noise - e;
            } else {
                return 1.0;
            }
        }

        private int getLocalX(int x) {
            return Math.floorDiv(x, 16);
        }

        private int getLocalY(int y) {
            return Math.floorDiv(y, 12);
        }

        private int getLocalZ(int z) {
            return Math.floorDiv(z, 16);
        }

        private AquiferSampler.FluidLevel getWaterLevel(long pos) {
            int i = BlockPos.unpackLongX(pos);
            int j = BlockPos.unpackLongY(pos);
            int k = BlockPos.unpackLongZ(pos);
            int l = this.getLocalX(i);
            int m = this.getLocalY(j);
            int n = this.getLocalZ(k);
            int o = this.index(l, m, n);
            AquiferSampler.FluidLevel fluidLevel = this.waterLevels[o];
            if (fluidLevel != null) {
                return fluidLevel;
            }

            AquiferSampler.FluidLevel fluidLevel2 = this.computeFluid(i, j, k);
            this.waterLevels[o] = fluidLevel2;
            return fluidLevel2;
        }

        public AquiferSampler.FluidLevel computeFluid(int i, int y, int j) {
            AquiferSampler.FluidLevel fluidLevel = this.field_34580.getFluidLevel(i, y, j);
            int k = Integer.MAX_VALUE;
            int l = y + 12;
            int m = y - 12;
            boolean bl = false;

            for (int[] is : field_34581) {
                int n = i + ChunkSectionPos.getBlockCoord(is[0]);
                int o = j + ChunkSectionPos.getBlockCoord(is[1]);
                int p = this.columnSampler
                    .method_38383(n, o, this.field_34578.getTerrainNoisePoint(this.columnSampler, BiomeCoords.fromBlock(n), BiomeCoords.fromBlock(o)));
                int q = p + 8;
                boolean bl2 = is[0] == 0 && is[1] == 0;
                if (bl2 && m > q) {
                    return fluidLevel;
                }

                boolean bl3 = l > q;
                if (bl3 || bl2) {
                    AquiferSampler.FluidLevel fluidLevel2 = this.field_34580.getFluidLevel(n, q, o);
                    if (!fluidLevel2.getBlockState(q).isAir()) {
                        if (bl2) {
                            bl = true;
                        }

                        if (bl3) {
                            return fluidLevel2;
                        }
                    }
                }

                k = Math.min(k, p);
            }

            int r = 40;
            int s = Math.floorDiv(i, 64);
            int t = Math.floorDiv(y, 40);
            int u = Math.floorDiv(j, 64);
            int v = -20;
            int w = 50;
            double d = this.fluidLevelNoise.sample(s, t / 1.4, u) * 50.0 + -20.0;
            int x = t * 40 + 20;
            if (bl && x >= k - 30 && x < fluidLevel.y) {
                if (d > -12.0) {
                    return fluidLevel;
                }

                if (d > -20.0) {
                    return new AquiferSampler.FluidLevel(k - 12 + (int)d, Blocks.WATER.getDefaultState());
                }

                d = -40.0;
            } else {
                if (d > 4.0) {
                    d *= 4.0;
                }

                if (d < -10.0) {
                    d = -40.0;
                }
            }

            int z = x + MathHelper.floor(d);
            int ab = Math.min(k, z);
            boolean bl4 = false;
            if (x == -20 && !bl) {
                double e = this.fluidTypeNoise.sample(s, t / 1.4, u);
                bl4 = Math.abs(e) > 0.22F;
            }

            return new AquiferSampler.FluidLevel(ab, bl4 ? Blocks.LAVA.getDefaultState() : fluidLevel.state);
        }
    }
}

