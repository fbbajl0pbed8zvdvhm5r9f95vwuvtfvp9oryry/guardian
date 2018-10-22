package net.minecraft;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Streams;
import com.google.common.util.concurrent.MoreExecutors;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.ForkJoinWorkerThread;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class class_3452<K, T extends class_3455<K, T>, R> {
    private static final Logger field_16633 = LogManager.getLogger();
    protected final ExecutorService field_16632;
    private final ExecutorService field_16634;
    private final AtomicInteger field_16635 = new AtomicInteger(1);
    private final List<CompletableFuture<R>> field_16636 = Lists.newArrayList();
    private CompletableFuture<R> field_16637 = CompletableFuture.completedFuture(null);
    private CompletableFuture<R> field_16638 = CompletableFuture.completedFuture(null);
    private final Supplier<Map<T, CompletableFuture<R>>> field_16639;
    private final Supplier<Map<T, CompletableFuture<Void>>> field_16640;
    private final T field_16641;

    public class_3452(String string, int i, T lvt3, Supplier<Map<T, CompletableFuture<R>>> supplier, Supplier<Map<T, CompletableFuture<Void>>> supplier2) {
        this.field_16641 = lvt3;
        this.field_16639 = supplier;
        this.field_16640 = supplier2;
        if (i == 0) {
            this.field_16632 = MoreExecutors.newDirectExecutorService();
        } else {
            this.field_16632 = Executors.newSingleThreadExecutor(new class_3451(string + "-Scheduler"));
        }

        if (i <= 1) {
            this.field_16634 = MoreExecutors.newDirectExecutorService();
        } else {
            this.field_16634 = new ForkJoinPool(i - 1, forkJoinPool -> new ForkJoinWorkerThread(forkJoinPool) {
                {
                    this.setName(string + "-Worker-" + class_3452.this.field_16635.getAndIncrement());
                }
            }, (thread, throwable) -> field_16633.error(String.format("Caught exception in thread %s", thread), throwable), true);
        }
    }

    public CompletableFuture<R> method_15482(K object) {
        CompletableFuture<R> completableFuture = this.field_16637;
        Supplier<CompletableFuture<R>> supplier = () -> this.method_15493(object).method_15507(completableFuture, this.field_16641);
        CompletableFuture<CompletableFuture<R>> completableFuture2 = CompletableFuture.supplyAsync(supplier, this.field_16632);
        CompletableFuture<R> completableFuture3 = completableFuture2.thenComposeAsync(completableFuturex -> completableFuturex, this.field_16634);
        this.field_16636.add(completableFuture3);
        return completableFuture3;
    }

    public CompletableFuture<R> method_15480() {
        CompletableFuture<R> completableFuture = this.field_16636.remove(this.field_16636.size() - 1);
        CompletableFuture<R> completableFuture2 = CompletableFuture.allOf(this.field_16636.toArray(new CompletableFuture[0]))
            .thenCompose(void_ -> completableFuture);
        this.field_16638 = completableFuture2;
        this.field_16636.clear();
        this.field_16637 = completableFuture2;
        return completableFuture2;
    }

    protected class_3452.class_3453 method_15493(K object) {
        return this.method_15486(object, true);
    }

    @Nullable
    protected abstract class_3452.class_3453 method_15486(K object, boolean bl);

    public void method_15491() throws InterruptedException {
        this.field_16632.shutdown();
        this.field_16632.awaitTermination(1L, TimeUnit.DAYS);
        this.field_16634.shutdown();
        this.field_16634.awaitTermination(1L, TimeUnit.DAYS);
    }

    protected abstract R method_15484(K object, T var2, Map<K, R> map);

    @Nullable
    public R method_15495(K object, boolean bl) {
        class_3452<K, T, R>.class_3453 lvt3 = this.method_15486(object, bl);
        return (R)(lvt3 != null ? lvt3.method_15499() : null);
    }

    public CompletableFuture<R> method_15496() {
        CompletableFuture<R> completableFuture = this.field_16638;
        return completableFuture.thenApply(object -> (R)object);
    }

    protected abstract void method_15494(K object, class_3452.class_3453 var2);

    protected abstract class_3452.class_3453 method_15483(K object, class_3452.class_3453 var2);

    public final class class_3453 {
        private final Map<T, CompletableFuture<R>> field_16645 = class_3452.this.field_16639.get();
        private final K field_16646;
        private final R field_16647;

        public class_3453(K object, R object2, T lvt4) {
            this.field_16646 = object;
            this.field_16647 = object2;

            while (lvt4 != null) {
                this.field_16645.put(lvt4, CompletableFuture.completedFuture(object2));
                lvt4 = lvt4.method_15512();
            }
        }

        public R method_15499() {
            return this.field_16647;
        }

        private CompletableFuture<R> method_15507(CompletableFuture<R> completableFuture, T lvt2) {
            Map<K, CompletableFuture<R>> map = new ConcurrentHashMap<>();
            return this.field_16645
                .computeIfAbsent(
                    lvt2,
                    lvt4 -> {
                        if (lvt2.method_15512() == null) {
                            return CompletableFuture.completedFuture(this.field_16647);
                        }

                        lvt2.method_15513(
                            this.field_16646,
                            (object, lvt4x) -> {
                                CompletableFuture var10000 = map.put(
                                    object,
                                    class_3452.this.method_15483(object, class_3452.this.method_15493(object)).method_15507(completableFuture, (T)lvt4x)
                                );
                            }
                        );
                        CompletableFuture<?>[] completableFutures = Streams.concat(Stream.of(completableFuture), map.values().stream())
                            .toArray(CompletableFuture[]::new);
                        CompletableFuture<R> completableFuture2 = CompletableFuture.allOf(completableFutures)
                            .thenApplyAsync(void_ -> class_3452.this.method_15484(this.field_16646, lvt2, Maps.transformValues(map, completableFuturexx -> {
                                try {
                                    return (R)completableFuturexx.get();
                                } catch (InterruptedException | ExecutionException exception) {
                                    throw new RuntimeException(exception);
                                }
                            })), class_3452.this.field_16634)
                            .thenApplyAsync(object -> {
                                for (K object2 : map.keySet()) {
                                    class_3452.this.method_15494(object2, class_3452.this.method_15493(object2));
                                }

                                return (R)object;
                            }, class_3452.this.field_16632);
                        this.field_16645.put(lvt2, completableFuture2);
                        return completableFuture2;
                    }
                );
        }
    }
}

