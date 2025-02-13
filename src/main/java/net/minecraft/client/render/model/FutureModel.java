package net.minecraft.client.render.model;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.BiFunction;
import javax.annotation.Nullable;
import net.minecraft.util.Util;
import net.minecraft.util.math.MathHelper;

public class FutureModel {
    private static final int MAX_TASKS = 16;

    public static <K, U, V> CompletableFuture<Map<K, V>> newTask(Map<K, U> futures, BiFunction<K, U, V> function, int i, Executor exec) {
        int j = futures.size();
        if (j == 0) {
            return CompletableFuture.completedFuture(Map.of());
        } else if (j == 1) {
            Map.Entry<K, U> entry = futures.entrySet().iterator().next();
            K object = entry.getKey();
            U object2 = entry.getValue();
            return CompletableFuture.supplyAsync(() -> {
                V object3 = function.apply(object, object2);
                return object3 != null ? Map.of(object, object3) : Map.of();
            }, exec);
        } else {
            FutureModel.Entry<K, U, V> entry2 = j <= i ? new FutureModel.Single<>(function, j) : new FutureModel.Batch<>(function, j, i);
            return entry2.newTasks(futures, exec);
        }
    }

    public static <K, U, V> CompletableFuture<Map<K, V>> newTask(Map<K, U> futures, BiFunction<K, U, V> function, Executor exec) {
        int i = Util.getAvailableBackgroundThreads() * 16;
        return newTask(futures, function, i, exec);
    }

    static class Batch<K, U, V> extends FutureModel.Entry<K, U, V> {
        private final Map<K, V> entries;
        private final int size;
        private final int start;

        Batch(BiFunction<K, U, V> biFunction, int i, int j) {
            super(biFunction, i, j);
            this.entries = new HashMap<>(i);
            this.size = MathHelper.ceilDiv(i, j);
            int k = this.size * j;
            int l = k - i;
            this.start = j - l;
            assert this.start > 0 && this.start <= j;
        }

        @Override
        protected CompletableFuture<?> newBatch(FutureModel.Future<K, U, V> futures, int i, int j, Executor exec) {
            int k = j - i;
            assert k == this.size || k == this.size - 1;
            return CompletableFuture.runAsync(newTask(this.entries, i, j, futures), exec);
        }

        @Override
        protected int getLastIndex(int i) {
            return i < this.start ? this.size : this.size - 1;
        }

        private static <K, U, V> Runnable newTask(Map<K, V> futures, int size, int maxCount, FutureModel.Future<K, U, V> entry) {
            return () -> {
                for (int k = size; k < maxCount; k++) {
                    entry.apply(k);
                }

                synchronized (futures) {
                    for (int l = size; l < maxCount; l++) {
                        entry.copy(l, futures);
                    }
                }
            };
        }

        @Override
        protected CompletableFuture<Map<K, V>> addLastTask(CompletableFuture<?> future, FutureModel.Future<K, U, V> entry) {
            Map<K, V> map = this.entries;
            return future.thenApply(obj -> map);
        }
    }

    abstract static class Entry<K, U, V> {
        private int lastBatch;
        private int index;
        private final CompletableFuture<?>[] futures;
        private int batch;
        private final FutureModel.Future<K, U, V> entry;

        Entry(BiFunction<K, U, V> function, int size, int startAt) {
            this.entry = new FutureModel.Future<>(function, size);
            this.futures = new CompletableFuture[startAt];
        }

        private int nextSize() {
            return this.index - this.lastBatch;
        }

        public CompletableFuture<Map<K, V>> newTasks(Map<K, U> future, Executor exec) {
            future.forEach((key, value) -> {
                this.entry.put(this.index++, (K)key, (U)value);
                if (this.nextSize() == this.getLastIndex(this.batch)) {
                    this.futures[this.batch++] = this.newBatch(this.entry, this.lastBatch, this.index, exec);
                    this.lastBatch = this.index;
                }
            });
            assert this.index == this.entry.keySize();
            assert this.lastBatch == this.index;
            assert this.batch == this.futures.length;
            return this.addLastTask(CompletableFuture.allOf(this.futures), this.entry);
        }

        protected abstract int getLastIndex(int i);

        protected abstract CompletableFuture<?> newBatch(FutureModel.Future<K, U, V> futures, int i, int j, Executor exec);

        protected abstract CompletableFuture<Map<K, V>> addLastTask(CompletableFuture<?> future, FutureModel.Future<K, U, V> entry);
    }

    record Future<K, U, V>(BiFunction<K, U, V> operation, Object[] keys, Object[] values) {
        public Future(BiFunction<K, U, V> function, int size) {
            this(function, new Object[size], new Object[size]);
        }

        public void put(int index, K key, U value) {
            this.keys[index] = key;
            this.values[index] = value;
        }

        @Nullable
        private K getKey(int index) {
            return (K)this.keys[index];
        }

        @Nullable
        private V getValue(int index) {
            return (V)this.values[index];
        }

        @Nullable
        private U getUValue(int index) {
            return (U)this.values[index];
        }

        public void apply(int index) {
            this.values[index] = this.operation.apply(this.getKey(index), this.getUValue(index));
        }

        public void copy(int index, Map<K, V> futures) {
            V object = this.getValue(index);
            if (object != null) {
                K object2 = this.getKey(index);
                futures.put(object2, object);
            }
        }

        public int keySize() {
            return this.keys.length;
        }
    }

    static class Single<K, U, V> extends FutureModel.Entry<K, U, V> {
        Single(BiFunction<K, U, V> function, int i) {
            super(function, i, i);
        }

        @Override
        protected int getLastIndex(int i) {
            return 1;
        }

        @Override
        protected CompletableFuture<?> newBatch(FutureModel.Future<K, U, V> futures, int i, int j, Executor exec) {
            assert i + 1 == j;
            return CompletableFuture.runAsync(() -> futures.apply(i), exec);
        }

        @Override
        protected CompletableFuture<Map<K, V>> addLastTask(CompletableFuture<?> future, FutureModel.Future<K, U, V> entry) {
            return future.thenApply(obj -> {
                Map<K, V> map = new HashMap<>(entry.keySize());

                for (int i = 0; i < entry.keySize(); i++) {
                    entry.copy(i, map);
                }

                return map;
            });
        }
    }
}

