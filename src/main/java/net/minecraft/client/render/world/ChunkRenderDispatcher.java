package net.minecraft.client.render.world;

import com.google.common.collect.Lists;
import com.google.common.collect.Queues;
import com.google.common.primitives.Doubles;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.ListenableFutureTask;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.PriorityBlockingQueue;
import java.util.concurrent.ThreadFactory;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.BufferUploader;
import net.minecraft.client.render.vertex.VertexBuffer;
import net.minecraft.client.render.vertex.VertexBufferUploader;
import net.minecraft.util.logging.UncaughtExceptionLogger;
import net.minecraft.util.math.MathHelper;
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

    public ChunkRenderDispatcher() {
        int i = Math.max(1, (int)(Runtime.getRuntime().maxMemory() * 0.3) / 10485760);
        int j = Math.max(1, MathHelper.clamp(Runtime.getRuntime().availableProcessors(), 1, i / 5));
        this.bufferCount = MathHelper.clamp(j * 10, 1, i);
        if (j > 1) {
            for (int k = 0; k < j; k++) {
                ChunkRenderWorker chunkRenderWorker = new ChunkRenderWorker(this);
                Thread thread = CHUNK_BATCHER_FACTORY.newThread(chunkRenderWorker);
                thread.start();
                this.workers.add(chunkRenderWorker);
                this.threads.add(thread);
            }
        }

        this.availableBuffers = Queues.newArrayBlockingQueue(this.bufferCount);

        for (int l = 0; l < this.bufferCount; l++) {
            this.availableBuffers.add(new ChunkBufferBuilders());
        }

        this.localWorker = new ChunkRenderWorker(this, new ChunkBufferBuilders());
    }

    public String getChunkDebugInfo() {
        return this.threads.isEmpty()
            ? String.format("pC: %03d, single-threaded", this.pendingTasks.size())
            : String.format("pC: %03d, pU: %1d, aB: %1d", this.pendingTasks.size(), this.pendingUploads.size(), this.availableBuffers.size());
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

            synchronized (this.pendingUploads) {
                if (!this.pendingUploads.isEmpty()) {
                    this.pendingUploads.poll().future.run();
                    bl2 = true;
                    bl = true;
                }
            }
        } while (l != 0L && bl2 && l >= System.nanoTime());

        return bl;
    }

    public boolean rebuildAsync(RenderChunk renderChunk) {
        renderChunk.getTaskLock().lock();

        try {
            final ChunkCompileTask chunkCompileTask = renderChunk.startCompile();
            chunkCompileTask.registerCancelListener(new Runnable() {
                @Override
                public void run() {
                    ChunkRenderDispatcher.this.pendingTasks.remove(chunkCompileTask);
                }
            });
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
            final ChunkCompileTask chunkCompileTask = renderChunk.startResortTransparency();
            if (chunkCompileTask != null) {
                chunkCompileTask.registerCancelListener(new Runnable() {
                    @Override
                    public void run() {
                        ChunkRenderDispatcher.this.pendingTasks.remove(chunkCompileTask);
                    }
                });
                return this.pendingTasks.offer(chunkCompileTask);
            } else {
                return true;
            }
        } finally {
            renderChunk.getTaskLock().unlock();
        }
    }

    public ListenableFuture<Object> upload(
        final BlockLayer blockLayer, final BufferBuilder bufferBuilder, final RenderChunk renderChunk, final CompiledChunk compiledChunk, final double d
    ) {
        if (Minecraft.getInstance().isOnSameThread()) {
            if (GLX.useVbo()) {
                this.uploadBuffer(bufferBuilder, renderChunk.getBuffer(blockLayer.ordinal()));
            } else {
                this.uploadGlList(bufferBuilder, ((GlListRenderChunk)renderChunk).getGlList(blockLayer, compiledChunk), renderChunk);
            }

            bufferBuilder.offset(0.0, 0.0, 0.0);
            return Futures.immediateFuture(null);
        } else {
            ListenableFutureTask<Object> listenableFutureTask = ListenableFutureTask.create(new Runnable() {
                @Override
                public void run() {
                    ChunkRenderDispatcher.this.upload(blockLayer, bufferBuilder, renderChunk, compiledChunk, d);
                }
            }, null);
            synchronized (this.pendingUploads) {
                this.pendingUploads.add(new ChunkRenderDispatcher.PendingUpload(listenableFutureTask, d));
                return listenableFutureTask;
            }
        }
    }

    private void uploadGlList(BufferBuilder bufferBuilder, int i, RenderChunk renderChunk) {
        GlStateManager.newList(i, 4864);
        GlStateManager.pushMatrix();
        renderChunk.glMultMatrix();
        this.bufferUploader.end(bufferBuilder);
        GlStateManager.popMatrix();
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

    public boolean areThereNoAvailableBuffers() {
        return this.availableBuffers.isEmpty();
    }

    @Environment(EnvType.CLIENT)
    class PendingUpload implements Comparable<ChunkRenderDispatcher.PendingUpload> {
        private final ListenableFutureTask<Object> future;
        private final double distance;

        public PendingUpload(ListenableFutureTask<Object> listenableFutureTask, double d) {
            this.future = listenableFutureTask;
            this.distance = d;
        }

        public int compareTo(ChunkRenderDispatcher.PendingUpload pendingUpload) {
            return Doubles.compare(this.distance, pendingUpload.distance);
        }
    }
}

