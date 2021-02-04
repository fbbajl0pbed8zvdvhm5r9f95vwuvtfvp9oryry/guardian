package net.minecraft;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntStack;
import java.util.function.Predicate;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public class class_5459 {
    public static class_5459.class_5460 method_30574(BlockPos blockPos, Direction.Axis axis, int i, Direction.Axis axis2, int j, Predicate<BlockPos> predicate) {
        BlockPos.Mutable mutable = blockPos.mutableCopy();
        Direction direction = Direction.get(Direction.AxisDirection.NEGATIVE, axis);
        Direction direction2 = direction.getOpposite();
        Direction direction3 = Direction.get(Direction.AxisDirection.NEGATIVE, axis2);
        Direction direction4 = direction3.getOpposite();
        int k = method_30575(predicate, mutable.set(blockPos), direction, i);
        int l = method_30575(predicate, mutable.set(blockPos), direction2, i);
        int m = k;
        class_5459.IntBounds[] intBoundss = new class_5459.IntBounds[m + 1 + l];
        intBoundss[m] = new class_5459.IntBounds(
            method_30575(predicate, mutable.set(blockPos), direction3, j), method_30575(predicate, mutable.set(blockPos), direction4, j)
        );
        int n = intBoundss[m].min;

        for (int o = 1; o <= k; o++) {
            class_5459.IntBounds intBounds = intBoundss[m - (o - 1)];
            intBoundss[m - o] = new class_5459.IntBounds(
                method_30575(predicate, mutable.set(blockPos).move(direction, o), direction3, intBounds.min),
                method_30575(predicate, mutable.set(blockPos).move(direction, o), direction4, intBounds.max)
            );
        }

        for (int p = 1; p <= l; p++) {
            class_5459.IntBounds intBounds2 = intBoundss[m + p - 1];
            intBoundss[m + p] = new class_5459.IntBounds(
                method_30575(predicate, mutable.set(blockPos).move(direction2, p), direction3, intBounds2.min),
                method_30575(predicate, mutable.set(blockPos).move(direction2, p), direction4, intBounds2.max)
            );
        }

        int q = 0;
        int r = 0;
        int s = 0;
        int t = 0;
        int[] is = new int[intBoundss.length];

        for (int u = n; u >= 0; u--) {
            for (int v = 0; v < intBoundss.length; v++) {
                class_5459.IntBounds intBounds3 = intBoundss[v];
                int w = n - intBounds3.min;
                int x = n + intBounds3.max;
                is[v] = u >= w && u <= x ? x + 1 - u : 0;
            }

            Pair<class_5459.IntBounds, Integer> pair = findLargestRectangle(is);
            class_5459.IntBounds intBounds4 = pair.getFirst();
            int y = 1 + intBounds4.max - intBounds4.min;
            int z = pair.getSecond();
            if (y * z > s * t) {
                q = intBounds4.min;
                r = u;
                s = y;
                t = z;
            }
        }

        return new class_5459.class_5460(blockPos.offset(axis, q - m).offset(axis2, r - n), s, t);
    }

    private static int method_30575(Predicate<BlockPos> predicate, BlockPos.Mutable mutable, Direction direction, int i) {
        int j = 0;

        while (j < i && predicate.test(mutable.move(direction))) {
            j++;
        }

        return j;
    }

    /**
     * Finds the largest rectangle within a histogram, where the vertical bars each have
     * width 1 and height specified in {@code heights}.
     * 
     * @implNote This implementation solves the problem using a stack. The
     * stack maintains a collection of height limits of rectangles that may grow as the
     * array iteration continues. When a new height is encountered, each position {@code p}
     * in the stack would be popped if the rectangle with height limit at position {@code
     * p} can no longer extend right. The popped rectangle becomes the return value if it
     * has a larger area than the current candidate.
     * 
     * <p>When the rectangle area is calculated, the range is between {@code p0 + 1}, where
     * {@code p0} is the current top of stack after popping rectangles that can no longer
     * extend, and the current iterated position {@code i}.
     * 
     * @return the base of the rectangle as an inclusive range and the height of the
     * rectangle packed in a pair
     * @see <a href="https://leetcode.com/problems/largest-rectangle-in-histogram">Largest
     * Rectangle in Histogram - LeetCode</a>
     * 
     * @param heights the heights of bars in the histogram
     */
    @VisibleForTesting
    static Pair<class_5459.IntBounds, Integer> findLargestRectangle(int[] heights) {
        int i = 0;
        int j = 0;
        int k = 0;
        IntStack intStack = new IntArrayList();
        intStack.push(0);

        for (int l = 1; l <= heights.length; l++) {
            int m = l == heights.length ? 0 : heights[l];

            while (!intStack.isEmpty()) {
                int n = heights[intStack.topInt()];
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

        return new Pair<>(new class_5459.IntBounds(i, j - 1), k);
    }

    public static class IntBounds {
        public final int min;
        public final int max;

        public IntBounds(int min, int max) {
            this.min = min;
            this.max = max;
        }

        @Override
        public String toString() {
            return "IntBounds{min=" + this.min + ", max=" + this.max + '}';
        }
    }

    public static class class_5460 {
        public final BlockPos field_25936;
        public final int field_25937;
        public final int field_25938;

        public class_5460(BlockPos blockPos, int i, int j) {
            this.field_25936 = blockPos;
            this.field_25937 = i;
            this.field_25938 = j;
        }
    }
}

