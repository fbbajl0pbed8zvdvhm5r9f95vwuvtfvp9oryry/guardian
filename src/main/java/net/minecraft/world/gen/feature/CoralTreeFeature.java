package net.minecraft.world.gen.feature;

import com.google.common.collect.Lists;
import com.mojang.datafixers.Dynamic;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldAccess;

public class CoralTreeFeature extends CoralFeature {
    public CoralTreeFeature(Function<Dynamic<?>, ? extends FlowerConfiguration> function) {
        super(function);
    }

    @Override
    protected boolean doPlace(WorldAccess worldAccess, Random random, BlockPos blockPos, BlockState blockState) {
        BlockPos.Mutable mutable = new BlockPos.Mutable(blockPos);
        int i = random.nextInt(3) + 1;

        for (int j = 0; j < i; j++) {
            if (!this.placeCoral(worldAccess, random, mutable, blockState)) {
                return true;
            }

            mutable.move(Direction.UP);
        }

        BlockPos blockPos2 = mutable.immutable();
        int k = random.nextInt(3) + 2;
        List<Direction> list = Lists.newArrayList(Direction.Plane.HORIZONTAL);
        Collections.shuffle(list, random);

        for (Direction direction : list.subList(0, k)) {
            mutable.set(blockPos2);
            mutable.move(direction);
            int l = random.nextInt(5) + 2;
            int m = 0;

            for (int n = 0; n < l && this.placeCoral(worldAccess, random, mutable, blockState); n++) {
                m++;
                mutable.move(Direction.UP);
                if (n == 0 || m >= 2 && random.nextFloat() < 0.25F) {
                    mutable.move(direction);
                    m = 0;
                }
            }
        }

        return true;
    }
}

