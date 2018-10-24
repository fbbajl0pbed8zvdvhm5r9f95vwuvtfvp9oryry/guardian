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

public class CoralClawFeature extends CoralFeature {
    public CoralClawFeature(Function<Dynamic<?>, ? extends FlowerConfiguration> function) {
        super(function);
    }

    @Override
    protected boolean doPlace(WorldAccess worldAccess, Random random, BlockPos blockPos, BlockState blockState) {
        if (!this.placeCoral(worldAccess, random, blockPos, blockState)) {
            return false;
        }

        Direction direction = Direction.Plane.HORIZONTAL.pick(random);
        int i = random.nextInt(2) + 2;
        List<Direction> list = Lists.newArrayList(direction, direction.clockwiseY(), direction.counterClockwiseY());
        Collections.shuffle(list, random);

        for (Direction direction2 : list.subList(0, i)) {
            BlockPos.Mutable mutable = new BlockPos.Mutable(blockPos);
            int j = random.nextInt(2) + 1;
            mutable.move(direction2);
            int k;
            Direction direction3;
            if (direction2 == direction) {
                direction3 = direction;
                k = random.nextInt(3) + 2;
            } else {
                mutable.move(Direction.UP);
                Direction[] directions = new Direction[]{direction2, Direction.UP};
                direction3 = directions[random.nextInt(directions.length)];
                k = random.nextInt(3) + 3;
            }

            for (int m = 0; m < j && this.placeCoral(worldAccess, random, mutable, blockState); m++) {
                mutable.move(direction3);
            }

            mutable.move(direction3.getOpposite());
            mutable.move(Direction.UP);

            for (int n = 0; n < k; n++) {
                mutable.move(direction);
                if (!this.placeCoral(worldAccess, random, mutable, blockState)) {
                    break;
                }

                if (random.nextFloat() < 0.25F) {
                    mutable.move(Direction.UP);
                }
            }
        }

        return true;
    }
}

