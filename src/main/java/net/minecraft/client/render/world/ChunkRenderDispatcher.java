package net.minecraft.client.render.world;

import com.google.common.collect.Lists;
import com.google.common.collect.Queues;
import com.google.common.primitives.Doubles;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.ListenableFutureTask;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexBufferUploader;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.PriorityBlockingQueue;
import java.util.concurrent.ThreadFactory;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.util.Utils;
import net.minecraft.util.logging.UncaughtExceptionLogger;
import net.minecraft.util.math.Vec3d;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ChunkRenderDispatcher {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final ThreadFactory CHUNK_BATCHER_FACTORY = new ThreadFactoryBuilder()
        .setNameFormat("Chunk Batcher %d")
        .setDaemon(true)
        .setUncaughtExceptionHandler(new UncaughtExceptionLogger(LOGGER))
        .build();
    private final int bufferCount;
    private final List<Thread> threads = Lists.newArrayList();
    private final List<ChunkRenderWorker> workers = Lists.newArrayList();
    private final PriorityBlockingQueue<ChunkCompileTask> pendingTasks = Queues.newPriorityBlockingQueue();
    private final BlockingQueue<ChunkBufferBuilders> availableBuffers;
    private final BufferUploader bufferUploader = new BufferUploader();
    private final VertexBufferUploader vertexBufferUploader = new VertexBufferUploader();
    private final Queue<ChunkRenderDispatcher.PendingUpload> pendingUploads = Queues.newPriorityQueue();
    private final ChunkRenderWorker localWorker;
    private Vec3d f_84059912 = Vec3d.ZERO;

    public ChunkRenderDispatcher(boolean bl) {
        int i = Math.max(1, (int)(Runtime.getRuntime().maxMemory() * 0.3) / 10485760 - 1);
        int j = Runtime.getRuntime().availableProcessors();
        int k = bl ? j : Math.min(j, 4);
        int l = Math.max(1, Math.min(k * 2, i));
        this.localWorker = new ChunkRenderWorker(this, new ChunkBufferBuilders());
        List<ChunkBufferBuilders> list = Lists.newArrayListWithExpectedSize(l);

        try {
            for (int m = 0; m < l; m++) {
                list.add(new ChunkBufferBuilders());
            }
        } catch (OutOfMemoryError outOfMemoryError) {
            LOGGER.warn("Allocated only {}/{} buffers", list.size(), l);
            int n = list.size() * 2 / 3;

            for (int o = 0; o < n; o++) {
                list.remove(list.size() - 1);
            }

            System.gc();
        }

        this.bufferCount = list.size();
        this.availableBuffers = Queues.newArrayBlockingQueue(this.bufferCount);
        this.availableBuffers.addAll(list);
        int p = Math.min(k, this.bufferCount);
        if (p > 1) {
            for (int q = 0; q < p; q++) {
                ChunkRenderWorker chunkRenderWorker = new ChunkRenderWorker(this);
                Thread thread = CHUNK_BATCHER_FACTORY.newThread(chunkRenderWorker);
                thread.start();
                this.workers.add(chunkRenderWorker);
                this.threads.add(thread);
            }
        }
    }

    public String getChunkDebugInfo() {
        return this.threads.isEmpty()
            ? String.format("pC: %03d, single-threaded", this.pendingTasks.size())
            : String.format("pC: %03d, pU: %02d, aB: %02d", this.pendingTasks.size(), this.pendingUploads.size(), this.availableBuffers.size());
    }

    public void m_68973051(Vec3d vec3d) {
        this.f_84059912 = vec3d;
    }

    public Vec3d m_91527029() {
        return this.f_84059912;
    }

    public boolean runTasksUntil(long l) {
        boolean bl = false;

        boolean bl2;
        do {
            bl2 = false;
            if (this.threads.isEmpty()) {
                ChunkCompileTask chunkCompileTask = this.pendingTasks.poll();
                if (chunkCompileTask != null) {
                    try {
                        this.localWorker.runTask(chunkCompileTask);
                        bl2 = true;
                    } catch (InterruptedException interruptedException) {
                        LOGGER.warn("Skipped task due to interrupt");
                    }
                }
            }

            int i = 0;
            synchronized (this.pendingUploads) {
                while (i < 10) {
                    ChunkRenderDispatcher.PendingUpload pendingUpload = this.pendingUploads.poll();
                    if (pendingUpload == null) {
                        break;
                    }

                    if (!pendingUpload.future.isDone()) {
                        pendingUpload.future.run();
                        bl2 = true;
                        bl = true;
                        i++;
                    }
                }
            }
        } while (l != 0L && bl2 && l >= Utils.getTimeNanos());

        return bl;
    }

    public boolean rebuildAsync(RenderChunk renderChunk) {
        renderChunk.getTaskLock().lock();

        try {
            ChunkCompileTask chunkCompileTask = renderChunk.startCompile();
            chunkCompileTask.registerCancelListener(() -> this.pendingTasks.remove(chunkCompileTask));
            boolean bl = this.pendingTasks.offer(chunkCompileTask);
            if (!bl) {
                chunkCompileTask.cancel();
            }

            return bl;
        } finally {
            renderChunk.getTaskLock().unlock();
        }
    }

    public boolean rebuildSync(RenderChunk renderChunk) {
        renderChunk.getTaskLock().lock();

        try {
            ChunkCompileTask chunkCompileTask = renderChunk.startCompile();

            try {
                this.localWorker.runTask(chunkCompileTask);
            } catch (InterruptedException var7) {
            }

            return true;
        } finally {
            renderChunk.getTaskLock().unlock();
        }
    }

    public void runTasks() {
        this.clear();
        List<ChunkBufferBuilders> list = Lists.newArrayList();

        while (list.size() != this.bufferCount) {
            this.runTasksUntil(Long.MAX_VALUE);

            try {
                list.add(this.takeBuffer());
            } catch (InterruptedException var3) {
            }
        }

        this.availableBuffers.addAll(list);
    }

    public void releaseBuffer(ChunkBufferBuilders chunkBufferBuilders) {
        this.availableBuffers.add(chunkBufferBuilders);
    }

    public ChunkBufferBuilders takeBuffer() throws InterruptedException {
        return this.availableBuffers.take();
    }

    public ChunkCompileTask takeTask() throws InterruptedException {
        return this.pendingTasks.take();
    }

    public boolean resortTransparency(RenderChunk renderChunk) {
        renderChunk.getTaskLock().lock();

        try {
            ChunkCompileTask chunkCompileTask = renderChunk.startResortTransparency();
            if (chunkCompileTask != null) {
                chunkCompileTask.registerCancelListener(() -> this.pendingTasks.remove(chunkCompileTask));
                return this.pendingTasks.offer(chunkCompileTask);
            } else {
                return true;
            }
        } finally {
            renderChunk.getTaskLock().unlock();
        }
    }

    public ListenableFuture<Void> upload(BlockLayer blockLayer, BufferBuilder bufferBuilder, RenderChunk renderChunk, CompiledChunk compiledChunk, double d) {
        if (Minecraft.getInstance().isOnSameThread()) {
            if (GLX.m_14995630()) {
                this.uploadBuffer(bufferBuilder, renderChunk.getBuffer(blockLayer.ordinal()));
            } else {
                this.uploadGlList(bufferBuilder, ((GlListRenderChunk)renderChunk).getGlList(blockLayer, compiledChunk));
            }

            bufferBuilder.offset(0.0, 0.0, 0.0);
            return Futures.immediateFuture(null);
        } else {
            ListenableFutureTask<Void> listenableFutureTask = ListenableFutureTask.create(
                () -> this.upload(blockLayer, bufferBuilder, renderChunk, compiledChunk, d), null
            );
            synchronized (this.pendingUploads) {
                this.pendingUploads.add(new ChunkRenderDispatcher.PendingUpload(listenableFutureTask, d));
                return listenableFutureTask;
            }
        }
    }

    private void uploadGlList(BufferBuilder bufferBuilder, int i) {
        GlStateManager.newList(i, 4864);
        this.bufferUploader.end(bufferBuilder);
        GlStateManager.endList();
    }

    private void uploadBuffer(BufferBuilder bufferBuilder, VertexBuffer vertexBuffer) {
        this.vertexBufferUploader.setBuffer(vertexBuffer);
        this.vertexBufferUploader.end(bufferBuilder);
    }

    public void clear() {
        while (!this.pendingTasks.isEmpty()) {
            ChunkCompileTask chunkCompileTask = this.pendingTasks.poll();
            if (chunkCompileTask != null) {
                chunkCompileTask.cancel();
            }
        }
    }

    public boolean isQueueEmpty() {
        return this.pendingTasks.isEmpty() && this.pendingUploads.isEmpty();
    }

    public void dispose() {
        this.clear();

        for (ChunkRenderWorker chunkRenderWorker : this.workers) {
            chunkRenderWorker.stop();
        }

        for (Thread thread : this.threads) {
            try {
                thread.interrupt();
                thread.join();
            } catch (InterruptedException interruptedException) {
                LOGGER.warn("Interrupted whilst waiting for worker to die", interruptedException);
            }
        }

        this.availableBuffers.clear();
    }

    @Environment(EnvType.CLIENT)
    class PendingUpload implements Comparable<ChunkRenderDispatcher.PendingUpload> {
        private final ListenableFutureTask<Void> future;
        private final double distance;

        public PendingUpload(ListenableFutureTask<Void> listenableFutureTask, double d) {
            this.future = listenableFutureTask;
            this.distance = d;
        }

        public int compareTo(ChunkRenderDispatcher.PendingUpload pendingUpload) {
            return Doubles.compare(this.distance, pendingUpload.distance);
        }
    }
}

