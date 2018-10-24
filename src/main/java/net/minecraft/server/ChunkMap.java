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
import net.minecraft.unmapped.C_1531917;
import net.minecraft.unmapped.C_4983465;
import net.minecraft.unmapped.C_5079592;
import net.minecraft.util.logging.UncaughtExceptionLogger;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.LightType;
import net.minecraft.world.chunk.ChunkNibbleStorage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ChunkMap extends C_5079592 implements C_1531917, AutoCloseable {
    private static final Logger f_8884322 = LogManager.getLogger();
    private final Queue<Runnable> f_8795470 = Queues.newConcurrentLinkedQueue();
    private final Queue<Runnable> f_8783648 = Queues.newConcurrentLinkedQueue();
    private final Queue<Runnable> f_8934829 = Queues.newConcurrentLinkedQueue();
    private final BlockingQueue<Runnable> f_4214071;
    private final ExecutorService f_8402192;
    private volatile CompletableFuture<Void> f_3197379 = CompletableFuture.completedFuture(null);
    private final Consumer<Collection<Runnable>> f_3522464;

    public ChunkMap(C_4983465 c_4983465, Consumer<Collection<Runnable>> consumer, boolean bl) {
        super(c_4983465, bl);
        this.f_3522464 = consumer;
        this.f_4214071 = new LinkedBlockingQueue<>();
        this.f_8402192 = new ThreadPoolExecutor(
            1,
            1,
            0L,
            TimeUnit.MILLISECONDS,
            this.f_4214071,
            new ThreadFactoryBuilder().setNameFormat("Light executor %s").setUncaughtExceptionHandler(new UncaughtExceptionLogger(f_8884322)).build()
        );
    }

    protected CompletableFuture<Void> m_9888070() {
        if (this.f_3197379.isDone() && (!this.f_8934829.isEmpty() || !this.f_8783648.isEmpty() || !this.f_8795470.isEmpty() || super.m_9257012())) {
            Queue<Runnable> queue = new ArrayDeque<>(this.f_8934829.size());

            Runnable runnable;
            while ((runnable = this.f_8934829.poll()) != null) {
                queue.add(runnable);
            }

            List<Runnable> list = new ArrayList<>(this.f_8783648.size());

            while ((runnable = this.f_8783648.poll()) != null) {
                list.add(runnable);
            }

            while ((runnable = this.f_8795470.poll()) != null) {
                this.f_8402192.execute(runnable);
            }

            this.m_6588904(Integer.MAX_VALUE, true, true);
            list.forEach(this.f_8402192::execute);
            this.f_3197379 = CompletableFuture.runAsync(() -> this.f_3522464.accept(queue), this.f_8402192);
        }

        return this.f_3197379;
    }

    @Override
    public boolean m_9257012() {
        return !this.f_4214071.isEmpty() || !this.f_8795470.isEmpty() || !this.f_8783648.isEmpty() || !this.f_8934829.isEmpty();
    }

    public void m_1716694(Runnable runnable) {
        this.f_8934829.add(runnable);
    }

    @Override
    public void close() throws InterruptedException {
        this.f_8402192.shutdown();
        if (!this.f_8402192.awaitTermination(3L, TimeUnit.SECONDS)) {
            this.f_8402192.shutdownNow();
        }
    }

    @Override
    public void m_2065530(BlockPos blockPos) {
        this.f_8783648.add(() -> super.m_2065530(blockPos));
    }

    @Override
    public void m_6088664(BlockPos blockPos, int i) {
        this.f_8795470.add(() -> super.m_6088664(blockPos, i));
    }

    @Override
    public int m_6588904(int i, boolean bl, boolean bl2) {
        this.f_8402192.execute(() -> super.m_6588904(i, bl, bl2));
        return 0;
    }

    @Override
    public void m_3567210(int i, int j, int k, boolean bl) {
        this.f_8795470.add(() -> super.m_3567210(i, j, k, bl));
    }

    @Override
    public void m_0306347(int i, int j, boolean bl) {
        this.f_8795470.add(() -> super.m_0306347(i, j, bl));
    }

    @Override
    public void m_2414596(LightType lightType, int i, int j, int k, ChunkNibbleStorage chunkNibbleStorage) {
        this.f_8795470.add(() -> super.m_2414596(lightType, i, j, k, chunkNibbleStorage));
    }
}

