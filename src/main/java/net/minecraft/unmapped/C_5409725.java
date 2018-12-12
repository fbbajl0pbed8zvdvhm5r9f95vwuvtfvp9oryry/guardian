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

public class C_5409725 implements AutoCloseable, ChunkHolder.C_5701759 {
    private static final Logger f_9282935 = LogManager.getLogger();
    private final Map<C_7154685<Runnable>, C_2369076> f_4456840;
    private final Set<C_7154685<Runnable>> f_5352055;
    private final C_7154685<Pair<Integer, Runnable>> f_6633792;

    public C_5409725(List<C_7154685<Runnable>> list, Executor executor) {
        this.f_4456840 = list.stream().collect(Collectors.toMap(Function.identity(), c_7154685 -> new C_2369076(c_7154685.m_5225282() + "_queue")));
        this.f_5352055 = Sets.newHashSet(list);
        this.f_6633792 = new C_7154685<>(new C_3004225.C_1872888<>(3), executor, "sorter");
    }

    @Override
    public void m_4439678(ChunkPos chunkPos, IntSupplier intSupplier, int i, IntConsumer intConsumer) {
        this.f_6633792.m_6685206(Pair.of(0, () -> {
            int j = intSupplier.getAsInt();
            this.f_4456840.values().forEach(c_2369076 -> c_2369076.m_9530975(j, chunkPos, i));
            intConsumer.accept(i);
        }));
    }

    public void m_5899217(C_7154685<Runnable> c_7154685, ChunkHolder chunkHolder, Runnable runnable) {
        this.m_1783500(c_7154685, runnable, chunkHolder.getPos(), chunkHolder::m_3991284);
    }

    public void m_1783500(C_7154685<Runnable> c_7154685, Runnable runnable, ChunkPos chunkPos, IntSupplier intSupplier) {
        this.f_6633792.m_6685206(Pair.of(1, () -> {
            C_2369076 c_2369076 = this.m_4715085(c_7154685);
            int i = intSupplier.getAsInt();
            c_2369076.m_5376406(runnable, chunkPos, i);
            if (this.f_5352055.remove(c_7154685)) {
                this.m_1274808(c_2369076, c_7154685);
            }
        }));
    }

    private void m_1274808(C_2369076 c_2369076, C_7154685<Runnable> c_7154685) {
        this.f_6633792.m_6685206(Pair.of(2, () -> {
            Runnable runnable = c_2369076.m_4386384();
            if (runnable == null) {
                this.f_5352055.add(c_7154685);
            } else {
                c_7154685.m_6685206(runnable);
                c_7154685.m_6685206(() -> this.m_1274808(c_2369076, c_7154685));
            }
        }));
    }

    protected C_2369076 m_4715085(C_7154685<Runnable> c_7154685) {
        C_2369076 c_2369076 = this.f_4456840.get(c_7154685);
        if (c_2369076 == null) {
            throw new IllegalArgumentException("No queue for: " + c_7154685);
        } else {
            return c_2369076;
        }
    }

    @Override
    public void close() {
        this.f_4456840.keySet().forEach(C_7154685::close);
    }
}

