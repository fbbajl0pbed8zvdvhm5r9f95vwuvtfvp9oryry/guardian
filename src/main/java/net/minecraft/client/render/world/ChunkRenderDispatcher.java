package net.minecraft.client.render.world;

import com.google.common.collect.Lists;
import com.google.common.collect.Queues;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.ListenableFutureTask;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import java.util.ArrayList;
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
    private final List workers = Lists.newArrayList();
    private final BlockingQueue pendingTasks = Queues.newArrayBlockingQueue(100);
    private final BlockingQueue availableBuffers = Queues.newArrayBlockingQueue(5);
    private final BufferUploader bufferUploader = new BufferUploader();
    private final VertexBufferUploader vertexBufferUploader = new VertexBufferUploader();
    private final Queue pendingUploads = Queues.newArrayDeque();
    private final ChunkRenderWorker localWorker;

    public ChunkRenderDispatcher() {
        for (int var1 = 0; var1 < 2; var1++) {
            ChunkRenderWorker var2 = new ChunkRenderWorker(this);
            Thread var3 = CHUNK_BATCHER_FACTORY.newThread(var2);
            var3.start();
            this.workers.add(var2);
        }

        for (int var4 = 0; var4 < 5; var4++) {
            this.availableBuffers.add(new ChunkBufferBuilders());
        }

        this.localWorker = new ChunkRenderWorker(this, new ChunkBufferBuilders());
    }

    public String getChunkDebugInfo() {
        return String.format("pC: %03d, pU: %1d, aB: %1d", this.pendingTasks.size(), this.pendingUploads.size(), this.availableBuffers.size());
    }

    public boolean runTasksUntil(long var1) {
        boolean var3 = false;

        long var8;
        do {
            boolean var4 = false;
            synchronized (this.pendingUploads) {
                if (!this.pendingUploads.isEmpty()) {
                    ((ListenableFutureTask)this.pendingUploads.poll()).run();
                    var4 = true;
                    var3 = true;
                }
            }

            if (var1 == 0L || !var4) {
                break;
            }

            var8 = var1 - System.nanoTime();
        } while (var8 >= 0L && var8 <= 1000000000L);

        return var3;
    }

    public boolean rebuildAsync(RenderChunk var1) {
        var1.getTaskLock().lock();

        try {
            ChunkCompileTask var2 = var1.startCompile();
            var2.registerCancelListener(new ChunkRenderDispatcher__77264440(this, var2));
            boolean var3 = this.pendingTasks.offer(var2);
            if (!var3) {
                var2.cancel();
            }

            return var3;
        } finally {
            var1.getTaskLock().unlock();
        }
    }

    public boolean rebuildSync(RenderChunk var1) {
        var1.getTaskLock().lock();

        try {
            ChunkCompileTask var2 = var1.startCompile();

            try {
                this.localWorker.runTask(var2);
            } catch (InterruptedException var7) {
            }

            return true;
        } finally {
            var1.getTaskLock().unlock();
        }
    }

    public void runTasks() {
        this.clear();

        while (this.runTasksUntil(0L)) {
        }

        ArrayList var1 = Lists.newArrayList();

        while (var1.size() != 5) {
            try {
                var1.add(this.takeBuffer());
            } catch (InterruptedException var3) {
            }
        }

        this.availableBuffers.addAll(var1);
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
                this.uploadGlList(var2, ((GlListRenderChunk)var3).getGlList(var1, var4), var3);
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
        this.bufferUploader.end(var1);
        GlStateManager.popMatrix();
        GL11.glEndList();
    }

    private void uploadBuffer(BufferBuilder var1, VertexBuffer var2) {
        this.vertexBufferUploader.setBuffer(var2);
        this.vertexBufferUploader.end(var1);
    }

    public void clear() {
        while (!this.pendingTasks.isEmpty()) {
            ChunkCompileTask var1 = (ChunkCompileTask)this.pendingTasks.poll();
            if (var1 != null) {
                var1.cancel();
            }
        }
    }
}

