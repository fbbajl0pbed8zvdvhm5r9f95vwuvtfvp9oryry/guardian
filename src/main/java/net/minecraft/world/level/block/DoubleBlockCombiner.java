package net.minecraft.world.level.block;

import java.util.function.BiPredicate;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DirectionProperty;

public class DoubleBlockCombiner {
    public static <S extends BlockEntity> NeighborCombineResult<S> combineWithNeigbour(BlockEntityType<S> blockEntityType, Function<BlockState, BlockType> function, Function<BlockState, Direction> function2, DirectionProperty directionProperty, BlockState blockState, LevelAccessor levelAccessor, BlockPos blockPos, BiPredicate<LevelAccessor, BlockPos> biPredicate) {
        S blockEntity = blockEntityType.getBlockEntity(levelAccessor, blockPos);
        if (blockEntity == null) {
            return Combiner::acceptNone;
        } else if (biPredicate.test(levelAccessor, blockPos)) {
            return Combiner::acceptNone;
        } else {
            BlockType blockType = (BlockType)function.apply(blockState);
            boolean bl = blockType == DoubleBlockCombiner.BlockType.SINGLE;
            boolean bl2 = blockType == DoubleBlockCombiner.BlockType.FIRST;
            if (bl) {
                return new NeighborCombineResult.Single(blockEntity);
            } else {
                BlockPos blockPos2 = blockPos.relative((Direction)function2.apply(blockState));
                BlockState blockState2 = levelAccessor.getBlockState(blockPos2);
                if (blockState2.getBlock() == blockState.getBlock()) {
                    BlockType blockType2 = (BlockType)function.apply(blockState2);
                    if (blockType2 != DoubleBlockCombiner.BlockType.SINGLE && blockType != blockType2 && blockState2.getValue(directionProperty) == blockState.getValue(directionProperty)) {
                        if (biPredicate.test(levelAccessor, blockPos2)) {
                            return Combiner::acceptNone;
                        }

                        S blockEntity2 = blockEntityType.getBlockEntity(levelAccessor, blockPos2);
                        if (blockEntity2 != null) {
                            S blockEntity3 = bl2 ? blockEntity : blockEntity2;
                            S blockEntity4 = bl2 ? blockEntity2 : blockEntity;
                            return new NeighborCombineResult.Double(blockEntity3, blockEntity4);
                        }
                    }
                }

                return new NeighborCombineResult.Single(blockEntity);
            }
        }
    }

    public interface NeighborCombineResult<S> {
        <T> T apply(Combiner<? super S, T> var1);

        public static final class Single<S> implements NeighborCombineResult<S> {
            private final S single;

            public Single(S object) {
                this.single = object;
            }

            public <T> T apply(Combiner<? super S, T> combiner) {
                return combiner.acceptSingle(this.single);
            }
        }

        public static final class Double<S> implements NeighborCombineResult<S> {
            private final S first;
            private final S second;

            public Double(S object, S object2) {
                this.first = object;
                this.second = object2;
            }

            public <T> T apply(Combiner<? super S, T> combiner) {
                return combiner.acceptDouble(this.first, this.second);
            }
        }
    }

    public interface Combiner<S, T> {
        T acceptDouble(S var1, S var2);

        T acceptSingle(S var1);

        T acceptNone();
    }

    public static enum BlockType {
        SINGLE,
        FIRST,
        SECOND;
    }
}

