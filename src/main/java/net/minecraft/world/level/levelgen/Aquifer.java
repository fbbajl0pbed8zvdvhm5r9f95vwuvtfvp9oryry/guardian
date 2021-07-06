package net.minecraft.world.level.levelgen;

import java.util.Arrays;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

/**
 * Aquifers are responsible for non-sea level fluids found in terrain generation, but also managing that different aquifers don't intersect with each other in ways that would create undesirable fluid placement.
 * The aquifer interface itself is a modifier on a per-block basis. It computes a block state to be placed for each position in the world.
 * <p>
 * Aquifers work by first partitioning a single chunk into a low resolution grid. They then generate, via various noise layers, an {@link NoiseBasedAquifer.AquiferStatus} at each grid point.
 * At each point, the grid cell containing that point is calculated, and then of the eight grid corners, the three closest aquifers are found, by square euclidean distance.
 * Borders between aquifers are created by comparing nearby aquifers to see if the given point is near-equidistant from them, indicating a border if so, or fluid/air depending on the aquifer height if not.
 */
public interface Aquifer {
    int ALWAYS_LAVA_AT_OR_BELOW_Y_INDEX = 9;
    int ALWAYS_USE_SEA_LEVEL_WHEN_ABOVE = 30;

    /**
     * Creates a standard noise based aquifer. This aquifer will place liquid (both water and lava), air, and stone as described above.
     */
    static Aquifer create(
        ChunkPos chunkPos,
        NormalNoise barrierNoise,
        NormalNoise waterLevelNoise,
        NormalNoise lavaNoise,
        NoiseGeneratorSettings noiseGeneratorSettings,
        NoiseSampler sampler,
        int minY,
        int height
    ) {
        return new Aquifer.NoiseBasedAquifer(chunkPos, barrierNoise, waterLevelNoise, lavaNoise, noiseGeneratorSettings, sampler, minY, height);
    }

    /**
     * Creates a disabled, or no-op aquifer. This will fill any open areas below sea level with the default fluid.
     */
    static Aquifer createDisabled(final int seaLevel, final BlockState defaultFluid) {
        return new Aquifer() {
            @Override
            public BlockState computeState(BaseStoneSource stoneSource, int x, int y, int z, double noise) {
                if (noise > 0.0) {
                    return stoneSource.getBaseBlock(x, y, z);
                } else {
                    return y >= seaLevel ? Blocks.AIR.defaultBlockState() : defaultFluid;
                }
            }

            @Override
            public boolean shouldScheduleFluidUpdate() {
                return false;
            }
        };
    }

    /**
     * Computes the state to be placed at a given (x, y, z) position in the world.
     * 
     * @param stoneSource The stone source used to choose solid blocks (stone) for placement.
     * @param noise The cumulative terrain density noise. Positive values indicate the position is typically filled with solid blocks, negative values indicate air or fluid.
     */
    BlockState computeState(BaseStoneSource stoneSource, int x, int y, int z, double noise);

    /**
     * Returns {@code true} if there should be a fluid update scheduled - due to a fluid block being placed in a possibly unsteady position - at the last position passed into {@link #computeState}.
     * This <strong>must</strong> be invoked only after {@link #computeState}, and will be using the same parameters as that method.
     */
    boolean shouldScheduleFluidUpdate();

    class NoiseBasedAquifer implements Aquifer {
        private static final int X_RANGE = 10;
        private static final int Y_RANGE = 9;
        private static final int Z_RANGE = 10;
        private static final int X_SEPARATION = 6;
        private static final int Y_SEPARATION = 3;
        private static final int Z_SEPARATION = 6;
        private static final int X_SPACING = 16;
        private static final int Y_SPACING = 12;
        private static final int Z_SPACING = 16;
        private final NormalNoise barrierNoise;
        private final NormalNoise waterLevelNoise;
        private final NormalNoise lavaNoise;
        private final NoiseGeneratorSettings noiseGeneratorSettings;
        private final Aquifer.NoiseBasedAquifer.AquiferStatus[] aquiferCache;
        private final long[] aquiferLocationCache;
        private boolean shouldScheduleFluidUpdate;
        private final NoiseSampler sampler;
        private final int minGridX;
        private final int minGridY;
        private final int minGridZ;
        private final int gridSizeX;
        private final int gridSizeZ;

        NoiseBasedAquifer(
            ChunkPos chunkPos,
            NormalNoise barrierNoise,
            NormalNoise waterLevelNoise,
            NormalNoise lavaNoise,
            NoiseGeneratorSettings noiseGeneratorSettings,
            NoiseSampler sampler,
            int minY,
            int height
        ) {
            this.barrierNoise = barrierNoise;
            this.waterLevelNoise = waterLevelNoise;
            this.lavaNoise = lavaNoise;
            this.noiseGeneratorSettings = noiseGeneratorSettings;
            this.sampler = sampler;
            this.minGridX = this.gridX(chunkPos.getMinBlockX()) - 1;
            int i = this.gridX(chunkPos.getMaxBlockX()) + 1;
            this.gridSizeX = i - this.minGridX + 1;
            this.minGridY = this.gridY(minY) - 1;
            int j = this.gridY(minY + height) + 1;
            int k = j - this.minGridY + 1;
            this.minGridZ = this.gridZ(chunkPos.getMinBlockZ()) - 1;
            int l = this.gridZ(chunkPos.getMaxBlockZ()) + 1;
            this.gridSizeZ = l - this.minGridZ + 1;
            int m = this.gridSizeX * k * this.gridSizeZ;
            this.aquiferCache = new Aquifer.NoiseBasedAquifer.AquiferStatus[m];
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

        /**
         * Computes the state to be placed at a given (x, y, z) position in the world.
         * 
         * @param stoneSource The stone source used to choose solid blocks (stone) for placement.
         * @param noise The cumulative terrain density noise. Positive values indicate the position is typically filled with solid blocks, negative values indicate air or fluid.
         */
        @Override
        public BlockState computeState(BaseStoneSource stoneSource, int x, int y, int z, double noise) {
            if (noise <= 0.0) {
                double d;
                BlockState blockState;
                boolean bl;
                if (this.isLavaLevel(y)) {
                    blockState = Blocks.LAVA.defaultBlockState();
                    d = 0.0;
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
                                int ab = this.getIndex(u, v, w);
                                long bb = this.aquiferLocationCache[ab];
                                long cb;
                                if (bb != Long.MAX_VALUE) {
                                    cb = bb;
                                } else {
                                    WorldgenRandom worldgenRandom = new WorldgenRandom(Mth.getSeed(u, v * 3, w) + 1L);
                                    cb = BlockPos.asLong(
                                        u * 16 + worldgenRandom.nextInt(10), v * 12 + worldgenRandom.nextInt(9), w * 16 + worldgenRandom.nextInt(10)
                                    );
                                    this.aquiferLocationCache[ab] = cb;
                                }

                                int eb = BlockPos.getX(cb) - x;
                                int fb = BlockPos.getY(cb) - y;
                                int gb = BlockPos.getZ(cb) - z;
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

                    Aquifer.NoiseBasedAquifer.AquiferStatus aquiferStatus = this.getAquiferStatus(o);
                    Aquifer.NoiseBasedAquifer.AquiferStatus aquiferStatus2 = this.getAquiferStatus(p);
                    Aquifer.NoiseBasedAquifer.AquiferStatus aquiferStatus3 = this.getAquiferStatus(q);
                    double e = this.similarity(l, m);
                    double f = this.similarity(l, n);
                    double g = this.similarity(m, n);
                    bl = e > 0.0;
                    if (aquiferStatus.fluidLevel >= y && aquiferStatus.fluidType.is(Blocks.WATER) && this.isLavaLevel(y - 1)) {
                        d = 1.0;
                    } else if (e > -1.0) {
                        double ib = 1.0 + (this.barrierNoise.getValue(x, y, z) + 0.05) / 4.0;
                        double jb = this.calculatePressure(y, ib, aquiferStatus, aquiferStatus2);
                        double kb = this.calculatePressure(y, ib, aquiferStatus, aquiferStatus3);
                        double lb = this.calculatePressure(y, ib, aquiferStatus2, aquiferStatus3);
                        double mb = Math.max(0.0, e);
                        double nb = Math.max(0.0, f);
                        double ob = Math.max(0.0, g);
                        double pb = 2.0 * mb * Math.max(jb, Math.max(kb * nb, lb * ob));
                        d = Math.max(0.0, pb);
                    } else {
                        d = 0.0;
                    }

                    blockState = y >= aquiferStatus.fluidLevel ? Blocks.AIR.defaultBlockState() : aquiferStatus.fluidType;
                }

                if (noise + d <= 0.0) {
                    this.shouldScheduleFluidUpdate = bl;
                    return blockState;
                }
            }

            this.shouldScheduleFluidUpdate = false;
            return stoneSource.getBaseBlock(x, y, z);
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
         * @return {@code true} if the provided y position is below the level under which all air blocks should be filled with lava.
         * @see #ALWAYS_LAVA_AT_OR_BELOW_Y_INDEX
         */
        private boolean isLavaLevel(int y) {
            return y - this.noiseGeneratorSettings.noiseSettings().minY() <= 9;
        }

        /**
         * Compares two distances (between aquifers).
         * @return {@code 1.0} if the distances are equal, and returns smaller values the more different in absolute value the two distances are.
         */
        private double similarity(int firstDistance, int secondDistance) {
            double d = 25.0;
            return 1.0 - Math.abs(secondDistance - firstDistance) / 25.0;
        }

        /**
         * Calculates a pressure value for an aquifer. Used when determining if there should be solid stone between two aquifers. The product of the pressure and similarity determines if stone should be placed.
         */
        private double calculatePressure(
            int y, double barrierNoiseValue, Aquifer.NoiseBasedAquifer.AquiferStatus firstAquifer, Aquifer.NoiseBasedAquifer.AquiferStatus secondAquifer
        ) {
            if (y <= firstAquifer.fluidLevel && y <= secondAquifer.fluidLevel && firstAquifer.fluidType != secondAquifer.fluidType) {
                return 1.0;
            }

            int i = Math.abs(firstAquifer.fluidLevel - secondAquifer.fluidLevel);
            double d = 0.5 * (firstAquifer.fluidLevel + secondAquifer.fluidLevel);
            double e = Math.abs(d - y - 0.5);
            return 0.5 * i * barrierNoiseValue - e;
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
         * Calculates the aquifer at a given location. Internally references a cache using the grid positions as an index. If the cache is not populated, computes a new aquifer at that grid location using {@link #computeAquifer}.
         * 
         * @param packedPos The aquifer block position, packed into a {@code long}.
         */
        private Aquifer.NoiseBasedAquifer.AquiferStatus getAquiferStatus(long packedPos) {
            int i = BlockPos.getX(packedPos);
            int j = BlockPos.getY(packedPos);
            int k = BlockPos.getZ(packedPos);
            int l = this.gridX(i);
            int m = this.gridY(j);
            int n = this.gridZ(k);
            int o = this.getIndex(l, m, n);
            Aquifer.NoiseBasedAquifer.AquiferStatus aquiferStatus = this.aquiferCache[o];
            if (aquiferStatus != null) {
                return aquiferStatus;
            }

            Aquifer.NoiseBasedAquifer.AquiferStatus aquiferStatus2 = this.computeAquifer(i, j, k);
            this.aquiferCache[o] = aquiferStatus2;
            return aquiferStatus2;
        }

        /**
         * Computes the aquifer which is centered at the given (x, y, z) position.
         * Aquifers are placed at a positive offset from their grid corner and so the grid corner can always be extracted from the aquifer position.
         * If the aquifer y level is above {@link #ALWAYS_USE_SEA_LEVEL_WHEN_ABOVE}, then the aquifer fluid level will be at sea level.
         * Otherwise, this queries the internal noise functions to determine both the height of the aquifer, and the fluid (either lava or water).
         */
        private Aquifer.NoiseBasedAquifer.AquiferStatus computeAquifer(int x, int y, int z) {
            int i = this.noiseGeneratorSettings.seaLevel();
            if (y > 30) {
                return new Aquifer.NoiseBasedAquifer.AquiferStatus(i, Blocks.WATER.defaultBlockState());
            }

            int j = 64;
            int k = -10;
            int l = 40;
            double d = this.waterLevelNoise.getValue(Math.floorDiv(x, 64), Math.floorDiv(y, 40) / 1.4, Math.floorDiv(z, 64)) * 30.0 + -10.0;
            boolean bl = false;
            if (Math.abs(d) > 8.0) {
                d *= 4.0;
            }

            int m = Math.floorDiv(y, 40) * 40 + 20;
            int n = m + Mth.floor(d);
            if (m == -20) {
                double e = this.lavaNoise.getValue(Math.floorDiv(x, 64), Math.floorDiv(y, 40) / 1.4, Math.floorDiv(z, 64));
                bl = Math.abs(e) > 0.22F;
            }

            return new Aquifer.NoiseBasedAquifer.AquiferStatus(Math.min(56, n), bl ? Blocks.LAVA.defaultBlockState() : Blocks.WATER.defaultBlockState());
        }

        static final class AquiferStatus {
            /**
             * The y height of the aquifer.
             */
            final int fluidLevel;
            /**
             * The fluid state the aquifer is filled with.
             */
            final BlockState fluidType;

            public AquiferStatus(int fluidLevel, BlockState fluidState) {
                this.fluidLevel = fluidLevel;
                this.fluidType = fluidState;
            }
        }
    }
}

