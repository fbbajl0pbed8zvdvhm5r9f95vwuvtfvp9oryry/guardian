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
    private static final ThreadFactory CHUNK_RENDERER_FACTORY = new ThreadFactoryBuilder().setNameFormat("Chunk Renderer %d").setDaemon(true).build();
    private final List workers = Lists.newArrayList();
    private final BlockingQueue pendingTasks = Queues.newArrayBlockingQueue(100);
    private final BlockingQueue availableBuffers = Queues.newArrayBlockingQueue(5);
    private final BufferUploader bufferUploader = new BufferUploader();
    private final VertexBufferUploader vertexBufferUploader = new VertexBufferUploader();
    private final Queue pendingUploads = Queues.newArrayDeque();

    public ChunkRenderDispatcher() {
        for (int var1 = 0; var1 < 2; var1++) {
            ChunkRenderWorker var2 = new ChunkRenderWorker(this);
            Thread var3 = CHUNK_RENDERER_FACTORY.newThread(var2);
            var2.setThread(var3);
            var3.start();
            this.workers.add(var2);
        }

        for (int var4 = 0; var4 < 5; var4++) {
            this.availableBuffers.add(new ChunkBufferBuilders());
        }
    }

    public void runTasksUntil(long var1) {
        while (true) {
            synchronized (this.pendingUploads) {
                if (this.pendingUploads.isEmpty()) {
                    return;
                }

                ((ListenableFutureTask)this.pendingUploads.poll()).run();
            }

            if (var1 != 0L) {
                long var6 = var1 - System.nanoTime();
                if (var6 >= 0L && var6 <= 1000000000L) {
                    continue;
                }
            }

            return;
        }
    }

    public boolean rebuildAsync(RenderChunk var1) {
        var1.getTaskLock().lock();

        try {
            ChunkCompileTask var2 = var1.startCompile();
            var2.registerCancelListener(new ChunkRenderDispatcher__77264440(this, var2));
            return this.pendingTasks.offer(var2);
        } finally {
            var1.getTaskLock().unlock();
        }
    }

    public void releaseBuffer(ChunkBufferBuilders var1) {
        this.availableBuffers.add(var1);
    }

    public ChunkBufferBuilders takeBuffer() {
        return (ChunkBufferBuilders)this.availableBuffers.take();
    }

    public ChunkCompileTask takeTask() {
        return (ChunkCompileTask)this.pendingTasks.take();
    }

    public boolean resortTransparency(RenderChunk var1) {
        var1.getTaskLock().lock();

        try {
            ChunkCompileTask var2 = var1.startResortTransparency();
            if (var2 != null) {
                var2.registerCancelListener(new ChunkRenderDispatcher__38889476(this, var2));
                return this.pendingTasks.offer(var2);
            } else {
                return true;
            }
        } finally {
            var1.getTaskLock().unlock();
        }
    }

    public ListenableFuture upload(BlockLayer var1, BufferBuilder var2, RenderChunk var3, CompiledChunk var4) {
        if (Minecraft.getInstance().isOnSameThread()) {
            if (GLX.useVbo()) {
                this.uploadBuffer(var2, var3.getBuffer(var1.ordinal()));
            } else {
                this.uploadGlList(var2, var3.getGlList(var1, var4), var3);
            }

            var2.offset(0.0, 0.0, 0.0);
            return Futures.immediateFuture(null);
        } else {
            ListenableFutureTask var5 = ListenableFutureTask.create(new ChunkRenderDispatcher__18371494(this, var1, var2, var3, var4), null);
            synchronized (this.pendingUploads) {
                this.pendingUploads.add(var5);
                return var5;
            }
        }
    }

    private void uploadGlList(BufferBuilder var1, int var2, RenderChunk var3) {
        GL11.glNewList(var2, 4864);
        GlStateManager.pushMatrix();
        var3.glMultMatrix();
        this.bufferUploader.end(var1, var1.getLimit());
        GlStateManager.popMatrix();
        GL11.glEndList();
    }

    private void uploadBuffer(BufferBuilder var1, VertexBuffer var2) {
        this.vertexBufferUploader.setBuffer(var2);
        this.vertexBufferUploader.end(var1, var1.getLimit());
    }
}

