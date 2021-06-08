package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.BlockStateConfiguration;
import net.minecraft.world.level.material.Material;

public class IcebergFeature extends Feature<BlockStateConfiguration> {
    public IcebergFeature(Codec<BlockStateConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<BlockStateConfiguration> featurePlaceContext) {
        BlockPos blockPos = featurePlaceContext.origin();
        WorldGenLevel worldGenLevel = featurePlaceContext.level();
        blockPos = new BlockPos(blockPos.getX(), featurePlaceContext.chunkGenerator().getSeaLevel(), blockPos.getZ());
        Random random = featurePlaceContext.random();
        boolean bl = random.nextDouble() > 0.7;
        BlockState blockState = featurePlaceContext.config().state;
        double d = random.nextDouble() * 2.0 * Math.PI;
        int i = 11 - random.nextInt(5);
        int j = 3 + random.nextInt(3);
        boolean bl2 = random.nextDouble() > 0.7;
        int k = 11;
        int l = bl2 ? random.nextInt(6) + 6 : random.nextInt(15) + 3;
        if (!bl2 && random.nextDouble() > 0.9) {
            l += random.nextInt(19) + 7;
        }

        int m = Math.min(l + random.nextInt(11), 18);
        int n = Math.min(l + random.nextInt(7) - random.nextInt(5), 11);
        int o = bl2 ? i : 11;

        for (int p = -o; p < o; p++) {
            for (int q = -o; q < o; q++) {
                for (int r = 0; r < l; r++) {
                    int s = bl2 ? this.heightDependentRadiusEllipse(r, l, n) : this.heightDependentRadiusRound(random, r, l, n);
                    if (bl2 || p < s) {
                        this.generateIcebergBlock(worldGenLevel, random, blockPos, l, p, r, q, s, o, bl2, j, d, bl, blockState);
                    }
                }
            }
        }

        this.smooth(worldGenLevel, blockPos, n, l, bl2, i);

        for (int t = -o; t < o; t++) {
            for (int u = -o; u < o; u++) {
                for (int v = -1; v > -m; v--) {
                    int w = bl2 ? Mth.ceil(o * (1.0F - (float)Math.pow(v, 2.0) / (m * 8.0F))) : o;
                    int x = this.heightDependentRadiusSteep(random, -v, m, n);
                    if (t < x) {
                        this.generateIcebergBlock(worldGenLevel, random, blockPos, m, t, v, u, x, w, bl2, j, d, bl, blockState);
                    }
                }
            }
        }

        boolean bl3 = bl2 ? random.nextDouble() > 0.1 : random.nextDouble() > 0.7;
        if (bl3) {
            this.generateCutOut(random, worldGenLevel, n, l, blockPos, bl2, i, d, j);
        }

        return true;
    }

    private void generateCutOut(Random random, LevelAccessor level, int i, int j, BlockPos pos, boolean bl, int k, double d, int l) {
        int m = random.nextBoolean() ? -1 : 1;
        int n = random.nextBoolean() ? -1 : 1;
        int o = random.nextInt(Math.max(i / 2 - 2, 1));
        if (random.nextBoolean()) {
            o = i / 2 + 1 - random.nextInt(Math.max(i - i / 2 - 1, 1));
        }

        int p = random.nextInt(Math.max(i / 2 - 2, 1));
        if (random.nextBoolean()) {
            p = i / 2 + 1 - random.nextInt(Math.max(i - i / 2 - 1, 1));
        }

        if (bl) {
            o = p = random.nextInt(Math.max(k - 5, 1));
        }

        BlockPos blockPos = new BlockPos(m * o, 0, n * p);
        double e = bl ? d + (Math.PI / 2) : random.nextDouble() * 2.0 * Math.PI;

        for (int q = 0; q < j - 3; q++) {
            int r = this.heightDependentRadiusRound(random, q, j, i);
            this.carve(r, q, pos, level, false, e, blockPos, k, l);
        }

        for (int s = -1; s > -j + random.nextInt(5); s--) {
            int t = this.heightDependentRadiusSteep(random, -s, j, i);
            this.carve(t, s, pos, level, true, e, blockPos, k, l);
        }
    }

    private void carve(int i, int j, BlockPos pos, LevelAccessor level, boolean bl, double d, BlockPos blockPos, int k, int l) {
        int m = i + 1 + k / 3;
        int n = Math.min(i - 3, 3) + l / 2 - 1;

        for (int o = -m; o < m; o++) {
            for (int p = -m; p < m; p++) {
                double e = this.signedDistanceEllipse(o, p, blockPos, m, n, d);
                if (e < 0.0) {
                    BlockPos blockPos2 = pos.offset(o, j, p);
                    BlockState blockState = level.getBlockState(blockPos2);
                    if (isIcebergState(blockState) || blockState.is(Blocks.SNOW_BLOCK)) {
                        if (bl) {
                            this.setBlock(level, blockPos2, Blocks.WATER.defaultBlockState());
                        } else {
                            this.setBlock(level, blockPos2, Blocks.AIR.defaultBlockState());
                            this.removeFloatingSnowLayer(level, blockPos2);
                        }
                    }
                }
            }
        }
    }

    private void removeFloatingSnowLayer(LevelAccessor level, BlockPos pos) {
        if (level.getBlockState(pos.above()).is(Blocks.SNOW)) {
            this.setBlock(level, pos.above(), Blocks.AIR.defaultBlockState());
        }
    }

    private void generateIcebergBlock(
        LevelAccessor level,
        Random random,
        BlockPos pos,
        int i,
        int j,
        int k,
        int l,
        int m,
        int n,
        boolean bl,
        int o,
        double d,
        boolean bl2,
        BlockState blockState
    ) {
        double e = bl
            ? this.signedDistanceEllipse(j, l, BlockPos.ZERO, n, this.getEllipseC(k, i, o), d)
            : this.signedDistanceCircle(j, l, BlockPos.ZERO, m, random);
        if (e < 0.0) {
            BlockPos blockPos = pos.offset(j, k, l);
            double f = bl ? -0.5 : -6 - random.nextInt(3);
            if (e > f && random.nextDouble() > 0.9) {
                return;
            }

            this.setIcebergBlock(blockPos, level, random, i - k, i, bl, bl2, blockState);
        }
    }

    private void setIcebergBlock(BlockPos pos, LevelAccessor level, Random random, int i, int j, boolean bl, boolean bl2, BlockState state) {
        BlockState blockState = level.getBlockState(pos);
        if (blockState.getMaterial() == Material.AIR || blockState.is(Blocks.SNOW_BLOCK) || blockState.is(Blocks.ICE) || blockState.is(Blocks.WATER)) {
            boolean bl3 = !bl || random.nextDouble() > 0.05;
            int k = bl ? 3 : 2;
            if (bl2 && !blockState.is(Blocks.WATER) && i <= random.nextInt(Math.max(1, j / k)) + j * 0.6 && bl3) {
                this.setBlock(level, pos, Blocks.SNOW_BLOCK.defaultBlockState());
            } else {
                this.setBlock(level, pos, state);
            }
        }
    }

    private int getEllipseC(int i, int j, int k) {
        int l = k;
        if (i > 0 && j - i <= 3) {
            l -= 4 - (j - i);
        }

        return l;
    }

    private double signedDistanceCircle(int i, int j, BlockPos blockPos, int k, Random random) {
        float f = 10.0F * Mth.clamp(random.nextFloat(), 0.2F, 0.8F) / k;
        return f + Math.pow(i - blockPos.getX(), 2.0) + Math.pow(j - blockPos.getZ(), 2.0) - Math.pow(k, 2.0);
    }

    private double signedDistanceEllipse(int i, int j, BlockPos blockPos, int k, int l, double d) {
        return Math.pow(((i - blockPos.getX()) * Math.cos(d) - (j - blockPos.getZ()) * Math.sin(d)) / k, 2.0)
            + Math.pow(((i - blockPos.getX()) * Math.sin(d) + (j - blockPos.getZ()) * Math.cos(d)) / l, 2.0)
            - 1.0;
    }

    private int heightDependentRadiusRound(Random random, int i, int j, int k) {
        float f = 3.5F - random.nextFloat();
        float g = (1.0F - (float)Math.pow(i, 2.0) / (j * f)) * k;
        if (j > 15 + random.nextInt(5)) {
            int l = i < 3 + random.nextInt(6) ? i / 2 : i;
            g = (1.0F - l / (j * f * 0.4F)) * k;
        }

        return Mth.ceil(g / 2.0F);
    }

    private int heightDependentRadiusEllipse(int i, int j, int k) {
        float f = 1.0F;
        float g = (1.0F - (float)Math.pow(i, 2.0) / (j * 1.0F)) * k;
        return Mth.ceil(g / 2.0F);
    }

    private int heightDependentRadiusSteep(Random random, int i, int j, int k) {
        float f = 1.0F + random.nextFloat() / 2.0F;
        float g = (1.0F - i / (j * f)) * k;
        return Mth.ceil(g / 2.0F);
    }

    private static boolean isIcebergState(BlockState state) {
        return state.is(Blocks.PACKED_ICE) || state.is(Blocks.SNOW_BLOCK) || state.is(Blocks.BLUE_ICE);
    }

    private boolean belowIsAir(BlockGetter level, BlockPos pos) {
        return level.getBlockState(pos.below()).getMaterial() == Material.AIR;
    }

    private void smooth(LevelAccessor level, BlockPos pos, int i, int j, boolean bl, int k) {
        int l = bl ? k : i / 2;

        for (int m = -l; m <= l; m++) {
            for (int n = -l; n <= l; n++) {
                for (int o = 0; o <= j; o++) {
                    BlockPos blockPos = pos.offset(m, o, n);
                    BlockState blockState = level.getBlockState(blockPos);
                    if (isIcebergState(blockState) || blockState.is(Blocks.SNOW)) {
                        if (this.belowIsAir(level, blockPos)) {
                            this.setBlock(level, blockPos, Blocks.AIR.defaultBlockState());
                            this.setBlock(level, blockPos.above(), Blocks.AIR.defaultBlockState());
                        } else if (isIcebergState(blockState)) {
                            BlockState[] blockStates = new BlockState[]{
                                level.getBlockState(blockPos.west()),
                                level.getBlockState(blockPos.east()),
                                level.getBlockState(blockPos.north()),
                                level.getBlockState(blockPos.south())
                            };
                            int p = 0;

                            for (BlockState blockState2 : blockStates) {
                                if (!isIcebergState(blockState2)) {
                                    p++;
                                }
                            }

                            if (p >= 3) {
                                this.setBlock(level, blockPos, Blocks.AIR.defaultBlockState());
                            }
                        }
                    }
                }
            }
        }
    }
}

