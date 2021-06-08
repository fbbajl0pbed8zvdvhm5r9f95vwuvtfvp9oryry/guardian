package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.HugeMushroomBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.HugeMushroomFeatureConfiguration;

public class HugeRedMushroomFeature extends AbstractHugeMushroomFeature {
    public HugeRedMushroomFeature(Codec<HugeMushroomFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    protected void makeCap(
        LevelAccessor level, Random random, BlockPos pos, int i, BlockPos.MutableBlockPos mutablePos, HugeMushroomFeatureConfiguration config
    ) {
        for (int j = i - 3; j <= i; j++) {
            int k = j < i ? config.foliageRadius : config.foliageRadius - 1;
            int l = config.foliageRadius - 2;

            for (int m = -k; m <= k; m++) {
                for (int n = -k; n <= k; n++) {
                    boolean bl = m == -k;
                    boolean bl2 = m == k;
                    boolean bl3 = n == -k;
                    boolean bl4 = n == k;
                    boolean bl5 = bl || bl2;
                    boolean bl6 = bl3 || bl4;
                    if (j >= i || bl5 != bl6) {
                        mutablePos.setWithOffset(pos, m, j, n);
                        if (!level.getBlockState(mutablePos).isSolidRender(level, mutablePos)) {
                            BlockState blockState = config.capProvider.getState(random, pos);
                            if (blockState.hasProperty(HugeMushroomBlock.WEST)
                                && blockState.hasProperty(HugeMushroomBlock.EAST)
                                && blockState.hasProperty(HugeMushroomBlock.NORTH)
                                && blockState.hasProperty(HugeMushroomBlock.SOUTH)
                                && blockState.hasProperty(HugeMushroomBlock.UP)) {
                                blockState = blockState.setValue(HugeMushroomBlock.UP, j >= i - 1)
                                    .setValue(HugeMushroomBlock.WEST, m < -l)
                                    .setValue(HugeMushroomBlock.EAST, m > l)
                                    .setValue(HugeMushroomBlock.NORTH, n < -l)
                                    .setValue(HugeMushroomBlock.SOUTH, n > l);
                            }

                            this.setBlock(level, mutablePos, blockState);
                        }
                    }
                }
            }
        }
    }

    @Override
    protected int getTreeRadiusForHeight(int i, int j, int foliageRadius, int k) {
        int l = 0;
        if (k < j && k >= j - 3) {
            l = foliageRadius;
        } else if (k == j) {
            l = foliageRadius;
        }

        return l;
    }
}

