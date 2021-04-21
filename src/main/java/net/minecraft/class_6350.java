package net.minecraft;

import java.util.Arrays;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.noise.DoublePerlinNoiseSampler;
import net.minecraft.world.gen.BlockSource;
import net.minecraft.world.gen.ChunkRandom;
import net.minecraft.world.gen.NoiseColumnSampler;
import net.minecraft.world.gen.chunk.ChunkGeneratorSettings;

public interface class_6350 {
    int field_33571 = 9;
    int field_33572 = 30;

    static class_6350 method_36382(
        ChunkPos chunkPos,
        DoublePerlinNoiseSampler doublePerlinNoiseSampler,
        DoublePerlinNoiseSampler doublePerlinNoiseSampler2,
        DoublePerlinNoiseSampler doublePerlinNoiseSampler3,
        ChunkGeneratorSettings chunkGeneratorSettings,
        NoiseColumnSampler noiseColumnSampler,
        int i,
        int j
    ) {
        return new class_6350.AquiferSampler(
            chunkPos, doublePerlinNoiseSampler, doublePerlinNoiseSampler2, doublePerlinNoiseSampler3, chunkGeneratorSettings, noiseColumnSampler, i, j
        );
    }

    static class_6350 method_36381(final int i, final BlockState blockState) {
        return new class_6350() {
            @Override
            public BlockState apply(BlockSource blockSource, int ix, int j, int k, double d) {
                if (d > 0.0) {
                    return blockSource.sample(i, j, k);
                } else {
                    return j >= i ? Blocks.AIR.getDefaultState() : blockState;
                }
            }

            @Override
            public boolean needsFluidTick() {
                return false;
            }
        };
    }

    BlockState apply(BlockSource blockSource, int i, int j, int k, double d);

    boolean needsFluidTick();

    class AquiferSampler implements class_6350 {
        private static final int field_31451 = 10;
        private static final int field_31452 = 9;
        private static final int field_31453 = 10;
        private static final int field_31454 = 6;
        private static final int field_31455 = 3;
        private static final int field_31456 = 6;
        private static final int field_31457 = 16;
        private static final int field_31458 = 12;
        private static final int field_31459 = 16;
        private final DoublePerlinNoiseSampler edgeDensityNoise;
        private final DoublePerlinNoiseSampler waterLevelNoise;
        private final DoublePerlinNoiseSampler field_33575;
        private final ChunkGeneratorSettings settings;
        private final class_6350$class_5832$class_6351[] waterLevels;
        private final long[] blockPositions;
        private boolean needsFluidTick;
        private final NoiseColumnSampler columnSampler;
        private final int startX;
        private final int startY;
        private final int startZ;
        private final int sizeX;
        private final int sizeZ;

        AquiferSampler(
            ChunkPos chunkPos,
            DoublePerlinNoiseSampler doublePerlinNoiseSampler,
            DoublePerlinNoiseSampler doublePerlinNoiseSampler2,
            DoublePerlinNoiseSampler doublePerlinNoiseSampler3,
            ChunkGeneratorSettings chunkGeneratorSettings,
            NoiseColumnSampler noiseColumnSampler,
            int i,
            int j
        ) {
            this.edgeDensityNoise = doublePerlinNoiseSampler;
            this.waterLevelNoise = doublePerlinNoiseSampler2;
            this.field_33575 = doublePerlinNoiseSampler3;
            this.settings = chunkGeneratorSettings;
            this.columnSampler = noiseColumnSampler;
            this.startX = this.getLocalX(chunkPos.getStartX()) - 1;
            int k = this.getLocalX(chunkPos.getEndX()) + 1;
            this.sizeX = k - this.startX + 1;
            this.startY = this.getLocalY(i) - 1;
            int l = this.getLocalY(i + j) + 1;
            int m = l - this.startY + 1;
            this.startZ = this.getLocalZ(chunkPos.getStartZ()) - 1;
            int n = this.getLocalZ(chunkPos.getEndZ()) + 1;
            this.sizeZ = n - this.startZ + 1;
            int o = this.sizeX * m * this.sizeZ;
            this.waterLevels = new class_6350$class_5832$class_6351[o];
            this.blockPositions = new long[o];
            Arrays.fill(this.blockPositions, Long.MAX_VALUE);
        }

        private int index(int x, int y, int z) {
            int i = x - this.startX;
            int j = y - this.startY;
            int k = z - this.startZ;
            return (j * this.sizeZ + k) * this.sizeX + i;
        }

        @Override
        public BlockState apply(BlockSource blockSource, int i, int j, int k, double d) {
            if (d <= 0.0) {
                double e;
                BlockState blockState;
                boolean bl;
                if (this.method_35324(j)) {
                    blockState = Blocks.LAVA.getDefaultState();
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
                                int ab = this.index(x, y, z);
                                long bb = this.blockPositions[ab];
                                long cb;
                                if (bb != Long.MAX_VALUE) {
                                    cb = bb;
                                } else {
                                    ChunkRandom chunkRandom = new ChunkRandom(MathHelper.hashCode(x, y * 3, z) + 1L);
                                    cb = BlockPos.asLong(x * 16 + chunkRandom.nextInt(10), y * 12 + chunkRandom.nextInt(9), z * 16 + chunkRandom.nextInt(10));
                                    this.blockPositions[ab] = cb;
                                }

                                int eb = BlockPos.unpackLongX(cb) - i;
                                int fb = BlockPos.unpackLongY(cb) - j;
                                int gb = BlockPos.unpackLongZ(cb) - k;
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

                    class_6350$class_5832$class_6351 lvt23 = this.getWaterLevel(r);
                    class_6350$class_5832$class_6351 lvt24 = this.getWaterLevel(s);
                    class_6350$class_5832$class_6351 lvt25 = this.getWaterLevel(t);
                    double f = this.maxDistance(o, p);
                    double g = this.maxDistance(o, q);
                    double h = this.maxDistance(p, q);
                    bl = f > 0.0;
                    if (class_6350$class_5832$class_6351.method_36383(lvt23) >= j
                        && class_6350$class_5832$class_6351.method_36384(lvt23).isOf(Blocks.WATER)
                        && this.method_35324(j - 1)) {
                        e = 1.0;
                    } else if (f > -1.0) {
                        double jb = 1.0 + (this.edgeDensityNoise.sample(i, j, k) + 0.05) / 4.0;
                        double kb = this.calculateDensity(j, jb, lvt23, lvt24);
                        double lb = this.calculateDensity(j, jb, lvt23, lvt25);
                        double mb = this.calculateDensity(j, jb, lvt24, lvt25);
                        double nb = Math.max(0.0, f);
                        double ob = Math.max(0.0, g);
                        double pb = Math.max(0.0, h);
                        double qb = 2.0 * nb * Math.max(kb, Math.max(lb * ob, mb * pb));
                        e = Math.max(0.0, qb);
                    } else {
                        e = 0.0;
                    }

                    blockState = j >= class_6350$class_5832$class_6351.method_36383(lvt23)
                        ? Blocks.AIR.getDefaultState()
                        : class_6350$class_5832$class_6351.method_36384(lvt23);
                }

                if (d + e <= 0.0) {
                    this.needsFluidTick = bl;
                    return blockState;
                }
            }

            this.needsFluidTick = false;
            return blockSource.sample(i, j, k);
        }

        @Override
        public boolean needsFluidTick() {
            return this.needsFluidTick;
        }

        private boolean method_35324(int i) {
            return i - this.settings.getGenerationShapeConfig().getMinimumY() <= 9;
        }

        private double maxDistance(int a, int b) {
            double d = 25.0;
            return 1.0 - Math.abs(b - a) / 25.0;
        }

        private double calculateDensity(int y, double noise, class_6350$class_5832$class_6351 lvt4, class_6350$class_5832$class_6351 lvt5) {
            if (y <= class_6350$class_5832$class_6351.method_36383(lvt4)
                && y <= class_6350$class_5832$class_6351.method_36383(lvt5)
                && class_6350$class_5832$class_6351.method_36384(lvt4) != class_6350$class_5832$class_6351.method_36384(lvt5)) {
                return 1.0;
            }

            int i = Math.abs(class_6350$class_5832$class_6351.method_36383(lvt4) - class_6350$class_5832$class_6351.method_36383(lvt5));
            double d = 0.5 * (class_6350$class_5832$class_6351.method_36383(lvt4) + class_6350$class_5832$class_6351.method_36383(lvt5));
            double e = Math.abs(d - y - 0.5);
            return 0.5 * i * noise - e;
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

        private class_6350$class_5832$class_6351 getWaterLevel(long pos) {
            int i = BlockPos.unpackLongX(pos);
            int j = BlockPos.unpackLongY(pos);
            int k = BlockPos.unpackLongZ(pos);
            int l = this.getLocalX(i);
            int m = this.getLocalY(j);
            int n = this.getLocalZ(k);
            int o = this.index(l, m, n);
            class_6350$class_5832$class_6351 lvt10 = this.waterLevels[o];
            if (lvt10 != null) {
                return lvt10;
            }

            class_6350$class_5832$class_6351 lvt11 = this.getWaterLevel(i, j, k);
            this.waterLevels[o] = lvt11;
            return lvt11;
        }

        private class_6350$class_5832$class_6351 getWaterLevel(int x, int y, int z) {
            int i = this.settings.getSeaLevel();
            if (y > 30) {
                return new class_6350$class_5832$class_6351(i, Blocks.WATER.getDefaultState());
            }

            int j = 64;
            int k = -10;
            int l = 40;
            double d = this.waterLevelNoise.sample(Math.floorDiv(x, 64), Math.floorDiv(y, 40) / 1.4, Math.floorDiv(z, 64)) * 30.0 + -10.0;
            boolean bl = false;
            if (Math.abs(d) > 8.0) {
                d *= 4.0;
            }

            int m = Math.floorDiv(y, 40) * 40 + 20;
            int n = m + MathHelper.floor(d);
            if (m == -20) {
                double e = this.field_33575.sample(Math.floorDiv(x, 64), Math.floorDiv(y, 40) / 1.4, Math.floorDiv(z, 64));
                bl = Math.abs(e) > 0.22F;
            }

            return new class_6350$class_5832$class_6351(Math.min(56, n), bl ? Blocks.LAVA.getDefaultState() : Blocks.WATER.getDefaultState());
        }
    }
}

