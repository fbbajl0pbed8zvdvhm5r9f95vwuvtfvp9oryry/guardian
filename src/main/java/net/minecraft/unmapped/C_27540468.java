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

public class C_27540468 implements AutoCloseable, ChunkHolder.C_05324453 {
    private static final Logger f_69924935 = LogManager.getLogger();
    private final Map<C_70178026<?>, C_14553362<? extends Function<C_70178026<C_75765617>, ?>>> f_35392794;
    private final Set<C_70178026<?>> f_41323164;
    private final C_38572019<C_24368129.C_51074559> f_14390735;

    public C_27540468(List<C_70178026<?>> list, Executor executor, int i) {
        this.f_35392794 = list.stream().collect(Collectors.toMap(Function.identity(), c_70178026 -> new C_14553362<>(c_70178026.getName() + "_queue", i)));
        this.f_41323164 = Sets.newHashSet(list);
        this.f_14390735 = new C_38572019<>(new C_24368129.C_59531186(4), executor, "sorter");
    }

    public static C_27540468.C_86767446<Runnable> m_41418943(Runnable runnable, long l, IntSupplier intSupplier) {
        return new C_27540468.C_86767446<>(c_70178026 -> () -> {
            runnable.run();
            c_70178026.tell(C_75765617.INSTANCE);
        }, l, intSupplier);
    }

    public static C_27540468.C_86767446<Runnable> m_33300236(ChunkHolder chunkHolder, Runnable runnable) {
        return m_41418943(runnable, chunkHolder.getPos().toLong(), chunkHolder::m_35511207);
    }

    public static C_27540468.C_57027418 m_66232921(Runnable runnable, long l, boolean bl) {
        return new C_27540468.C_57027418(runnable, l, bl);
    }

    public <T> C_70178026<C_27540468.C_86767446<T>> m_18093623(C_70178026<T> c_70178026, boolean bl) {
        return this.f_14390735
            .<C_70178026<C_27540468.C_86767446<T>>>m_80194412(
                c_701780262 -> new C_24368129.C_51074559(
                    0,
                    () -> {
                        this.m_84344998(c_70178026);
                        c_701780262.tell(
                            C_70178026.m_90575566(
                                "chunk priority sorter around " + c_70178026.getName(),
                                c_86767446 -> this.m_59621498(c_70178026, c_86767446.f_67923257, c_86767446.f_83416862, c_86767446.f_82236198, bl)
                            )
                        );
                    }
                )
            )
            .join();
    }

    public C_70178026<C_27540468.C_57027418> m_32815870(C_70178026<Runnable> c_70178026) {
        return this.f_14390735
            .<C_70178026<C_27540468.C_57027418>>m_80194412(
                c_701780262 -> new C_24368129.C_51074559(
                    0,
                    () -> c_701780262.tell(
                        C_70178026.m_90575566(
                            "chunk priority sorter around " + c_70178026.getName(),
                            c_57027418 -> this.m_19704444(c_70178026, c_57027418.f_98573827, c_57027418.f_71086953, c_57027418.f_78610896)
                        )
                    )
                )
            )
            .join();
    }

    @Override
    public void m_14867189(ChunkPos chunkPos, IntSupplier intSupplier, int i, IntConsumer intConsumer) {
        this.f_14390735.tell(new C_24368129.C_51074559(0, () -> {
            int j = intSupplier.getAsInt();
            this.f_35392794.values().forEach(c_14553362 -> c_14553362.m_88488027(j, chunkPos, i));
            intConsumer.accept(i);
        }));
    }

    private <T> void m_19704444(C_70178026<T> c_70178026, long l, Runnable runnable, boolean bl) {
        this.f_14390735.tell(new C_24368129.C_51074559(1, () -> {
            C_14553362<Function<C_70178026<C_75765617>, T>> c_14553362 = this.m_84344998(c_70178026);
            c_14553362.m_16849198(l, bl);
            if (this.f_41323164.remove(c_70178026)) {
                this.m_72006769(c_14553362, c_70178026);
            }

            runnable.run();
        }));
    }

    private <T> void m_59621498(C_70178026<T> c_70178026, Function<C_70178026<C_75765617>, T> function, long l, IntSupplier intSupplier, boolean bl) {
        this.f_14390735.tell(new C_24368129.C_51074559(2, () -> {
            C_14553362<Function<C_70178026<C_75765617>, T>> c_14553362 = this.m_84344998(c_70178026);
            int i = intSupplier.getAsInt();
            c_14553362.m_39969797(Optional.of(function), l, i);
            if (bl) {
                c_14553362.m_39969797(Optional.empty(), l, i);
            }

            if (this.f_41323164.remove(c_70178026)) {
                this.m_72006769(c_14553362, c_70178026);
            }
        }));
    }

    private <T> void m_72006769(C_14553362<Function<C_70178026<C_75765617>, T>> c_14553362, C_70178026<T> c_70178026) {
        this.f_14390735.tell(new C_24368129.C_51074559(3, () -> {
            Stream<Either<Function<C_70178026<C_75765617>, T>, Runnable>> stream = c_14553362.m_48736842();
            if (stream == null) {
                this.f_41323164.add(c_70178026);
            } else {
                Utils.m_53647348(stream.<CompletableFuture>map(either -> either.map(c_70178026::m_80194412, runnable -> {
                    runnable.run();
                    return CompletableFuture.completedFuture(C_75765617.INSTANCE);
                })).collect(Collectors.toList())).thenAccept(list -> this.m_72006769(c_14553362, c_70178026));
            }
        }));
    }

    private <T> C_14553362<Function<C_70178026<C_75765617>, T>> m_84344998(C_70178026<T> c_70178026) {
        C_14553362<? extends Function<C_70178026<C_75765617>, ?>> c_14553362 = this.f_35392794.get(c_70178026);
        if (c_14553362 == null) {
            throw new IllegalArgumentException("No queue for: " + c_70178026);
        } else {
            return (C_14553362<Function<C_70178026<C_75765617>, T>>)c_14553362;
        }
    }

    @VisibleForTesting
    public String m_11542918() {
        return this.f_35392794
                .entrySet()
                .stream()
                .map(
                    entry -> entry.getKey().getName()
                        + "=["
                        + entry.getValue().m_30586856().stream().map(long_ -> long_ + ":" + new ChunkPos(long_)).collect(Collectors.joining(","))
                        + "]"
                )
                .collect(Collectors.joining(","))
            + ", s="
            + this.f_41323164.size();
    }

    @Override
    public void close() {
        this.f_35392794.keySet().forEach(C_70178026::close);
    }

    public static final class C_57027418 {
        private final Runnable f_71086953;
        private final long f_98573827;
        private final boolean f_78610896;

        private C_57027418(Runnable runnable, long l, boolean bl) {
            this.f_71086953 = runnable;
            this.f_98573827 = l;
            this.f_78610896 = bl;
        }
    }

    public static final class C_86767446<T> {
        private final Function<C_70178026<C_75765617>, T> f_67923257;
        private final long f_83416862;
        private final IntSupplier f_82236198;

        private C_86767446(Function<C_70178026<C_75765617>, T> function, long l, IntSupplier intSupplier) {
            this.f_67923257 = function;
            this.f_83416862 = l;
            this.f_82236198 = intSupplier;
        }
    }
}

