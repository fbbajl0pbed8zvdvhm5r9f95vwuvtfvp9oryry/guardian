package net.minecraft.unmapped;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Sets;
import com.mojang.datafixers.util.Either;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Function;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.server.ChunkHolder;
import net.minecraft.util.Utils;
import net.minecraft.util.math.ChunkPos;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class C_5409725 implements AutoCloseable, ChunkHolder.C_5701759 {
    private static final Logger f_9282935 = LogManager.getLogger();
    private final Map<C_6600273<?>, C_2369076<? extends Function<C_6600273<C_8987975>, ?>>> f_4456840;
    private final Set<C_6600273<?>> f_5352055;
    private final C_7154685<C_3004225.C_0574021> f_6633792;

    public C_5409725(List<C_6600273<?>> list, Executor executor, int i) {
        this.f_4456840 = list.stream().collect(Collectors.toMap(Function.identity(), c_6600273 -> new C_2369076<>(c_6600273.getName() + "_queue", i)));
        this.f_5352055 = Sets.newHashSet(list);
        this.f_6633792 = new C_7154685<>(new C_3004225.C_1872888(4), executor, "sorter");
    }

    public static C_5409725.C_6769437<Runnable> m_8601513(Runnable runnable, long l, IntSupplier intSupplier) {
        return new C_5409725.C_6769437<>(c_6600273 -> () -> {
            runnable.run();
            c_6600273.tell(C_8987975.f_8720562);
        }, l, intSupplier);
    }

    public static C_5409725.C_6769437<Runnable> m_0094145(ChunkHolder chunkHolder, Runnable runnable) {
        return m_8601513(runnable, chunkHolder.getPos().toLong(), chunkHolder::m_3991284);
    }

    public static C_5409725.C_9787737 m_2619593(Runnable runnable, long l, boolean bl) {
        return new C_5409725.C_9787737(runnable, l, bl);
    }

    public <T> C_6600273<C_5409725.C_6769437<T>> m_0163845(C_6600273<T> c_6600273, boolean bl) {
        return this.f_6633792
            .<C_6600273<C_5409725.C_6769437<T>>>m_8404206(
                c_66002732 -> new C_3004225.C_0574021(
                    0,
                    () -> {
                        this.m_3903617(c_6600273);
                        c_66002732.tell(
                            C_6600273.m_8092147(
                                "chunk priority sorter around " + c_6600273.getName(),
                                c_6769437 -> this.m_1783500(c_6600273, c_6769437.f_6873983, c_6769437.f_9332788, c_6769437.f_6974967, bl)
                            )
                        );
                    }
                )
            )
            .join();
    }

    public C_6600273<C_5409725.C_9787737> m_4668090(C_6600273<Runnable> c_6600273) {
        return this.f_6633792
            .<C_6600273<C_5409725.C_9787737>>m_8404206(
                c_66002732 -> new C_3004225.C_0574021(
                    0,
                    () -> c_66002732.tell(
                        C_6600273.m_8092147(
                            "chunk priority sorter around " + c_6600273.getName(),
                            c_9787737 -> this.m_9265766(c_6600273, c_9787737.f_3330765, c_9787737.f_0974155, c_9787737.f_8098587)
                        )
                    )
                )
            )
            .join();
    }

    @Override
    public void m_4439678(ChunkPos chunkPos, IntSupplier intSupplier, int i, IntConsumer intConsumer) {
        this.f_6633792.tell(new C_3004225.C_0574021(0, () -> {
            int j = intSupplier.getAsInt();
            this.f_4456840.values().forEach(c_2369076 -> c_2369076.m_9530975(j, chunkPos, i));
            intConsumer.accept(i);
        }));
    }

    private <T> void m_9265766(C_6600273<T> c_6600273, long l, Runnable runnable, boolean bl) {
        this.f_6633792.tell(new C_3004225.C_0574021(1, () -> {
            C_2369076<Function<C_6600273<C_8987975>, T>> c_2369076 = this.m_3903617(c_6600273);
            c_2369076.m_0899361(l, bl);
            if (this.f_5352055.remove(c_6600273)) {
                this.m_6966076(c_2369076, c_6600273);
            }

            runnable.run();
        }));
    }

    private <T> void m_1783500(C_6600273<T> c_6600273, Function<C_6600273<C_8987975>, T> function, long l, IntSupplier intSupplier, boolean bl) {
        this.f_6633792.tell(new C_3004225.C_0574021(2, () -> {
            C_2369076<Function<C_6600273<C_8987975>, T>> c_2369076 = this.m_3903617(c_6600273);
            int i = intSupplier.getAsInt();
            c_2369076.m_5376406(Optional.of(function), l, i);
            if (bl) {
                c_2369076.m_5376406(Optional.empty(), l, i);
            }

            if (this.f_5352055.remove(c_6600273)) {
                this.m_6966076(c_2369076, c_6600273);
            }
        }));
    }

    private <T> void m_6966076(C_2369076<Function<C_6600273<C_8987975>, T>> c_2369076, C_6600273<T> c_6600273) {
        this.f_6633792.tell(new C_3004225.C_0574021(3, () -> {
            Stream<Either<Function<C_6600273<C_8987975>, T>, Runnable>> stream = c_2369076.m_9224220();
            if (stream == null) {
                this.f_5352055.add(c_6600273);
            } else {
                Utils.m_7512452(stream.<CompletableFuture>map(either -> either.map(c_6600273::m_8404206, runnable -> {
                    runnable.run();
                    return CompletableFuture.completedFuture(C_8987975.f_8720562);
                })).collect(Collectors.toList())).thenAccept(list -> this.m_6966076(c_2369076, c_6600273));
            }
        }));
    }

    private <T> C_2369076<Function<C_6600273<C_8987975>, T>> m_3903617(C_6600273<T> c_6600273) {
        C_2369076<? extends Function<C_6600273<C_8987975>, ?>> c_2369076 = this.f_4456840.get(c_6600273);
        if (c_2369076 == null) {
            throw new IllegalArgumentException("No queue for: " + c_6600273);
        } else {
            return (C_2369076<Function<C_6600273<C_8987975>, T>>)c_2369076;
        }
    }

    @VisibleForTesting
    public String m_3685352() {
        return this.f_4456840
                .entrySet()
                .stream()
                .map(
                    entry -> entry.getKey().getName()
                        + "=["
                        + entry.getValue().m_6498012().stream().map(long_ -> long_ + ":" + new ChunkPos(long_)).collect(Collectors.joining(","))
                        + "]"
                )
                .collect(Collectors.joining(","))
            + ", s="
            + this.f_5352055.size();
    }

    @Override
    public void close() {
        this.f_4456840.keySet().forEach(C_6600273::close);
    }

    public static final class C_6769437<T> {
        private final Function<C_6600273<C_8987975>, T> f_6873983;
        private final long f_9332788;
        private final IntSupplier f_6974967;

        private C_6769437(Function<C_6600273<C_8987975>, T> function, long l, IntSupplier intSupplier) {
            this.f_6873983 = function;
            this.f_9332788 = l;
            this.f_6974967 = intSupplier;
        }
    }

    public static final class C_9787737 {
        private final Runnable f_0974155;
        private final long f_3330765;
        private final boolean f_8098587;

        private C_9787737(Runnable runnable, long l, boolean bl) {
            this.f_0974155 = runnable;
            this.f_3330765 = l;
            this.f_8098587 = bl;
        }
    }
}

