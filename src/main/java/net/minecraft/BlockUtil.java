package net.minecraft;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntStack;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class BlockUtil {
    public static FoundRectangle getLargestRectangleAround(BlockPos blockPos, Direction.Axis axis, int i, Direction.Axis axis2, int j, Predicate<BlockPos> predicate) {
        BlockPos.MutableBlockPos mutableBlockPos = blockPos.mutable();
        Direction direction = Direction.get(Direction.AxisDirection.NEGATIVE, axis);
        Direction direction2 = direction.getOpposite();
        Direction direction3 = Direction.get(Direction.AxisDirection.NEGATIVE, axis2);
        Direction direction4 = direction3.getOpposite();
        int k = getLimit(predicate, mutableBlockPos.set(blockPos), direction, i);
        int l = getLimit(predicate, mutableBlockPos.set(blockPos), direction2, i);
        int m = k;
        IntBounds[] intBoundss = new IntBounds[k + 1 + l];
        intBoundss[k] = new IntBounds(getLimit(predicate, mutableBlockPos.set(blockPos), direction3, j), getLimit(predicate, mutableBlockPos.set(blockPos), direction4, j));
        int n = intBoundss[k].min;

        int q;
        IntBounds intBounds2;
        for(q = 1; q <= k; ++q) {
            intBounds2 = intBoundss[m - (q - 1)];
            intBoundss[m - q] = new IntBounds(getLimit(predicate, mutableBlockPos.set(blockPos).move(direction, q), direction3, intBounds2.min), getLimit(predicate, mutableBlockPos.set(blockPos).move(direction, q), direction4, intBounds2.max));
        }

        for(q = 1; q <= l; ++q) {
            intBounds2 = intBoundss[m + q - 1];
            intBoundss[m + q] = new IntBounds(getLimit(predicate, mutableBlockPos.set(blockPos).move(direction2, q), direction3, intBounds2.min), getLimit(predicate, mutableBlockPos.set(blockPos).move(direction2, q), direction4, intBounds2.max));
        }

        q = 0;
        int r = 0;
        int s = 0;
        int t = 0;
        int[] is = new int[intBoundss.length];

        for(int u = n; u >= 0; --u) {
            IntBounds intBounds4;
            int y;
            int z;
            for(int v = 0; v < intBoundss.length; ++v) {
                intBounds4 = intBoundss[v];
                y = n - intBounds4.min;
                z = n + intBounds4.max;
                is[v] = u >= y && u <= z ? z + 1 - u : 0;
            }

            Pair<IntBounds, Integer> pair = getMaxRectangleLocation(is);
            intBounds4 = (IntBounds)pair.getFirst();
            y = 1 + intBounds4.max - intBounds4.min;
            z = (Integer)pair.getSecond();
            if (y * z > s * t) {
                q = intBounds4.min;
                r = u;
                s = y;
                t = z;
            }
        }

        return new FoundRectangle(blockPos.relative(axis, q - m).relative(axis2, r - n), s, t);
    }

    private static int getLimit(Predicate<BlockPos> predicate, BlockPos.MutableBlockPos mutableBlockPos, Direction direction, int i) {
        int j;
        for(j = 0; j < i && predicate.test(mutableBlockPos.move(direction)); ++j) {
        }

        return j;
    }

    @VisibleForTesting
    static Pair<IntBounds, Integer> getMaxRectangleLocation(int[] is) {
        int i = 0;
        int j = 0;
        int k = 0;
        IntStack intStack = new IntArrayList();
        intStack.push(0);

        for(int l = 1; l <= is.length; ++l) {
            int m = l == is.length ? 0 : is[l];

            while(!intStack.isEmpty()) {
                int n = is[intStack.topInt()];
                if (m >= n) {
                    intStack.push(l);
                    break;
                }

                intStack.popInt();
                int o = intStack.isEmpty() ? 0 : intStack.topInt() + 1;
                if (n * (l - o) > k * (j - i)) {
                    j = l;
                    i = o;
                    k = n;
                }
            }

            if (intStack.isEmpty()) {
                intStack.push(l);
            }
        }

        return new Pair(new IntBounds(i, j - 1), k);
    }

    public static Optional<BlockPos> getTopConnectedBlock(BlockGetter blockGetter, BlockPos blockPos, Block block, Direction direction, Block block2) {
        BlockPos.MutableBlockPos mutableBlockPos = blockPos.mutable();

        BlockState blockState;
        do {
            mutableBlockPos.move(direction);
            blockState = blockGetter.getBlockState(mutableBlockPos);
        } while(blockState.is(block));

        return blockState.is(block2) ? Optional.of(mutableBlockPos) : Optional.empty();
    }

    public static class FoundRectangle {
        public final BlockPos minCorner;
        public final int axis1Size;
        public final int axis2Size;

        public FoundRectangle(BlockPos blockPos, int i, int j) {
            this.minCorner = blockPos;
            this.axis1Size = i;
            this.axis2Size = j;
        }
    }

    public static class IntBounds {
        public final int min;
        public final int max;

        public IntBounds(int i, int j) {
            this.min = i;
            this.max = j;
        }

        public String toString() {
            return "IntBounds{min=" + this.min + ", max=" + this.max + '}';
        }
    }
}

