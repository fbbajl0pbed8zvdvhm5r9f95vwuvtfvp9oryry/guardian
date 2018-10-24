package net.minecraft.server;

import com.google.common.collect.Queues;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import net.minecraft.unmapped.C_04050123;
import net.minecraft.unmapped.C_23010493;
import net.minecraft.unmapped.C_41719563;
import net.minecraft.util.logging.UncaughtExceptionLogger;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.LightType;
import net.minecraft.world.chunk.ChunkNibbleStorage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ChunkMap extends C_04050123 implements C_41719563, AutoCloseable {
    private static final Logger f_97466611 = LogManager.getLogger();
    private final Queue<Runnable> f_44843264 = Queues.newConcurrentLinkedQueue();
    private final Queue<Runnable> f_34091220 = Queues.newConcurrentLinkedQueue();
    private final Queue<Runnable> f_39347120 = Queues.newConcurrentLinkedQueue();
    private final BlockingQueue<Runnable> f_70278702;
    private final ExecutorService f_29370820;
    private volatile CompletableFuture<Void> f_79408521 = CompletableFuture.completedFuture(null);
    private final Consumer<Collection<Runnable>> f_62660372;

    public ChunkMap(C_23010493 c_23010493, Consumer<Collection<Runnable>> consumer, boolean bl) {
        super(c_23010493, bl);
        this.f_62660372 = consumer;
        this.f_70278702 = new LinkedBlockingQueue<>();
        this.f_29370820 = new ThreadPoolExecutor(
            1,
            1,
            0L,
            TimeUnit.MILLISECONDS,
            this.f_70278702,
            new ThreadFactoryBuilder().setNameFormat("Light executor %s").setUncaughtExceptionHandler(new UncaughtExceptionLogger(f_97466611)).build()
        );
    }

    protected CompletableFuture<Void> m_24100397() {
        if (this.f_79408521.isDone() && (!this.f_39347120.isEmpty() || !this.f_34091220.isEmpty() || !this.f_44843264.isEmpty() || super.m_56287915())) {
            Queue<Runnable> queue = new ArrayDeque<>(this.f_39347120.size());

            Runnable runnable;
            while ((runnable = this.f_39347120.poll()) != null) {
                queue.add(runnable);
            }

            List<Runnable> list = new ArrayList<>(this.f_34091220.size());

            while ((runnable = this.f_34091220.poll()) != null) {
                list.add(runnable);
            }

            while ((runnable = this.f_44843264.poll()) != null) {
                this.f_29370820.execute(runnable);
            }

            this.m_21235404(Integer.MAX_VALUE, true, true);
            list.forEach(this.f_29370820::execute);
            this.f_79408521 = CompletableFuture.runAsync(() -> this.f_62660372.accept(queue), this.f_29370820);
        }

        return this.f_79408521;
    }

    @Override
    public boolean m_56287915() {
        return !this.f_70278702.isEmpty() || !this.f_44843264.isEmpty() || !this.f_34091220.isEmpty() || !this.f_39347120.isEmpty();
    }

    public void m_15290128(Runnable runnable) {
        this.f_39347120.add(runnable);
    }

    @Override
    public void close() throws InterruptedException {
        this.f_29370820.shutdown();
        if (!this.f_29370820.awaitTermination(3L, TimeUnit.SECONDS)) {
            this.f_29370820.shutdownNow();
        }
    }

    @Override
    public void m_19826746(BlockPos blockPos) {
        this.f_34091220.add(() -> super.m_19826746(blockPos));
    }

    @Override
    public void m_53998397(BlockPos blockPos, int i) {
        this.f_44843264.add(() -> super.m_53998397(blockPos, i));
    }

    @Override
    public int m_21235404(int i, boolean bl, boolean bl2) {
        this.f_29370820.execute(() -> super.m_21235404(i, bl, bl2));
        return 0;
    }

    @Override
    public void m_45169760(int i, int j, int k, boolean bl) {
        this.f_44843264.add(() -> super.m_45169760(i, j, k, bl));
    }

    @Override
    public void m_60985086(int i, int j, boolean bl) {
        this.f_44843264.add(() -> super.m_60985086(i, j, bl));
    }

    @Override
    public void m_99490266(LightType lightType, int i, int j, int k, ChunkNibbleStorage chunkNibbleStorage) {
        this.f_44843264.add(() -> super.m_99490266(lightType, i, j, k, chunkNibbleStorage));
    }
}

