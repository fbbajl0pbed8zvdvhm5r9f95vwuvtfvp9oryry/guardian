package net.minecraft.world;

import com.google.common.base.Preconditions;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.util.math.BlockPos;

public final class Predicates {
    public static <T> Predicate<T> not(Predicate<T> predicate) {
        return new Predicates.Not<>(predicate);
    }

    public static <T> Predicate<T> or(Predicate<? super T>... predicates) {
        return new Predicates.Or<>(asList(predicates));
    }

    private static <T> List<T> asList(T... objects) {
        return asList(Arrays.asList(objects));
    }

    private static <T> List<T> asList(Iterable<T> iterable) {
        ArrayList<T> arrayList = new ArrayList<>();

        for (T object : iterable) {
            arrayList.add(Preconditions.checkNotNull(object));
        }

        return arrayList;
    }

    static class Not<T> implements Predicate<T> {
        private final Predicate<T> predicate;

        Not(Predicate<T> predicate) {
            this.predicate = Preconditions.checkNotNull(predicate);
        }

        @Override
        public boolean test(@Nullable T object, BlockView blockView, BlockPos blockPos) {
            return !this.predicate.test(object, blockView, blockPos);
        }
    }

    static class Or<T> implements Predicate<T> {
        private final List<? extends Predicate<? super T>> predicates;

        private Or(List<? extends Predicate<? super T>> list) {
            this.predicates = list;
        }

        @Override
        public boolean test(@Nullable T object, BlockView blockView, BlockPos blockPos) {
            for (int i = 0; i < this.predicates.size(); i++) {
                if (this.predicates.get(i).test(object, blockView, blockPos)) {
                    return true;
                }
            }

            return false;
        }
    }
}

