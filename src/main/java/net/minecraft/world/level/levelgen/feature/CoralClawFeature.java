package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class CoralClawFeature extends CoralFeature {
    public CoralClawFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    protected boolean placeFeature(LevelAccessor levelAccessor, RandomSource randomSource, BlockPos blockPos, BlockState blockState) {
        if (!this.placeCoralBlock(levelAccessor, randomSource, blockPos, blockState)) {
            return false;
        } else {
            Direction direction = Direction.Plane.HORIZONTAL.getRandomDirection(randomSource);
            int i = randomSource.nextInt(2) + 2;
            List<Direction> list = Util.toShuffledList(Stream.of(direction, direction.getClockWise(), direction.getCounterClockWise()), randomSource);
            List<Direction> list2 = list.subList(0, i);
            Iterator var9 = list2.iterator();

            while(var9.hasNext()) {
                Direction direction2 = (Direction)var9.next();
                BlockPos.MutableBlockPos mutableBlockPos = blockPos.mutable();
                int j = randomSource.nextInt(2) + 1;
                mutableBlockPos.move(direction2);
                int l;
                Direction direction4;
                if (direction2 == direction) {
                    direction4 = direction;
                    l = randomSource.nextInt(3) + 2;
                } else {
                    mutableBlockPos.move(Direction.UP);
                    Direction[] directions = new Direction[]{direction2, Direction.UP};
                    direction4 = (Direction)Util.getRandom((Object[])directions, randomSource);
                    l = randomSource.nextInt(3) + 3;
                }

                int n;
                for(n = 0; n < j && this.placeCoralBlock(levelAccessor, randomSource, mutableBlockPos, blockState); ++n) {
                    mutableBlockPos.move(direction4);
                }

                mutableBlockPos.move(direction4.getOpposite());
                mutableBlockPos.move(Direction.UP);

                for(n = 0; n < l; ++n) {
                    mutableBlockPos.move(direction);
                    if (!this.placeCoralBlock(levelAccessor, randomSource, mutableBlockPos, blockState)) {
                        break;
                    }

                    if (randomSource.nextFloat() < 0.25F) {
                        mutableBlockPos.move(Direction.UP);
                    }
                }
            }

            return true;
        }
    }
}

