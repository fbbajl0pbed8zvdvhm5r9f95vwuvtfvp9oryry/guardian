package net.minecraft.world.level.levelgen.placement.nether;

import com.google.common.collect.Lists;
import com.mojang.serialization.Codec;
import java.util.List;
import java.util.Random;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.configurations.CountConfiguration;
import net.minecraft.world.level.levelgen.placement.DecorationContext;
import net.minecraft.world.level.levelgen.placement.FeatureDecorator;

public class CountMultiLayerDecorator extends FeatureDecorator<CountConfiguration> {
    public CountMultiLayerDecorator(Codec<CountConfiguration> codec) {
        super(codec);
    }

    /**
     * Applies this decorator to the given position, and returns a stream of (potentially multiple) possible decorated positions.
     */
    public Stream<BlockPos> getPositions(DecorationContext helper, Random random, CountConfiguration config, BlockPos pos) {
        List<BlockPos> list = Lists.newArrayList();
        int i = 0;

        boolean bl;
        do {
            bl = false;

            for (int j = 0; j < config.count().sample(random); j++) {
                int k = random.nextInt(16) + pos.getX();
                int l = random.nextInt(16) + pos.getZ();
                int m = helper.getHeight(Heightmap.Types.MOTION_BLOCKING, k, l);
                int n = findOnGroundYPosition(helper, k, m, l, i);
                if (n != Integer.MAX_VALUE) {
                    list.add(new BlockPos(k, n, l));
                    bl = true;
                }
            }

            i++;
        } while (bl);

        return list.stream();
    }

    private static int findOnGroundYPosition(DecorationContext context, int x, int y, int z, int i) {
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos(x, y, z);
        int j = 0;
        BlockState blockState = context.getBlockState(mutableBlockPos);

        for (int k = y; k >= context.getMinBuildHeight() + 1; k--) {
            mutableBlockPos.setY(k - 1);
            BlockState blockState2 = context.getBlockState(mutableBlockPos);
            if (!isEmpty(blockState2) && isEmpty(blockState) && !blockState2.is(Blocks.BEDROCK)) {
                if (j == i) {
                    return mutableBlockPos.getY() + 1;
                }

                j++;
            }

            blockState = blockState2;
        }

        return Integer.MAX_VALUE;
    }

    private static boolean isEmpty(BlockState state) {
        return state.isAir() || state.is(Blocks.WATER) || state.is(Blocks.LAVA);
    }
}

