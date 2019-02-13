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

public class C_40459927 extends C_77204483<C_40459927.C_72749620> {
    private static final Logger f_30918458 = LogManager.getLogger();
    private final Stopwatch f_25019106 = Stopwatch.createUnstarted();

    public C_40459927(
        ResourceManager resourceManager,
        List<ResourceReloadListener> list,
        Executor executor,
        Executor executor2,
        CompletableFuture<C_75765617> completableFuture
    ) {
        super(
            executor,
            executor2,
            resourceManager,
            list,
            (c_61012229, resourceManagerx, resourceReloadListener, executor2x, executor3) -> {
                AtomicLong atomicLong = new AtomicLong();
                AtomicLong atomicLong2 = new AtomicLong();
                Profiler profiler = new Profiler(Utils.getTimeNanos(), () -> 0);
                Profiler profiler2 = new Profiler(Utils.getTimeNanos(), () -> 0);
                CompletableFuture<Void> completableFuturex = resourceReloadListener.m_24588393(
                    c_61012229, resourceManagerx, profiler, profiler2, runnable -> executor2x.execute(() -> {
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
                    void_ -> new C_40459927.C_72749620(
                        resourceReloadListener.getClass().getSimpleName(), profiler.m_58755692(), profiler2.m_58755692(), atomicLong, atomicLong2
                    ),
                    executor2
                );
            },
            completableFuture
        );
        this.f_25019106.start();
        this.f_09468671.thenAcceptAsync(this::m_05085979, executor2);
    }

    private void m_05085979(List<C_40459927.C_72749620> list) {
        this.f_25019106.stop();
        int i = 0;
        f_30918458.info("Resource reload finished after " + this.f_25019106.elapsed(TimeUnit.MILLISECONDS) + " ms");

        for (C_40459927.C_72749620 c_72749620 : list) {
            C_63290426 c_63290426 = c_72749620.f_41133229;
            C_63290426 c_632904262 = c_72749620.f_08130150;
            int j = (int)(c_72749620.f_17765754.get() / 1000000.0);
            int k = (int)(c_72749620.f_54826000.get() / 1000000.0);
            int l = j + k;
            String string = c_72749620.f_32478210;
            f_30918458.info(string + " took approximately " + l + " ms (" + j + " ms preparing, " + k + " ms applying)");
            String string2 = c_63290426.m_74989049();
            if (string2.length() > 0) {
                f_30918458.debug(string + " preparations:\n" + string2);
            }

            String string3 = c_632904262.m_74989049();
            if (string3.length() > 0) {
                f_30918458.debug(string + " reload:\n" + string3);
            }

            f_30918458.info("----------");
            i += k;
        }

        f_30918458.info("Total blocking time: " + i + " ms");
    }

    public static class C_72749620 {
        private final String f_32478210;
        private final C_63290426 f_41133229;
        private final C_63290426 f_08130150;
        private final AtomicLong f_17765754;
        private final AtomicLong f_54826000;

        private C_72749620(String string, C_63290426 c_63290426, C_63290426 c_632904262, AtomicLong atomicLong, AtomicLong atomicLong2) {
            this.f_32478210 = string;
            this.f_41133229 = c_63290426;
            this.f_08130150 = c_632904262;
            this.f_17765754 = atomicLong;
            this.f_54826000 = atomicLong2;
        }
    }
}

