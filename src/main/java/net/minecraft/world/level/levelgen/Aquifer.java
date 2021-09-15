package net.minecraft.world.level.levelgen;

import java.util.Arrays;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

public interface Aquifer {
    static Aquifer create(NoiseChunk noiseChunk, ChunkPos chunkPos, NormalNoise normalNoise, NormalNoise normalNoise2, NormalNoise normalNoise3, PositionalRandomFactory positionalRandomFactory, NoiseSampler noiseSampler, int i, int j, FluidPicker fluidPicker) {
        return new NoiseBasedAquifer(noiseChunk, chunkPos, normalNoise, normalNoise2, normalNoise3, positionalRandomFactory, noiseSampler, i, j, fluidPicker);
    }

    static Aquifer createDisabled(final FluidPicker fluidPicker) {
        return new Aquifer() {
            @Nullable
            public BlockState computeSubstance(int i, int j, int k, double d, double e) {
                return e > 0.0 ? null : fluidPicker.computeFluid(i, j, k).at(j);
            }

            public boolean shouldScheduleFluidUpdate() {
                return false;
            }
        };
    }

    @Nullable
    BlockState computeSubstance(int var1, int var2, int var3, double var4, double var6);

    boolean shouldScheduleFluidUpdate();

    public static class NoiseBasedAquifer implements Aquifer, FluidPicker {
        private static final int X_RANGE = 10;
        private static final int Y_RANGE = 9;
        private static final int Z_RANGE = 10;
        private static final int X_SEPARATION = 6;
        private static final int Y_SEPARATION = 3;
        private static final int Z_SEPARATION = 6;
        private static final int X_SPACING = 16;
        private static final int Y_SPACING = 12;
        private static final int Z_SPACING = 16;
        private final NoiseChunk noiseChunk;
        private final NormalNoise barrierNoise;
        private final NormalNoise waterLevelNoise;
        private final NormalNoise lavaNoise;
        private final PositionalRandomFactory positionalRandomFactory;
        private final FluidStatus[] aquiferCache;
        private final long[] aquiferLocationCache;
        private final FluidPicker globalFluidPicker;
        private boolean shouldScheduleFluidUpdate;
        private final NoiseSampler sampler;
        private final int minGridX;
        private final int minGridY;
        private final int minGridZ;
        private final int gridSizeX;
        private final int gridSizeZ;
        private static final int[][] SURFACE_SAMPLING_OFFSETS_IN_CHUNKS = new int[][]{{0, 0}, {1, 0}, {-1, 0}, {0, 1}, {0, -1}, {3, 0}, {-3, 0}, {0, 3}, {0, -3}, {2, 2}, {2, -2}, {-2, 2}, {-2, 2}};

        NoiseBasedAquifer(NoiseChunk noiseChunk, ChunkPos chunkPos, NormalNoise normalNoise, NormalNoise normalNoise2, NormalNoise normalNoise3, PositionalRandomFactory positionalRandomFactory, NoiseSampler noiseSampler, int i, int j, FluidPicker fluidPicker) {
            this.noiseChunk = noiseChunk;
            this.barrierNoise = normalNoise;
            this.waterLevelNoise = normalNoise2;
            this.lavaNoise = normalNoise3;
            this.positionalRandomFactory = positionalRandomFactory;
            this.sampler = noiseSampler;
            this.minGridX = this.gridX(chunkPos.getMinBlockX()) - 1;
            this.globalFluidPicker = fluidPicker;
            int k = this.gridX(chunkPos.getMaxBlockX()) + 1;
            this.gridSizeX = k - this.minGridX + 1;
            this.minGridY = this.gridY(i) - 1;
            int l = this.gridY(i + j) + 1;
            int m = l - this.minGridY + 1;
            this.minGridZ = this.gridZ(chunkPos.getMinBlockZ()) - 1;
            int n = this.gridZ(chunkPos.getMaxBlockZ()) + 1;
            this.gridSizeZ = n - this.minGridZ + 1;
            int o = this.gridSizeX * m * this.gridSizeZ;
            this.aquiferCache = new FluidStatus[o];
            this.aquiferLocationCache = new long[o];
            Arrays.fill(this.aquiferLocationCache, Long.MAX_VALUE);
        }

        private int getIndex(int i, int j, int k) {
            int l = i - this.minGridX;
            int m = j - this.minGridY;
            int n = k - this.minGridZ;
            return (m * this.gridSizeZ + n) * this.gridSizeX + l;
        }

        @Nullable
        public BlockState computeSubstance(int i, int j, int k, double d, double e) {
            if (d <= -64.0) {
                return this.globalFluidPicker.computeFluid(i, j, k).at(j);
            } else {
                if (e <= 0.0) {
                    FluidStatus fluidStatus = this.globalFluidPicker.computeFluid(i, j, k);
                    double vb;
                    BlockState blockState2;
                    boolean bl2;
                    if (fluidStatus.at(j).is(Blocks.LAVA)) {
                        blockState2 = Blocks.LAVA.defaultBlockState();
                        vb = 0.0;
                        bl2 = false;
                    } else {
                        int l = Math.floorDiv(i - 5, 16);
                        int m = Math.floorDiv(j + 1, 12);
                        int n = Math.floorDiv(k - 5, 16);
                        int o = Integer.MAX_VALUE;
                        int p = Integer.MAX_VALUE;
                        int q = Integer.MAX_VALUE;
                        long r = 0L;
                        long s = 0L;
                        long t = 0L;
                        int u = 0;

                        while(true) {
                            if (u > 1) {
                                FluidStatus fluidStatus2 = this.getAquiferStatus(r);
                                FluidStatus fluidStatus3 = this.getAquiferStatus(s);
                                FluidStatus fluidStatus4 = this.getAquiferStatus(t);
                                double g = this.similarity(o, p);
                                double h = this.similarity(o, q);
                                double ib = this.similarity(p, q);
                                bl2 = g > 0.0;
                                if (fluidStatus2.at(j).is(Blocks.WATER) && this.globalFluidPicker.computeFluid(i, j - 1, k).at(j - 1).is(Blocks.LAVA)) {
                                    vb = 1.0;
                                } else if (g > -1.0) {
                                    double kb = 1.0 + (this.barrierNoise.getValue((double)i, (double)j, (double)k) + 0.05) / 4.0;
                                    double lb = this.calculatePressure(j, kb, fluidStatus2, fluidStatus3);
                                    double mb = this.calculatePressure(j, kb, fluidStatus2, fluidStatus4);
                                    double nb = this.calculatePressure(j, kb, fluidStatus3, fluidStatus4);
                                    double ob = Math.max(0.0, g);
                                    double pb = Math.max(0.0, h);
                                    double qb = Math.max(0.0, ib);
                                    double rb = 2.0 * ob * Math.max(lb, Math.max(mb * pb, nb * qb));
                                    float sb = 0.5F;
                                    if (j <= fluidStatus2.fluidLevel && j <= fluidStatus3.fluidLevel && fluidStatus2.fluidLevel != fluidStatus3.fluidLevel && Math.abs(this.barrierNoise.getValue((double)((float)i * 0.5F), (double)((float)j * 0.5F), (double)((float)k * 0.5F))) < 0.3) {
                                        vb = 1.0;
                                    } else {
                                        vb = Math.max(0.0, rb);
                                    }
                                } else {
                                    vb = 0.0;
                                }

                                blockState2 = fluidStatus2.at(j);
                                break;
                            }

                            for(int v = -1; v <= 1; ++v) {
                                for(int w = 0; w <= 1; ++w) {
                                    int x = l + u;
                                    int y = m + v;
                                    int z = n + w;
                                    int ab = this.getIndex(x, y, z);
                                    long bb = this.aquiferLocationCache[ab];
                                    long db;
                                    if (bb != Long.MAX_VALUE) {
                                        db = bb;
                                    } else {
                                        RandomSource randomSource = this.positionalRandomFactory.at(x, y, z);
                                        db = BlockPos.asLong(x * 16 + randomSource.nextInt(10), y * 12 + randomSource.nextInt(9), z * 16 + randomSource.nextInt(10));
                                        this.aquiferLocationCache[ab] = db;
                                    }

                                    int eb = BlockPos.getX(db) - i;
                                    int fb = BlockPos.getY(db) - j;
                                    int gb = BlockPos.getZ(db) - k;
                                    int hb = eb * eb + fb * fb + gb * gb;
                                    if (o >= hb) {
                                        t = s;
                                        s = r;
                                        r = db;
                                        q = p;
                                        p = o;
                                        o = hb;
                                    } else if (p >= hb) {
                                        t = s;
                                        s = db;
                                        q = p;
                                        p = hb;
                                    } else if (q >= hb) {
                                        t = db;
                                        q = hb;
                                    }
                                }
                            }

                            ++u;
                        }
                    }

                    if (e + vb <= 0.0) {
                        this.shouldScheduleFluidUpdate = bl2;
                        return blockState2;
                    }
                }

                this.shouldScheduleFluidUpdate = false;
                return null;
            }
        }

        public boolean shouldScheduleFluidUpdate() {
            return this.shouldScheduleFluidUpdate;
        }

        private double similarity(int i, int j) {
            double d = 25.0;
            return 1.0 - (double)Math.abs(j - i) / 25.0;
        }

        private double calculatePressure(int i, double d, FluidStatus fluidStatus, FluidStatus fluidStatus2) {
            BlockState blockState = fluidStatus.at(i);
            BlockState blockState2 = fluidStatus2.at(i);
            if ((!blockState.is(Blocks.LAVA) || !blockState2.is(Blocks.WATER)) && (!blockState.is(Blocks.WATER) || !blockState2.is(Blocks.LAVA))) {
                int j = Math.abs(fluidStatus.fluidLevel - fluidStatus2.fluidLevel);
                double e = 0.5 * (double)(fluidStatus.fluidLevel + fluidStatus2.fluidLevel);
                double f = Math.abs(e - (double)i - 0.5);
                return 0.5 * (double)j * d - f;
            } else {
                return 1.0;
            }
        }

        private int gridX(int i) {
            return Math.floorDiv(i, 16);
        }

        private int gridY(int i) {
            return Math.floorDiv(i, 12);
        }

        private int gridZ(int i) {
            return Math.floorDiv(i, 16);
        }

        private FluidStatus getAquiferStatus(long l) {
            int i = BlockPos.getX(l);
            int j = BlockPos.getY(l);
            int k = BlockPos.getZ(l);
            int m = this.gridX(i);
            int n = this.gridY(j);
            int o = this.gridZ(k);
            int p = this.getIndex(m, n, o);
            FluidStatus fluidStatus = this.aquiferCache[p];
            if (fluidStatus != null) {
                return fluidStatus;
            } else {
                FluidStatus fluidStatus2 = this.computeFluid(i, j, k);
                this.aquiferCache[p] = fluidStatus2;
                return fluidStatus2;
            }
        }

        public FluidStatus computeFluid(int i, int j, int k) {
            FluidStatus fluidStatus = this.globalFluidPicker.computeFluid(i, j, k);
            int l = Integer.MAX_VALUE;
            int m = j + 6;
            boolean bl = false;
            int[][] var8 = SURFACE_SAMPLING_OFFSETS_IN_CHUNKS;
            int var9 = var8.length;

            int t;
            int v;
            for(t = 0; t < var9; ++t) {
                int[] is = var8[t];
                v = i + SectionPos.sectionToBlockCoord(is[0]);
                int o = k + SectionPos.sectionToBlockCoord(is[1]);
                int p = this.sampler.getPreliminarySurfaceLevel(v, o, this.noiseChunk.terrainInfoWide(this.sampler, QuartPos.fromBlock(v), QuartPos.fromBlock(o)));
                int q = p + 8;
                boolean bl2 = is[0] == 0 && is[1] == 0;
                boolean bl3 = m > q;
                if (bl3 || bl2) {
                    FluidStatus fluidStatus2 = this.globalFluidPicker.computeFluid(v, q, o);
                    if (!fluidStatus2.at(q).isAir()) {
                        if (bl2) {
                            bl = true;
                        }

                        if (bl3) {
                            return fluidStatus2;
                        }
                    }
                }

                l = Math.min(l, p);
            }

            int r = j - 6;
            if (r > l) {
                return fluidStatus;
            } else {
                int s = true;
                t = Math.floorDiv(i, 64);
                int u = Math.floorDiv(j, 40);
                v = Math.floorDiv(k, 64);
                int w = true;
                int x = true;
                double d = this.waterLevelNoise.getValue((double)t, (double)u / 1.4, (double)v) * 50.0 + -20.0;
                int y = u * 40 + 20;
                if (bl && y >= l - 30 && y < fluidStatus.fluidLevel) {
                    if (d > -12.0) {
                        return fluidStatus;
                    }

                    if (d > -20.0) {
                        return new FluidStatus(l - 12 + (int)d, Blocks.WATER.defaultBlockState());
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

                int z = y + Mth.floor(d);
                int ab = Math.min(l, z);
                boolean bl4 = false;
                if (y == -20 && !bl) {
                    double e = this.lavaNoise.getValue((double)t, (double)u / 1.4, (double)v);
                    bl4 = Math.abs(e) > 0.2199999988079071;
                }

                return new FluidStatus(ab, bl4 ? Blocks.LAVA.defaultBlockState() : fluidStatus.fluidType);
            }
        }
    }

    public interface FluidPicker {
        FluidStatus computeFluid(int var1, int var2, int var3);
    }

    public static final class FluidStatus {
        final int fluidLevel;
        final BlockState fluidType;

        public FluidStatus(int i, BlockState blockState) {
            this.fluidLevel = i;
            this.fluidType = blockState;
        }

        public BlockState at(int i) {
            return i < this.fluidLevel ? this.fluidType : Blocks.AIR.defaultBlockState();
        }
    }
}

