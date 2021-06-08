package net.minecraft.world.level.levelgen;

import java.util.Arrays;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

public interface Aquifer {
    int ALWAYS_LAVA_AT_OR_BELOW_Y_INDEX = 9;
    int ALWAYS_USE_SEA_LEVEL_WHEN_ABOVE = 30;

    static Aquifer create(
        ChunkPos chunkPos,
        NormalNoise barrierNoise,
        NormalNoise waterLevelNoise,
        NormalNoise lavaNoise,
        NoiseGeneratorSettings noiseGeneratorSettings,
        NoiseSampler sampler,
        int i,
        int j
    ) {
        return new Aquifer.NoiseBasedAquifer(chunkPos, barrierNoise, waterLevelNoise, lavaNoise, noiseGeneratorSettings, sampler, i, j);
    }

    static Aquifer createDisabled(final int seaLevel, final BlockState defaultFluid) {
        return new Aquifer() {
            @Override
            public BlockState computeState(BaseStoneSource stoneSource, int x, int y, int z, double d) {
                if (d > 0.0) {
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

    BlockState computeState(BaseStoneSource stoneSource, int x, int y, int z, double d);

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
            int i,
            int j
        ) {
            this.barrierNoise = barrierNoise;
            this.waterLevelNoise = waterLevelNoise;
            this.lavaNoise = lavaNoise;
            this.noiseGeneratorSettings = noiseGeneratorSettings;
            this.sampler = sampler;
            this.minGridX = this.gridX(chunkPos.getMinBlockX()) - 1;
            int k = this.gridX(chunkPos.getMaxBlockX()) + 1;
            this.gridSizeX = k - this.minGridX + 1;
            this.minGridY = this.gridY(i) - 1;
            int l = this.gridY(i + j) + 1;
            int m = l - this.minGridY + 1;
            this.minGridZ = this.gridZ(chunkPos.getMinBlockZ()) - 1;
            int n = this.gridZ(chunkPos.getMaxBlockZ()) + 1;
            this.gridSizeZ = n - this.minGridZ + 1;
            int o = this.gridSizeX * m * this.gridSizeZ;
            this.aquiferCache = new Aquifer.NoiseBasedAquifer.AquiferStatus[o];
            this.aquiferLocationCache = new long[o];
            Arrays.fill(this.aquiferLocationCache, Long.MAX_VALUE);
        }

        private int getIndex(int x, int y, int z) {
            int i = x - this.minGridX;
            int j = y - this.minGridY;
            int k = z - this.minGridZ;
            return (j * this.gridSizeZ + k) * this.gridSizeX + i;
        }

        @Override
        public BlockState computeState(BaseStoneSource stoneSource, int x, int y, int z, double d) {
            if (d <= 0.0) {
                double e;
                BlockState blockState;
                boolean bl;
                if (this.isLavaLevel(y)) {
                    blockState = Blocks.LAVA.defaultBlockState();
                    e = 0.0;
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
                    double f = this.similarity(l, m);
                    double g = this.similarity(l, n);
                    double h = this.similarity(m, n);
                    bl = f > 0.0;
                    if (aquiferStatus.fluidLevel >= y && aquiferStatus.fluidType.is(Blocks.WATER) && this.isLavaLevel(y - 1)) {
                        e = 1.0;
                    } else if (f > -1.0) {
                        double jb = 1.0 + (this.barrierNoise.getValue(x, y, z) + 0.05) / 4.0;
                        double kb = this.calculatePressure(y, jb, aquiferStatus, aquiferStatus2);
                        double lb = this.calculatePressure(y, jb, aquiferStatus, aquiferStatus3);
                        double mb = this.calculatePressure(y, jb, aquiferStatus2, aquiferStatus3);
                        double nb = Math.max(0.0, f);
                        double ob = Math.max(0.0, g);
                        double pb = Math.max(0.0, h);
                        double qb = 2.0 * nb * Math.max(kb, Math.max(lb * ob, mb * pb));
                        e = Math.max(0.0, qb);
                    } else {
                        e = 0.0;
                    }

                    blockState = y >= aquiferStatus.fluidLevel ? Blocks.AIR.defaultBlockState() : aquiferStatus.fluidType;
                }

                if (d + e <= 0.0) {
                    this.shouldScheduleFluidUpdate = bl;
                    return blockState;
                }
            }

            this.shouldScheduleFluidUpdate = false;
            return stoneSource.getBaseBlock(x, y, z);
        }

        @Override
        public boolean shouldScheduleFluidUpdate() {
            return this.shouldScheduleFluidUpdate;
        }

        private boolean isLavaLevel(int y) {
            return y - this.noiseGeneratorSettings.noiseSettings().minY() <= 9;
        }

        private double similarity(int i, int j) {
            double d = 25.0;
            return 1.0 - Math.abs(j - i) / 25.0;
        }

        private double calculatePressure(
            int i, double d, Aquifer.NoiseBasedAquifer.AquiferStatus aquiferStatus, Aquifer.NoiseBasedAquifer.AquiferStatus aquiferStatus2
        ) {
            if (i <= aquiferStatus.fluidLevel && i <= aquiferStatus2.fluidLevel && aquiferStatus.fluidType != aquiferStatus2.fluidType) {
                return 1.0;
            }

            int j = Math.abs(aquiferStatus.fluidLevel - aquiferStatus2.fluidLevel);
            double e = 0.5 * (aquiferStatus.fluidLevel + aquiferStatus2.fluidLevel);
            double f = Math.abs(e - i - 0.5);
            return 0.5 * j * d - f;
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

        private Aquifer.NoiseBasedAquifer.AquiferStatus getAquiferStatus(long pos) {
            int i = BlockPos.getX(pos);
            int j = BlockPos.getY(pos);
            int k = BlockPos.getZ(pos);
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
            final int fluidLevel;
            final BlockState fluidType;

            public AquiferStatus(int fluidLevel, BlockState fluidState) {
                this.fluidLevel = fluidLevel;
                this.fluidType = fluidState;
            }
        }
    }
}

