package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.material.Material;

public class HugeFungusFeature extends Feature<HugeFungusConfiguration> {
    private static final float HUGE_PROBABILITY = 0.06F;

    public HugeFungusFeature(Codec<HugeFungusConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<HugeFungusConfiguration> featurePlaceContext) {
        WorldGenLevel worldGenLevel = featurePlaceContext.level();
        BlockPos blockPos = featurePlaceContext.origin();
        Random random = featurePlaceContext.random();
        ChunkGenerator chunkGenerator = featurePlaceContext.chunkGenerator();
        HugeFungusConfiguration hugeFungusConfiguration = featurePlaceContext.config();
        Block block = hugeFungusConfiguration.validBaseState.getBlock();
        BlockPos blockPos2 = null;
        BlockState blockState = worldGenLevel.getBlockState(blockPos.below());
        if (blockState.is(block)) {
            blockPos2 = blockPos;
        }

        if (blockPos2 == null) {
            return false;
        }

        int i = Mth.nextInt(random, 4, 13);
        if (random.nextInt(12) == 0) {
            i *= 2;
        }

        if (!hugeFungusConfiguration.planted) {
            int j = chunkGenerator.getGenDepth();
            if (blockPos2.getY() + i + 1 >= j) {
                return false;
            }
        }

        boolean bl = !hugeFungusConfiguration.planted && random.nextFloat() < 0.06F;
        worldGenLevel.setBlock(blockPos, Blocks.AIR.defaultBlockState(), 4);
        this.placeStem(worldGenLevel, random, hugeFungusConfiguration, blockPos2, i, bl);
        this.placeHat(worldGenLevel, random, hugeFungusConfiguration, blockPos2, i, bl);
        return true;
    }

    private static boolean isReplaceable(LevelAccessor level, BlockPos pos, boolean bl) {
        return level.isStateAtPosition(pos, blockState -> {
            Material material = blockState.getMaterial();
            return blockState.getMaterial().isReplaceable() || bl && material == Material.PLANT;
        });
    }

    private void placeStem(LevelAccessor level, Random random, HugeFungusConfiguration config, BlockPos pos, int i, boolean bl) {
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        BlockState blockState = config.stemState;
        int j = bl ? 1 : 0;

        for (int k = -j; k <= j; k++) {
            for (int l = -j; l <= j; l++) {
                boolean bl2 = bl && Mth.abs(k) == j && Mth.abs(l) == j;

                for (int m = 0; m < i; m++) {
                    mutableBlockPos.setWithOffset(pos, k, m, l);
                    if (isReplaceable(level, mutableBlockPos, true)) {
                        if (config.planted) {
                            if (!level.getBlockState(mutableBlockPos.below()).isAir()) {
                                level.destroyBlock(mutableBlockPos, true);
                            }

                            level.setBlock(mutableBlockPos, blockState, 3);
                        } else if (bl2) {
                            if (random.nextFloat() < 0.1F) {
                                this.setBlock(level, mutableBlockPos, blockState);
                            }
                        } else {
                            this.setBlock(level, mutableBlockPos, blockState);
                        }
                    }
                }
            }
        }
    }

    private void placeHat(LevelAccessor level, Random random, HugeFungusConfiguration config, BlockPos pos, int i, boolean bl) {
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        boolean bl2 = config.hatState.is(Blocks.NETHER_WART_BLOCK);
        int j = Math.min(random.nextInt(1 + i / 3) + 5, i);
        int k = i - j;

        for (int l = k; l <= i; l++) {
            int m = l < i - random.nextInt(3) ? 2 : 1;
            if (j > 8 && l < k + 4) {
                m = 3;
            }

            if (bl) {
                m++;
            }

            for (int n = -m; n <= m; n++) {
                for (int o = -m; o <= m; o++) {
                    boolean bl3 = n == -m || n == m;
                    boolean bl4 = o == -m || o == m;
                    boolean bl5 = !bl3 && !bl4 && l != i;
                    boolean bl6 = bl3 && bl4;
                    boolean bl7 = l < k + 3;
                    mutableBlockPos.setWithOffset(pos, n, l, o);
                    if (isReplaceable(level, mutableBlockPos, false)) {
                        if (config.planted && !level.getBlockState(mutableBlockPos.below()).isAir()) {
                            level.destroyBlock(mutableBlockPos, true);
                        }

                        if (bl7) {
                            if (!bl5) {
                                this.placeHatDropBlock(level, random, mutableBlockPos, config.hatState, bl2);
                            }
                        } else if (bl5) {
                            this.placeHatBlock(level, random, config, mutableBlockPos, 0.1F, 0.2F, bl2 ? 0.1F : 0.0F);
                        } else if (bl6) {
                            this.placeHatBlock(level, random, config, mutableBlockPos, 0.01F, 0.7F, bl2 ? 0.083F : 0.0F);
                        } else {
                            this.placeHatBlock(level, random, config, mutableBlockPos, 5.0E-4F, 0.98F, bl2 ? 0.07F : 0.0F);
                        }
                    }
                }
            }
        }
    }

    private void placeHatBlock(LevelAccessor level, Random random, HugeFungusConfiguration config, BlockPos.MutableBlockPos pos, float f, float g, float h) {
        if (random.nextFloat() < f) {
            this.setBlock(level, pos, config.decorState);
        } else if (random.nextFloat() < g) {
            this.setBlock(level, pos, config.hatState);
            if (random.nextFloat() < h) {
                tryPlaceWeepingVines(pos, level, random);
            }
        }
    }

    private void placeHatDropBlock(LevelAccessor level, Random random, BlockPos pos, BlockState state, boolean weepingVines) {
        if (level.getBlockState(pos.below()).is(state.getBlock())) {
            this.setBlock(level, pos, state);
        } else if (random.nextFloat() < 0.15) {
            this.setBlock(level, pos, state);
            if (weepingVines && random.nextInt(11) == 0) {
                tryPlaceWeepingVines(pos, level, random);
            }
        }
    }

    private static void tryPlaceWeepingVines(BlockPos pos, LevelAccessor level, Random random) {
        BlockPos.MutableBlockPos mutableBlockPos = pos.mutable().move(Direction.DOWN);
        if (level.isEmptyBlock(mutableBlockPos)) {
            int i = Mth.nextInt(random, 1, 5);
            if (random.nextInt(7) == 0) {
                i *= 2;
            }

            int j = 23;
            int k = 25;
            WeepingVinesFeature.placeWeepingVinesColumn(level, random, mutableBlockPos, i, 23, 25);
        }
    }
}

