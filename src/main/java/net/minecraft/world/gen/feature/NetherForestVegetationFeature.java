package net.minecraft.world.gen.feature;

import com.mojang.serialization.Codec;
import java.util.Random;
import net.minecraft.class_5821;
import net.minecraft.block.BlockState;
import net.minecraft.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;

public class NetherForestVegetationFeature extends Feature<BlockPileFeatureConfig> {
    public NetherForestVegetationFeature(Codec<BlockPileFeatureConfig> codec) {
        super(codec);
    }

    @Override
    public boolean generate(class_5821<BlockPileFeatureConfig> lvt1) {
        return generate(lvt1.method_33652(), lvt1.method_33654(), lvt1.method_33655(), lvt1.method_33656(), 8, 4);
    }

    public static boolean generate(WorldAccess world, Random random, BlockPos pos, BlockPileFeatureConfig config, int i, int j) {
        BlockState blockState = world.getBlockState(pos.down());
        if (!blockState.isIn(BlockTags.NYLIUM)) {
            return false;
        }

        int k = pos.getY();
        if (k >= world.getBottomSectionLimit() + 1 && k + 1 < world.getTopHeightLimit()) {
            int l = 0;

            for (int m = 0; m < i * i; m++) {
                BlockPos blockPos = pos.add(random.nextInt(i) - random.nextInt(i), random.nextInt(j) - random.nextInt(j), random.nextInt(i) - random.nextInt(i));
                BlockState blockState2 = config.stateProvider.getBlockState(random, blockPos);
                if (world.isAir(blockPos) && blockPos.getY() > world.getBottomSectionLimit() && blockState2.canPlaceAt(world, blockPos)) {
                    world.setBlockState(blockPos, blockState2, 2);
                    l++;
                }
            }

            return l > 0;
        } else {
            return false;
        }
    }
}

