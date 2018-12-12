package net.minecraft.unmapped;

import com.google.common.collect.Sets;
import com.mojang.datafixers.util.Pair;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Executor;
import java.util.function.Function;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.stream.Collectors;
import net.minecraft.server.ChunkHolder;
import net.minecraft.util.math.ChunkPos;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class C_27540468 implements AutoCloseable, ChunkHolder.C_05324453 {
    private static final Logger f_69924935 = LogManager.getLogger();
    private final Map<C_38572019<Runnable>, C_14553362> f_35392794;
    private final Set<C_38572019<Runnable>> f_41323164;
    private final C_38572019<Pair<Integer, Runnable>> f_14390735;

    public C_27540468(List<C_38572019<Runnable>> list, Executor executor) {
        this.f_35392794 = list.stream().collect(Collectors.toMap(Function.identity(), c_38572019 -> new C_14553362(c_38572019.m_19376994() + "_queue")));
        this.f_41323164 = Sets.newHashSet(list);
        this.f_14390735 = new C_38572019<>(new C_24368129.C_59531186<>(3), executor, "sorter");
    }

    @Override
    public void m_14867189(ChunkPos chunkPos, IntSupplier intSupplier, int i, IntConsumer intConsumer) {
        this.f_14390735.m_60618623(Pair.of(0, () -> {
            int j = intSupplier.getAsInt();
            this.f_35392794.values().forEach(c_14553362 -> c_14553362.m_88488027(j, chunkPos, i));
            intConsumer.accept(i);
        }));
    }

    public void m_18303189(C_38572019<Runnable> c_38572019, ChunkHolder chunkHolder, Runnable runnable) {
        this.m_59621498(c_38572019, runnable, chunkHolder.getPos(), chunkHolder::m_35511207);
    }

    public void m_59621498(C_38572019<Runnable> c_38572019, Runnable runnable, ChunkPos chunkPos, IntSupplier intSupplier) {
        this.f_14390735.m_60618623(Pair.of(1, () -> {
            C_14553362 c_14553362 = this.m_10117627(c_38572019);
            int i = intSupplier.getAsInt();
            c_14553362.m_39969797(runnable, chunkPos, i);
            if (this.f_41323164.remove(c_38572019)) {
                this.m_96309259(c_14553362, c_38572019);
            }
        }));
    }

    private void m_96309259(C_14553362 c_14553362, C_38572019<Runnable> c_38572019) {
        this.f_14390735.m_60618623(Pair.of(2, () -> {
            Runnable runnable = c_14553362.m_70453633();
            if (runnable == null) {
                this.f_41323164.add(c_38572019);
            } else {
                c_38572019.m_60618623(runnable);
                c_38572019.m_60618623(() -> this.m_96309259(c_14553362, c_38572019));
            }
        }));
    }

    protected C_14553362 m_10117627(C_38572019<Runnable> c_38572019) {
        C_14553362 c_14553362 = this.f_35392794.get(c_38572019);
        if (c_14553362 == null) {
            throw new IllegalArgumentException("No queue for: " + c_38572019);
        } else {
            return c_14553362;
        }
    }

    @Override
    public void close() {
        this.f_35392794.keySet().forEach(C_38572019::close);
    }
}

