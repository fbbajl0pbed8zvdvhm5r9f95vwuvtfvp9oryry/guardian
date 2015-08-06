package net.minecraft.client.render.world;

import com.google.common.collect.Lists;
import com.google.common.collect.Queues;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.ListenableFutureTask;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.BlockingQueue;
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
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class ChunkRenderDispatcher {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final ThreadFactory CHUNK_BATCHER_FACTORY = new ThreadFactoryBuilder().setNameFormat("Chunk Batcher %d").setDaemon(true).build();
    private final List<ChunkRenderWorker> workers = Lists.newArrayList();
    private final BlockingQueue<ChunkCompileTask> pendingTasks = Queues.newArrayBlockingQueue(100);
    private final BlockingQueue<ChunkBufferBuilders> availableBuffers = Queues.newArrayBlockingQueue(5);
    private final BufferUploader bufferUploader = new BufferUploader();
    private final VertexBufferUploader vertexBufferUploader = new VertexBufferUploader();
    private final Queue<ListenableFutureTask<?>> pendingUploads = Queues.newArrayDeque();
    private final ChunkRenderWorker localWorker;

    public ChunkRenderDispatcher() {
        for (int i = 0; i < 2; i++) {
            ChunkRenderWorker chunkRenderWorker = new ChunkRenderWorker(this);
            Thread thread = CHUNK_BATCHER_FACTORY.newThread(chunkRenderWorker);
            thread.start();
            this.workers.add(chunkRenderWorker);
        }

        for (int j = 0; j < 5; j++) {
            this.availableBuffers.add(new ChunkBufferBuilders());
        }

        this.localWorker = new ChunkRenderWorker(this, new ChunkBufferBuilders());
    }

    public String getChunkDebugInfo() {
        return String.format("pC: %03d, pU: %1d, aB: %1d", this.pendingTasks.size(), this.pendingUploads.size(), this.availableBuffers.size());
    }

    public boolean runTasksUntil(long l) {
        boolean bl = false;

        boolean bl2;
        do {
            bl2 = false;
            synchronized (this.pendingUploads) {
                if (!this.pendingUploads.isEmpty()) {
                    this.pendingUploads.poll().run();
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

        while (this.runTasksUntil(0L)) {
        }

        List<ChunkBufferBuilders> list = Lists.newArrayList();

        while (list.size() != 5) {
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
        final BlockLayer blockLayer, final BufferBuilder bufferBuilder, final RenderChunk renderChunk, final CompiledChunk compiledChunk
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
                    ChunkRenderDispatcher.this.upload(blockLayer, bufferBuilder, renderChunk, compiledChunk);
                }
            }, null);
            synchronized (this.pendingUploads) {
                this.pendingUploads.add(listenableFutureTask);
                return listenableFutureTask;
            }
        }
    }

    private void uploadGlList(BufferBuilder bufferBuilder, int i, RenderChunk renderChunk) {
        GL11.glNewList(i, 4864);
        GlStateManager.pushMatrix();
        renderChunk.glMultMatrix();
        this.bufferUploader.end(bufferBuilder);
        GlStateManager.popMatrix();
        GL11.glEndList();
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
}

