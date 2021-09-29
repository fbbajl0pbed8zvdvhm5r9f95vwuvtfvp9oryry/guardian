package net.minecraft.world.gen.feature;

import com.mojang.serialization.Codec;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.tag.FluidTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.gen.feature.util.FeatureContext;

public class BlockColumnFeature extends Feature<BlockColumnFeatureConfig> {
    public BlockColumnFeature(Codec<BlockColumnFeatureConfig> codec) {
        super(codec);
    }

    @Override
    public boolean generate(FeatureContext<BlockColumnFeatureConfig> context) {
        WorldAccess worldAccess = context.getWorld();
        BlockColumnFeatureConfig blockColumnFeatureConfig = context.getConfig();
        Random random = context.getRandom();
        int i = blockColumnFeatureConfig.layers().size();
        int[] is = new int[i];
        int j = 0;

        for (int k = 0; k < i; k++) {
            is[k] = blockColumnFeatureConfig.layers().get(k).height().get(random);
            j += is[k];
        }

        if (j == 0) {
            return false;
        }

        BlockPos.Mutable mutable = context.getOrigin().mutableCopy();
        BlockPos.Mutable mutable2 = mutable.mutableCopy().move(blockColumnFeatureConfig.direction());
        BlockState blockState = worldAccess.getBlockState(mutable);

        for (int l = 0; l < j; l++) {
            BlockState blockState2 = blockState;
            if (!blockState2.isAir() && !blockColumnFeatureConfig.allowWater() && !blockState2.getFluidState().isIn(FluidTags.WATER)) {
                method_38906(is, j, l, blockColumnFeatureConfig.prioritizeTip());
                break;
            }

            blockState = worldAccess.getBlockState(mutable2);
            mutable2.move(blockColumnFeatureConfig.direction());
        }

        for (int m = 0; m < i; m++) {
            int n = is[m];
            if (n != 0) {
                BlockColumnFeatureConfig.Layer layer = blockColumnFeatureConfig.layers().get(m);

                for (int o = 0; o < n; o++) {
                    worldAccess.setBlockState(mutable, layer.state().getBlockState(random, mutable), Block.NOTIFY_LISTENERS);
                    mutable.move(blockColumnFeatureConfig.direction());
                }
            }
        }

        return true;
    }

    private static void method_38906(int[] is, int i, int j, boolean bl) {
        int k = i - j;
        int l = bl ? -1 : 1;
        int m = bl ? is.length - 1 : 0;
        int n = bl ? -1 : is.length;

        for (int o = m; o != n && k > 0; o += l) {
            int p = is[o];
            int q = Math.min(p, k);
            k -= q;
            is[o] -= q;
        }
    }
}

