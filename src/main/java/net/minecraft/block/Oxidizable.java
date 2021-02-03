package net.minecraft.block;

import java.util.Random;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public interface Oxidizable<T extends Enum<T>> {
    BlockState getOxidationResult(BlockState state);

    float method_33620();

    default void method_33621(BlockState blockState, ServerWorld serverWorld, BlockPos blockPos, Random random) {
        float f = 0.05688889F;
        if (random.nextFloat() < 0.05688889F) {
            this.method_33623(blockState, serverWorld, blockPos, random);
        }
    }

    T method_33622();

    default void method_33623(BlockState blockState, ServerWorld serverWorld, BlockPos blockPos, Random random) {
        int i = this.method_33622().ordinal();
        int j = 0;
        int k = 0;

        for (BlockPos blockPos2 : BlockPos.iterateOutwards(blockPos, 4, 4, 4)) {
            int l = blockPos2.getManhattanDistance(blockPos);
            if (l > 4) {
                break;
            }

            if (!blockPos2.equals(blockPos)) {
                BlockState blockState2 = serverWorld.getBlockState(blockPos2);
                Block block = blockState2.getBlock();
                if (block instanceof Oxidizable) {
                    Enum<?> enum_ = ((Oxidizable)block).method_33622();
                    if (this.method_33622().getClass() == enum_.getClass()) {
                        int m = enum_.ordinal();
                        if (m < i) {
                            return;
                        }

                        if (m > i) {
                            k++;
                        } else {
                            j++;
                        }
                    }
                }
            }
        }

        float f = (float)(k + 1) / (k + j + 1);
        float g = f * f * this.method_33620();
        if (random.nextFloat() < g) {
            serverWorld.setBlockState(blockPos, this.getOxidationResult(blockState));
        }
    }
}

