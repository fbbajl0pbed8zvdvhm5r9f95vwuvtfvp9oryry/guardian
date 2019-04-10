package net.minecraft.unmapped;

import com.google.common.base.Stopwatch;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.resource.manager.ResourceReloadListener;
import net.minecraft.util.Utils;
import net.minecraft.util.profiler.Profiler;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class C_3176637 extends C_4064883<C_3176637.C_5046762> {
    private static final Logger f_8718468 = LogManager.getLogger();
    private final Stopwatch f_6873628 = Stopwatch.createUnstarted();

    public C_3176637(
        ResourceManager resourceManager,
        List<ResourceReloadListener> list,
        Executor executor,
        Executor executor2,
        CompletableFuture<C_8987975> completableFuture
    ) {
        super(
            executor,
            executor2,
            resourceManager,
            list,
            (c_4125937, resourceManagerx, resourceReloadListener, executor2x, executor3) -> {
                AtomicLong atomicLong = new AtomicLong();
                AtomicLong atomicLong2 = new AtomicLong();
                Profiler profiler = new Profiler(Utils.getTimeNanos(), () -> 0);
                Profiler profiler2 = new Profiler(Utils.getTimeNanos(), () -> 0);
                CompletableFuture<Void> completableFuturex = resourceReloadListener.m_2814469(
                    c_4125937, resourceManagerx, profiler, profiler2, runnable -> executor2x.execute(() -> {
                        long l = Utils.getTimeNanos();
                        runnable.run();
                        atomicLong.addAndGet(Utils.getTimeNanos() - l);
                    }), runnable -> executor3.execute(() -> {
                        long l = Utils.getTimeNanos();
                        runnable.run();
                        atomicLong2.addAndGet(Utils.getTimeNanos() - l);
                    })
                );
                return completableFuturex.thenApplyAsync(
                    void_ -> new C_3176637.C_5046762(
                        resourceReloadListener.getClass().getSimpleName(), profiler.m_2227439(), profiler2.m_2227439(), atomicLong, atomicLong2
                    ),
                    executor2
                );
            },
            completableFuture
        );
        this.f_6873628.start();
        this.f_8870687.thenAcceptAsync(this::m_2565107, executor2);
    }

    private void m_2565107(List<C_3176637.C_5046762> list) {
        this.f_6873628.stop();
        int i = 0;
        f_8718468.info("Resource reload finished after " + this.f_6873628.elapsed(TimeUnit.MILLISECONDS) + " ms");

        for (C_3176637.C_5046762 c_5046762 : list) {
            C_8440064 c_8440064 = c_5046762.f_6178488;
            C_8440064 c_84400642 = c_5046762.f_8162255;
            int j = (int)(c_5046762.f_2066755.get() / 1000000.0);
            int k = (int)(c_5046762.f_2319815.get() / 1000000.0);
            int l = j + k;
            String string = c_5046762.f_7180041;
            f_8718468.info(string + " took approximately " + l + " ms (" + j + " ms preparing, " + k + " ms applying)");
            String string2 = c_8440064.m_0734266();
            if (string2.length() > 0) {
                f_8718468.debug(string + " preparations:\n" + string2);
            }

            String string3 = c_84400642.m_0734266();
            if (string3.length() > 0) {
                f_8718468.debug(string + " reload:\n" + string3);
            }

            f_8718468.info("----------");
            i += k;
        }

        f_8718468.info("Total blocking time: " + i + " ms");
    }

    public static class C_5046762 {
        private final String f_7180041;
        private final C_8440064 f_6178488;
        private final C_8440064 f_8162255;
        private final AtomicLong f_2066755;
        private final AtomicLong f_2319815;

        private C_5046762(String string, C_8440064 c_8440064, C_8440064 c_84400642, AtomicLong atomicLong, AtomicLong atomicLong2) {
            this.f_7180041 = string;
            this.f_6178488 = c_8440064;
            this.f_8162255 = c_84400642;
            this.f_2066755 = atomicLong;
            this.f_2319815 = atomicLong2;
        }
    }
}

