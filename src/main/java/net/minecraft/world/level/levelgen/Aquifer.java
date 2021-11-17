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
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import org.apache.commons.lang3.mutable.MutableDouble;

public interface Aquifer {
    static Aquifer create(NoiseChunk noiseChunk, ChunkPos chunkPos, NormalNoise normalNoise, NormalNoise normalNoise2, NormalNoise normalNoise3, NormalNoise normalNoise4, PositionalRandomFactory positionalRandomFactory, NoiseSampler noiseSampler, int i, int j, FluidPicker fluidPicker) {
        return new NoiseBasedAquifer(noiseChunk, chunkPos, normalNoise, normalNoise2, normalNoise3, normalNoise4, positionalRandomFactory, noiseSampler, i, j, fluidPicker);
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
        private static final int MAX_REASONABLE_DISTANCE_TO_AQUIFER_CENTER = 11;
        private static final double FLOWING_UPDATE_SIMULARITY = similarity(Mth.square(10), Mth.square(12));
        private final NoiseChunk noiseChunk;
        private final NormalNoise barrierNoise;
        private final NormalNoise fluidLevelFloodednessNoise;
        private final NormalNoise fluidLevelSpreadNoise;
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
        private static final int[][] SURFACE_SAMPLING_OFFSETS_IN_CHUNKS = new int[][]{{-2, -1}, {-1, -1}, {0, -1}, {1, -1}, {-3, 0}, {-2, 0}, {-1, 0}, {0, 0}, {1, 0}, {-2, 1}, {-1, 1}, {0, 1}, {1, 1}};

        NoiseBasedAquifer(NoiseChunk noiseChunk, ChunkPos chunkPos, NormalNoise normalNoise, NormalNoise normalNoise2, NormalNoise normalNoise3, NormalNoise normalNoise4, PositionalRandomFactory positionalRandomFactory, NoiseSampler noiseSampler, int i, int j, FluidPicker fluidPicker) {
            this.noiseChunk = noiseChunk;
            this.barrierNoise = normalNoise;
            this.fluidLevelFloodednessNoise = normalNoise2;
            this.fluidLevelSpreadNoise = normalNoise3;
            this.lavaNoise = normalNoise4;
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
                    double sb;
                    BlockState blockState2;
                    boolean bl2;
                    if (fluidStatus.at(j).is(Blocks.LAVA)) {
                        blockState2 = Blocks.LAVA.defaultBlockState();
                        sb = 0.0;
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
                                double g = similarity(o, p);
                                double h = similarity(o, q);
                                double ib = similarity(p, q);
                                bl2 = g >= FLOWING_UPDATE_SIMULARITY;
                                if (fluidStatus2.at(j).is(Blocks.WATER) && this.globalFluidPicker.computeFluid(i, j - 1, k).at(j - 1).is(Blocks.LAVA)) {
                                    sb = 1.0;
                                } else if (g > -1.0) {
                                    MutableDouble mutableDouble = new MutableDouble(Double.NaN);
                                    double kb = this.calculatePressure(i, j, k, mutableDouble, fluidStatus2, fluidStatus3);
                                    double lb = this.calculatePressure(i, j, k, mutableDouble, fluidStatus2, fluidStatus4);
                                    double mb = this.calculatePressure(i, j, k, mutableDouble, fluidStatus3, fluidStatus4);
                                    double nb = Math.max(0.0, g);
                                    double ob = Math.max(0.0, h);
                                    double pb = Math.max(0.0, ib);
                                    double qb = 2.0 * nb * Math.max(kb, Math.max(lb * ob, mb * pb));
                                    sb = Math.max(0.0, qb);
                                } else {
                                    sb = 0.0;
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

                    if (e + sb <= 0.0) {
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

        private static double similarity(int i, int j) {
            double d = 25.0;
            return 1.0 - (double)Math.abs(j - i) / 25.0;
        }

        private double calculatePressure(int i, int j, int k, MutableDouble mutableDouble, FluidStatus fluidStatus, FluidStatus fluidStatus2) {
            BlockState blockState = fluidStatus.at(j);
            BlockState blockState2 = fluidStatus2.at(j);
            if (blockState.is(Blocks.LAVA) && blockState2.is(Blocks.WATER) || blockState.is(Blocks.WATER) && blockState2.is(Blocks.LAVA)) {
                return 1.0;
            } else {
                int l = Math.abs(fluidStatus.fluidLevel - fluidStatus2.fluidLevel);
                if (l == 0) {
                    return 0.0;
                } else {
                    double d = 0.5 * (double)(fluidStatus.fluidLevel + fluidStatus2.fluidLevel);
                    double e = (double)j + 0.5 - d;
                    double f = (double)l / 2.0;
                    double g = 0.0;
                    double h = 2.5;
                    double m = 1.5;
                    double n = 3.0;
                    double o = 10.0;
                    double p = 3.0;
                    double q = f - Math.abs(e);
                    double x;
                    double w;
                    if (e > 0.0) {
                        x = 0.0 + q;
                        if (x > 0.0) {
                            w = x / 1.5;
                        } else {
                            w = x / 2.5;
                        }
                    } else {
                        x = 3.0 + q;
                        if (x > 0.0) {
                            w = x / 3.0;
                        } else {
                            w = x / 10.0;
                        }
                    }

                    if (!(w < -2.0) && !(w > 2.0)) {
                        x = mutableDouble.getValue();
                        if (Double.isNaN(x)) {
                            double y = 0.5;
                            double z = this.barrierNoise.getValue((double)i, (double)j * 0.5, (double)k);
                            mutableDouble.setValue(z);
                            return z + w;
                        } else {
                            return x + w;
                        }
                    } else {
                        return w;
                    }
                }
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
            int m = j + 12;
            int n = j - 12;
            boolean bl = false;
            int[][] var9 = SURFACE_SAMPLING_OFFSETS_IN_CHUNKS;
            int var10 = var9.length;

            for(int var11 = 0; var11 < var10; ++var11) {
                int[] is = var9[var11];
                int o = i + SectionPos.sectionToBlockCoord(is[0]);
                int p = k + SectionPos.sectionToBlockCoord(is[1]);
                int q = this.sampler.getPreliminarySurfaceLevel(o, p, this.noiseChunk.terrainInfoWide(this.sampler, QuartPos.fromBlock(o), QuartPos.fromBlock(p)));
                int r = q + 8;
                boolean bl2 = is[0] == 0 && is[1] == 0;
                if (bl2 && n > r) {
                    return fluidStatus;
                }

                boolean bl3 = m > r;
                if (bl3 || bl2) {
                    FluidStatus fluidStatus2 = this.globalFluidPicker.computeFluid(o, r, p);
                    if (!fluidStatus2.at(r).isAir()) {
                        if (bl2) {
                            bl = true;
                        }

                        if (bl3) {
                            return fluidStatus2;
                        }
                    }
                }

                l = Math.min(l, q);
            }

            int s = l + 8 - j;
            int t = true;
            double d = bl ? Mth.clampedMap((double)s, 0.0, 64.0, 1.0, 0.0) : 0.0;
            double e = 0.67;
            double f = Mth.clamp(this.fluidLevelFloodednessNoise.getValue((double)i, (double)j * 0.67, (double)k), -1.0, 1.0);
            double g = Mth.map(d, 1.0, 0.0, -0.3, 0.8);
            if (f > g) {
                return fluidStatus;
            } else {
                double h = Mth.map(d, 1.0, 0.0, -0.8, 0.4);
                if (f <= h) {
                    return new FluidStatus(DimensionType.WAY_BELOW_MIN_Y, fluidStatus.fluidType);
                } else {
                    int u = true;
                    int v = true;
                    int w = Math.floorDiv(i, 16);
                    int x = Math.floorDiv(j, 40);
                    int y = Math.floorDiv(k, 16);
                    int z = x * 40 + 20;
                    int ab = true;
                    double bb = this.fluidLevelSpreadNoise.getValue((double)w, (double)x / 1.4, (double)y) * 10.0;
                    int cb = Mth.quantize(bb, 3);
                    int db = z + cb;
                    int eb = Math.min(l, db);
                    BlockState blockState = this.getFluidType(i, j, k, fluidStatus, db);
                    return new FluidStatus(eb, blockState);
                }
            }
        }

        private BlockState getFluidType(int i, int j, int k, FluidStatus fluidStatus, int l) {
            if (l <= -10) {
                int m = true;
                int n = true;
                int o = Math.floorDiv(i, 64);
                int p = Math.floorDiv(j, 40);
                int q = Math.floorDiv(k, 64);
                double d = this.lavaNoise.getValue((double)o, (double)p, (double)q);
                if (Math.abs(d) > 0.3) {
                    return Blocks.LAVA.defaultBlockState();
                }
            }

            return fluidStatus.fluidType;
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

