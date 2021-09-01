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
        NormalNoise normalNoise,
        NormalNoise normalNoise2,
        NormalNoise normalNoise3,
        NoiseGeneratorSettings noiseGeneratorSettings,
        NoiseSampler noiseSampler,
        int i,
        int j
    ) {
        return new Aquifer.NoiseBasedAquifer(chunkPos, normalNoise, normalNoise2, normalNoise3, noiseGeneratorSettings, noiseSampler, i, j);
    }

    static Aquifer createDisabled(final int i, final BlockState blockState) {
        return new Aquifer() {
            @Override
            public BlockState computeState(BaseStoneSource baseStoneSource, int ix, int j, int k, double d) {
                if (d > 0.0) {
                    return baseStoneSource.getBaseBlock(i, j, k);
                } else {
                    return j >= i ? Blocks.AIR.defaultBlockState() : blockState;
                }
            }

            @Override
            public boolean shouldScheduleFluidUpdate() {
                return false;
            }
        };
    }

    BlockState computeState(BaseStoneSource baseStoneSource, int i, int j, int k, double d);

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
            NormalNoise normalNoise,
            NormalNoise normalNoise2,
            NormalNoise normalNoise3,
            NoiseGeneratorSettings noiseGeneratorSettings,
            NoiseSampler noiseSampler,
            int i,
            int j
        ) {
            this.barrierNoise = normalNoise;
            this.waterLevelNoise = normalNoise2;
            this.lavaNoise = normalNoise3;
            this.noiseGeneratorSettings = noiseGeneratorSettings;
            this.sampler = noiseSampler;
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

        private int getIndex(int i, int j, int k) {
            int l = i - this.minGridX;
            int m = j - this.minGridY;
            int n = k - this.minGridZ;
            return (m * this.gridSizeZ + n) * this.gridSizeX + l;
        }

        @Override
        public BlockState computeState(BaseStoneSource baseStoneSource, int i, int j, int k, double d) {
            if (d <= 0.0) {
                double e;
                BlockState blockState;
                boolean bl;
                if (this.isLavaLevel(j)) {
                    blockState = Blocks.LAVA.defaultBlockState();
                    e = 0.0;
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
                                    WorldgenRandom worldgenRandom = new WorldgenRandom(Mth.getSeed(x, y * 3, z) + 1L);
                                    cb = BlockPos.asLong(
                                        x * 16 + worldgenRandom.nextInt(10), y * 12 + worldgenRandom.nextInt(9), z * 16 + worldgenRandom.nextInt(10)
                                    );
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

                    Aquifer.NoiseBasedAquifer.AquiferStatus aquiferStatus = this.getAquiferStatus(r);
                    Aquifer.NoiseBasedAquifer.AquiferStatus aquiferStatus2 = this.getAquiferStatus(s);
                    Aquifer.NoiseBasedAquifer.AquiferStatus aquiferStatus3 = this.getAquiferStatus(t);
                    double f = this.similarity(o, p);
                    double g = this.similarity(o, q);
                    double h = this.similarity(p, q);
                    bl = f > 0.0;
                    if (aquiferStatus.fluidLevel >= j && aquiferStatus.fluidType.is(Blocks.WATER) && this.isLavaLevel(j - 1)) {
                        e = 1.0;
                    } else if (f > -1.0) {
                        double jb = 1.0 + (this.barrierNoise.getValue(i, j, k) + 0.05) / 4.0;
                        double kb = this.calculatePressure(j, jb, aquiferStatus, aquiferStatus2);
                        double lb = this.calculatePressure(j, jb, aquiferStatus, aquiferStatus3);
                        double mb = this.calculatePressure(j, jb, aquiferStatus2, aquiferStatus3);
                        double nb = Math.max(0.0, f);
                        double ob = Math.max(0.0, g);
                        double pb = Math.max(0.0, h);
                        double qb = 2.0 * nb * Math.max(kb, Math.max(lb * ob, mb * pb));
                        float rb = 0.5F;
                        if (j <= aquiferStatus.fluidLevel
                            && j <= aquiferStatus2.fluidLevel
                            && aquiferStatus.fluidLevel != aquiferStatus2.fluidLevel
                            && Math.abs(this.barrierNoise.getValue(i * 0.5F, j * 0.5F, k * 0.5F)) < 0.3) {
                            e = 1.0;
                        } else {
                            e = Math.max(0.0, qb);
                        }
                    } else {
                        e = 0.0;
                    }

                    blockState = j > aquiferStatus.fluidLevel ? Blocks.AIR.defaultBlockState() : aquiferStatus.fluidType;
                }

                if (d + e <= 0.0) {
                    this.shouldScheduleFluidUpdate = bl;
                    return blockState;
                }
            }

            this.shouldScheduleFluidUpdate = false;
            return baseStoneSource.getBaseBlock(i, j, k);
        }

        @Override
        public boolean shouldScheduleFluidUpdate() {
            return this.shouldScheduleFluidUpdate;
        }

        private boolean isLavaLevel(int i) {
            return i - this.noiseGeneratorSettings.noiseSettings().minY() <= 9;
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

            if (i > Math.max(aquiferStatus.fluidLevel, aquiferStatus2.fluidLevel) + 1) {
                return 0.0;
            }

            int j = Math.abs(aquiferStatus.fluidLevel - aquiferStatus2.fluidLevel);
            double e = 0.5 * (aquiferStatus.fluidLevel + aquiferStatus2.fluidLevel);
            double f = Math.abs(e - i + 0.5);
            return 0.5 * j * d - f;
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

        private Aquifer.NoiseBasedAquifer.AquiferStatus getAquiferStatus(long l) {
            int i = BlockPos.getX(l);
            int j = BlockPos.getY(l);
            int k = BlockPos.getZ(l);
            int m = this.gridX(i);
            int n = this.gridY(j);
            int o = this.gridZ(k);
            int p = this.getIndex(m, n, o);
            Aquifer.NoiseBasedAquifer.AquiferStatus aquiferStatus = this.aquiferCache[p];
            if (aquiferStatus != null) {
                return aquiferStatus;
            }

            Aquifer.NoiseBasedAquifer.AquiferStatus aquiferStatus2 = this.computeAquifer(i, j, k);
            this.aquiferCache[p] = aquiferStatus2;
            return aquiferStatus2;
        }

        private Aquifer.NoiseBasedAquifer.AquiferStatus computeAquifer(int i, int j, int k) {
            int l = this.noiseGeneratorSettings.seaLevel() - 1;
            NoiseSampler.SurfaceInfo surfaceInfo = this.sampler.getSurfaceInfo(i, k);
            int m = surfaceInfo.preliminarySurfaceLevel;
            boolean bl = surfaceInfo.nearWater;
            if (m < l && j > m - 8) {
                return new Aquifer.NoiseBasedAquifer.AquiferStatus(l, Blocks.WATER.defaultBlockState());
            }

            int n = 40;
            int o = Math.floorDiv(j, 40) * 40 + 20;
            if (o == 60 && bl) {
                return new Aquifer.NoiseBasedAquifer.AquiferStatus(l, Blocks.WATER.defaultBlockState());
            }

            int p = -20;
            double d = this.waterLevelNoise.getValue(Math.floorDiv(i, 64), Math.floorDiv(j, 40), Math.floorDiv(k, 64)) * 50.0 + -20.0;
            boolean bl2 = false;
            if (bl && o >= m - 30 && o < l) {
                if (d > -12.0) {
                    return new Aquifer.NoiseBasedAquifer.AquiferStatus(l, Blocks.WATER.defaultBlockState());
                }

                if (d > -20.0) {
                    return new Aquifer.NoiseBasedAquifer.AquiferStatus(m - 12 + (int)d, Blocks.WATER.defaultBlockState());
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

            int q = o + Mth.floor(d);
            if (o == -20) {
                double e = this.lavaNoise.getValue(Math.floorDiv(i, 64), Math.floorDiv(j, 40) / 1.4, Math.floorDiv(k, 64));
                bl2 = Math.abs(e) > 0.22F;
            }

            int r = Math.max(l, m - 8);
            return new Aquifer.NoiseBasedAquifer.AquiferStatus(Math.min(r, q), bl2 ? Blocks.LAVA.defaultBlockState() : Blocks.WATER.defaultBlockState());
        }

        static final class AquiferStatus {
            final int fluidLevel;
            final BlockState fluidType;

            public AquiferStatus(int i, BlockState blockState) {
                this.fluidLevel = i;
                this.fluidType = blockState;
            }
        }
    }
}

