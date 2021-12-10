package net.minecraft.world.level.levelgen;

import java.util.Arrays;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import org.apache.commons.lang3.mutable.MutableDouble;

/**
 * Aquifers are responsible for non-sea level fluids found in terrain generation, but also managing that different aquifers don't intersect with each other in ways that would create undesirable fluid placement.
 * The aquifer interface itself is a modifier on a per-block basis. It computes a block state to be placed for each position in the world.
 * <p>
 * Aquifers work by first partitioning a single chunk into a low resolution grid. They then generate, via various noise layers, an {@link NoiseBasedAquifer.AquiferStatus} at each grid point.
 * At each point, the grid cell containing that point is calculated, and then of the eight grid corners, the three closest aquifers are found, by square euclidean distance.
 * Borders between aquifers are created by comparing nearby aquifers to see if the given point is near-equidistant from them, indicating a border if so, or fluid/air depending on the aquifer height if not.
 */
public interface Aquifer {
    /**
     * Creates a standard noise based aquifer. This aquifer will place liquid (both water and lava), air, and stone as described above.
     */
    static Aquifer create(
        NoiseChunk chunk,
        ChunkPos chunkPos,
        NormalNoise barrierNoise,
        NormalNoise fluidLevelFloodedNoise,
        NormalNoise fluidLevelSpreadNoise,
        NormalNoise lavaNoise,
        PositionalRandomFactory positionalRandomFactory,
        int minY,
        int height,
        Aquifer.FluidPicker globalFluidPicker
    ) {
        return new Aquifer.NoiseBasedAquifer(
            chunk, chunkPos, barrierNoise, fluidLevelFloodedNoise, fluidLevelSpreadNoise, lavaNoise, positionalRandomFactory, minY, height, globalFluidPicker
        );
    }

    /**
     * reates a disabled, or no-op aquifer. This will fill any open areas below sea level with the default fluid.
     */
    static Aquifer createDisabled(final Aquifer.FluidPicker defaultFluid) {
        return new Aquifer() {
            @Nullable
            @Override
            public BlockState computeSubstance(int i, int j, int k, double d, double e) {
                return e > 0.0 ? null : defaultFluid.computeFluid(i, j, k).at(j);
            }

            @Override
            public boolean shouldScheduleFluidUpdate() {
                return false;
            }
        };
    }

    @Nullable
    BlockState computeSubstance(int i, int j, int k, double d, double e);

    /**
     * Returns {@code true} if there should be a fluid update scheduled - due to a fluid block being placed in a possibly unsteady position - at the last position passed into {@link #computeState}.
     * This <strong>must</strong> be invoked only after {@link #computeState}, and will be using the same parameters as that method.
     */
    boolean shouldScheduleFluidUpdate();

    interface FluidPicker {
        Aquifer.FluidStatus computeFluid(int x, int y, int z);
    }

    final class FluidStatus {
        /**
         * The y height of the aquifer.
         */
        final int fluidLevel;
        /**
         * The fluid state the aquifer is filled with.
         */
        final BlockState fluidType;

        public FluidStatus(int fluidLevel, BlockState fluidType) {
            this.fluidLevel = fluidLevel;
            this.fluidType = fluidType;
        }

        public BlockState at(int i) {
            return i < this.fluidLevel ? this.fluidType : Blocks.AIR.defaultBlockState();
        }
    }

    class NoiseBasedAquifer implements Aquifer, Aquifer.FluidPicker {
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
        private final Aquifer.FluidStatus[] aquiferCache;
        private final long[] aquiferLocationCache;
        private final Aquifer.FluidPicker globalFluidPicker;
        private boolean shouldScheduleFluidUpdate;
        private final int minGridX;
        private final int minGridY;
        private final int minGridZ;
        private final int gridSizeX;
        private final int gridSizeZ;
        private static final int[][] SURFACE_SAMPLING_OFFSETS_IN_CHUNKS = new int[][]{
            {-2, -1}, {-1, -1}, {0, -1}, {1, -1}, {-3, 0}, {-2, 0}, {-1, 0}, {0, 0}, {1, 0}, {-2, 1}, {-1, 1}, {0, 1}, {1, 1}
        };

        NoiseBasedAquifer(
            NoiseChunk noiseChunk,
            ChunkPos pos,
            NormalNoise barrierNoise,
            NormalNoise fluidLevelFloodedNoise,
            NormalNoise fluidLevelSpreadNoise,
            NormalNoise lavaNoise,
            PositionalRandomFactory positionalRandomFactory,
            int minY,
            int height,
            Aquifer.FluidPicker globalFluidPicker
        ) {
            this.noiseChunk = noiseChunk;
            this.barrierNoise = barrierNoise;
            this.fluidLevelFloodednessNoise = fluidLevelFloodedNoise;
            this.fluidLevelSpreadNoise = fluidLevelSpreadNoise;
            this.lavaNoise = lavaNoise;
            this.positionalRandomFactory = positionalRandomFactory;
            this.minGridX = this.gridX(pos.getMinBlockX()) - 1;
            this.globalFluidPicker = globalFluidPicker;
            int i = this.gridX(pos.getMaxBlockX()) + 1;
            this.gridSizeX = i - this.minGridX + 1;
            this.minGridY = this.gridY(minY) - 1;
            int j = this.gridY(minY + height) + 1;
            int k = j - this.minGridY + 1;
            this.minGridZ = this.gridZ(pos.getMinBlockZ()) - 1;
            int l = this.gridZ(pos.getMaxBlockZ()) + 1;
            this.gridSizeZ = l - this.minGridZ + 1;
            int m = this.gridSizeX * k * this.gridSizeZ;
            this.aquiferCache = new Aquifer.FluidStatus[m];
            this.aquiferLocationCache = new long[m];
            Arrays.fill(this.aquiferLocationCache, Long.MAX_VALUE);
        }

        /**
         * @return A cache index based on grid positions.
         */
        private int getIndex(int gridX, int gridY, int gridZ) {
            int i = gridX - this.minGridX;
            int j = gridY - this.minGridY;
            int k = gridZ - this.minGridZ;
            return (j * this.gridSizeZ + k) * this.gridSizeX + i;
        }

        @Nullable
        @Override
        public BlockState computeSubstance(int i, int j, int k, double d, double e) {
            if (d <= -64.0) {
                return this.globalFluidPicker.computeFluid(i, j, k).at(j);
            }

            if (e <= 0.0) {
                Aquifer.FluidStatus fluidStatus = this.globalFluidPicker.computeFluid(i, j, k);
                double f;
                BlockState blockState;
                boolean bl;
                if (fluidStatus.at(j).is(Blocks.LAVA)) {
                    blockState = Blocks.LAVA.defaultBlockState();
                    f = 0.0;
                    bl = false;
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

                    for (int u = 0; u <= 1; u++) {
                        for (int v = -1; v <= 1; v++) {
                            for (int w = 0; w <= 1; w++) {
                                int x = l + u;
                                int y = m + v;
                                int z = n + w;
                                int ab = this.getIndex(x, y, z);
                                long bb = this.aquiferLocationCache[ab];
                                long cb;
                                if (bb != Long.MAX_VALUE) {
                                    cb = bb;
                                } else {
                                    RandomSource randomSource = this.positionalRandomFactory.at(x, y, z);
                                    cb = BlockPos.asLong(x * 16 + randomSource.nextInt(10), y * 12 + randomSource.nextInt(9), z * 16 + randomSource.nextInt(10));
                                    this.aquiferLocationCache[ab] = cb;
                                }

                                int eb = BlockPos.getX(cb) - i;
                                int fb = BlockPos.getY(cb) - j;
                                int gb = BlockPos.getZ(cb) - k;
                                int hb = eb * eb + fb * fb + gb * gb;
                                if (o >= hb) {
                                    t = s;
                                    s = r;
                                    r = cb;
                                    q = p;
                                    p = o;
                                    o = hb;
                                } else if (p >= hb) {
                                    t = s;
                                    s = cb;
                                    q = p;
                                    p = hb;
                                } else if (q >= hb) {
                                    t = cb;
                                    q = hb;
                                }
                            }
                        }
                    }

                    Aquifer.FluidStatus fluidStatus2 = this.getAquiferStatus(r);
                    Aquifer.FluidStatus fluidStatus3 = this.getAquiferStatus(s);
                    Aquifer.FluidStatus fluidStatus4 = this.getAquiferStatus(t);
                    double g = similarity(o, p);
                    double h = similarity(o, q);
                    double ib = similarity(p, q);
                    bl = g >= FLOWING_UPDATE_SIMULARITY;
                    if (fluidStatus2.at(j).is(Blocks.WATER) && this.globalFluidPicker.computeFluid(i, j - 1, k).at(j - 1).is(Blocks.LAVA)) {
                        f = 1.0;
                    } else if (g > -1.0) {
                        MutableDouble mutableDouble = new MutableDouble(Double.NaN);
                        double kb = this.calculatePressure(i, j, k, mutableDouble, fluidStatus2, fluidStatus3);
                        double lb = this.calculatePressure(i, j, k, mutableDouble, fluidStatus2, fluidStatus4);
                        double mb = this.calculatePressure(i, j, k, mutableDouble, fluidStatus3, fluidStatus4);
                        double nb = Math.max(0.0, g);
                        double ob = Math.max(0.0, h);
                        double pb = Math.max(0.0, ib);
                        double qb = 2.0 * nb * Math.max(kb, Math.max(lb * ob, mb * pb));
                        f = Math.max(0.0, qb);
                    } else {
                        f = 0.0;
                    }

                    blockState = fluidStatus2.at(j);
                }

                if (e + f <= 0.0) {
                    this.shouldScheduleFluidUpdate = bl;
                    return blockState;
                }
            }

            this.shouldScheduleFluidUpdate = false;
            return null;
        }

        /**
         * Returns {@code true} if there should be a fluid update scheduled - due to a fluid block being placed in a possibly unsteady position - at the last position passed into {@link #computeState}.
         * This <strong>must</strong> be invoked only after {@link #computeState}, and will be using the same parameters as that method.
         */
        @Override
        public boolean shouldScheduleFluidUpdate() {
            return this.shouldScheduleFluidUpdate;
        }

        /**
         * Compares two distances (between aquifers).
         * @return {@code 1.0} if the distances are equal, and returns smaller values the more different in absolute value the two distances are.
         */
        private static double similarity(int firstDistance, int secondDistance) {
            double d = 25.0;
            return 1.0 - Math.abs(secondDistance - firstDistance) / 25.0;
        }

        private double calculatePressure(int i, int j, int k, MutableDouble mutableDouble, Aquifer.FluidStatus fluidStatus, Aquifer.FluidStatus fluidStatus2) {
            BlockState blockState = fluidStatus.at(j);
            BlockState blockState2 = fluidStatus2.at(j);
            if ((!blockState.is(Blocks.LAVA) || !blockState2.is(Blocks.WATER)) && (!blockState.is(Blocks.WATER) || !blockState2.is(Blocks.LAVA))) {
                int l = Math.abs(fluidStatus.fluidLevel - fluidStatus2.fluidLevel);
                if (l == 0) {
                    return 0.0;
                }

                double d = 0.5 * (fluidStatus.fluidLevel + fluidStatus2.fluidLevel);
                double e = j + 0.5 - d;
                double f = l / 2.0;
                double g = 0.0;
                double h = 2.5;
                double m = 1.5;
                double n = 3.0;
                double o = 10.0;
                double p = 3.0;
                double q = f - Math.abs(e);
                double s;
                if (e > 0.0) {
                    double r = 0.0 + q;
                    if (r > 0.0) {
                        s = r / 1.5;
                    } else {
                        s = r / 2.5;
                    }
                } else {
                    double u = 3.0 + q;
                    if (u > 0.0) {
                        s = u / 3.0;
                    } else {
                        s = u / 10.0;
                    }
                }

                if (!(s < -2.0) && !(s > 2.0)) {
                    double x = mutableDouble.getValue();
                    if (Double.isNaN(x)) {
                        double y = 0.5;
                        double z = this.barrierNoise.getValue(i, j * 0.5, k);
                        mutableDouble.setValue(z);
                        return z + s;
                    } else {
                        return x + s;
                    }
                } else {
                    return s;
                }
            } else {
                return 1.0;
            }
        }

        private int gridX(int x) {
            return Math.floorDiv(x, 16);
        }

        private int gridY(int y) {
            return Math.floorDiv(y, 12);
        }

        private int gridZ(int z) {
            return Math.floorDiv(z, 16);
        }

        /**
         * Calculates the aquifer at a given location. Internally references a cache using the grid positions as an index. If the cache is not populated, computes a new aquifer at that grid location using {@link #computeFluid.
         * 
         * @param packedPos The aquifer block position, packed into a {@code long}.
         */
        private Aquifer.FluidStatus getAquiferStatus(long packedPos) {
            int i = BlockPos.getX(packedPos);
            int j = BlockPos.getY(packedPos);
            int k = BlockPos.getZ(packedPos);
            int l = this.gridX(i);
            int m = this.gridY(j);
            int n = this.gridZ(k);
            int o = this.getIndex(l, m, n);
            Aquifer.FluidStatus fluidStatus = this.aquiferCache[o];
            if (fluidStatus != null) {
                return fluidStatus;
            }

            Aquifer.FluidStatus fluidStatus2 = this.computeFluid(i, j, k);
            this.aquiferCache[o] = fluidStatus2;
            return fluidStatus2;
        }

        /**
         * Computes the aquifer which is centered at the given (x, y, z) position.
         * Aquifers are placed at a positive offset from their grid corner and so the grid corner can always be extracted from the aquifer position.
         * If the aquifer y level is above {@link #ALWAYS_USE_SEA_LEVEL_WHEN_ABOVE}, then the aquifer fluid level will be at sea level.
         * Otherwise, this queries the internal noise functions to determine both the height of the aquifer, and the fluid (either lava or water).
         */
        @Override
        public Aquifer.FluidStatus computeFluid(int x, int y, int z) {
            Aquifer.FluidStatus fluidStatus = this.globalFluidPicker.computeFluid(x, y, z);
            int i = Integer.MAX_VALUE;
            int j = y + 12;
            int k = y - 12;
            boolean bl = false;

            for (int[] is : SURFACE_SAMPLING_OFFSETS_IN_CHUNKS) {
                int l = x + SectionPos.sectionToBlockCoord(is[0]);
                int m = z + SectionPos.sectionToBlockCoord(is[1]);
                int n = this.noiseChunk.preliminarySurfaceLevel(l, m);
                int o = n + 8;
                boolean bl2 = is[0] == 0 && is[1] == 0;
                if (bl2 && k > o) {
                    return fluidStatus;
                }

                boolean bl3 = j > o;
                if (bl3 || bl2) {
                    Aquifer.FluidStatus fluidStatus2 = this.globalFluidPicker.computeFluid(l, o, m);
                    if (!fluidStatus2.at(o).isAir()) {
                        if (bl2) {
                            bl = true;
                        }

                        if (bl3) {
                            return fluidStatus2;
                        }
                    }
                }

                i = Math.min(i, n);
            }

            int p = i + 8 - y;
            int q = 64;
            double d = bl ? Mth.clampedMap(p, 0.0, 64.0, 1.0, 0.0) : 0.0;
            double e = 0.67;
            double f = Mth.clamp(this.fluidLevelFloodednessNoise.getValue(x, y * 0.67, z), -1.0, 1.0);
            double g = Mth.map(d, 1.0, 0.0, -0.3, 0.8);
            if (f > g) {
                return fluidStatus;
            }

            double h = Mth.map(d, 1.0, 0.0, -0.8, 0.4);
            if (f <= h) {
                return new Aquifer.FluidStatus(DimensionType.WAY_BELOW_MIN_Y, fluidStatus.fluidType);
            }

            int r = 16;
            int s = 40;
            int t = Math.floorDiv(x, 16);
            int u = Math.floorDiv(y, 40);
            int v = Math.floorDiv(z, 16);
            int w = u * 40 + 20;
            int ab = 10;
            double bb = this.fluidLevelSpreadNoise.getValue(t, u / 1.4, v) * 10.0;
            int cb = Mth.quantize(bb, 3);
            int db = w + cb;
            int eb = Math.min(i, db);
            BlockState blockState = this.getFluidType(x, y, z, fluidStatus, db);
            return new Aquifer.FluidStatus(eb, blockState);
        }

        private BlockState getFluidType(int i, int j, int k, Aquifer.FluidStatus fluidStatus, int l) {
            if (l <= -10) {
                int m = 64;
                int n = 40;
                int o = Math.floorDiv(i, 64);
                int p = Math.floorDiv(j, 40);
                int q = Math.floorDiv(k, 64);
                double d = this.lavaNoise.getValue(o, p, q);
                if (Math.abs(d) > 0.3) {
                    return Blocks.LAVA.defaultBlockState();
                }
            }

            return fluidStatus.fluidType;
        }
    }
}

