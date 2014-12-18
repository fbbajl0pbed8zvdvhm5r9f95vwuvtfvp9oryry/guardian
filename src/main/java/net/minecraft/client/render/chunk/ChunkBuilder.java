package net.minecraft.client.render.chunk;

import com.google.common.collect.Lists;
import com.google.common.collect.Queues;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.ListenableFutureTask;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ThreadFactory;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4805;
import net.minecraft.class_4806;
import net.minecraft.class_4807;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BlockBufferBuilderStorage;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexBuffer;
import net.minecraft.client.render.VertexBufferUploader;
import net.minecraft.client.render.world.ChunkRenderHelperImpl;
import net.minecraft.client.world.BuiltChunk;
import net.minecraft.client.world.ChunkAssemblyHelper;
import net.minecraft.client.world.ChunkRenderThread;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class ChunkBuilder {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final ThreadFactory threadFactory = new ThreadFactoryBuilder().setNameFormat("Chunk Batcher %d").setDaemon(true).build();
    private final List field_11037 = Lists.newArrayList();
    private final BlockingQueue rebuildQueue = Queues.newArrayBlockingQueue(100);
    private final BlockingQueue threadBuffers = Queues.newArrayBlockingQueue(5);
    private final BufferRenderer bufferRenderer = new BufferRenderer();
    private final VertexBufferUploader vertexUploader = new VertexBufferUploader();
    private final Queue uploadQueue = Queues.newArrayDeque();
    private final ChunkRenderThread renderThread;

    public ChunkBuilder() {
        for (int var1 = 0; var1 < 2; var1++) {
            ChunkRenderThread var2 = new ChunkRenderThread(this);
            Thread var3 = threadFactory.newThread(var2);
            var3.start();
            this.field_11037.add(var2);
        }

        for (int var4 = 0; var4 < 5; var4++) {
            this.threadBuffers.add(new BlockBufferBuilderStorage());
        }

        this.renderThread = new ChunkRenderThread(this, new BlockBufferBuilderStorage());
    }

    public String getDebugString() {
        return String.format("pC: %03d, pU: %1d, aB: %1d", this.rebuildQueue.size(), this.uploadQueue.size(), this.threadBuffers.size());
    }

    public boolean upload(long var1) {
        boolean var3 = false;

        long var8;
        do {
            boolean var4 = false;
            synchronized (this.uploadQueue) {
                if (!this.uploadQueue.isEmpty()) {
                    ((ListenableFutureTask)this.uploadQueue.poll()).run();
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

    public boolean send(BuiltChunk var1) {
        var1.method_10166().lock();

        try {
            net.minecraft.client.world.ChunkBuilder var2 = var1.method_10167();
            var2.method_10114(new class_4805(this, var2));
            boolean var3 = this.rebuildQueue.offer(var2);
            if (!var3) {
                var2.method_10118();
            }

            return var3;
        } finally {
            var1.method_10166().unlock();
        }
    }

    public boolean upload(BuiltChunk var1) {
        var1.method_10166().lock();

        try {
            net.minecraft.client.world.ChunkBuilder var2 = var1.method_10167();

            try {
                this.renderThread.method_10137(var2);
            } catch (InterruptedException var7) {
            }

            return true;
        } finally {
            var1.method_10166().unlock();
        }
    }

    public void stop() {
        this.clear();

        while (this.upload(0L)) {
        }

        ArrayList var1 = Lists.newArrayList();

        while (var1.size() != 5) {
            try {
                var1.add(this.takeBuffer());
            } catch (InterruptedException var3) {
            }
        }

        this.threadBuffers.addAll(var1);
    }

    public void addThreadBuffer(BlockBufferBuilderStorage var1) {
        this.threadBuffers.add(var1);
    }

    public BlockBufferBuilderStorage takeBuffer() {
        return (BlockBufferBuilderStorage)this.threadBuffers.take();
    }

    public net.minecraft.client.world.ChunkBuilder takeRebuildQueue() {
        return (net.minecraft.client.world.ChunkBuilder)this.rebuildQueue.take();
    }

    public boolean method_10133(BuiltChunk var1) {
        var1.method_10166().lock();

        try {
            net.minecraft.client.world.ChunkBuilder var2 = var1.method_10168();
            if (var2 != null) {
                var2.method_10114(new class_4806(this, var2));
                return this.rebuildQueue.offer(var2);
            } else {
                return true;
            }
        } finally {
            var1.method_10166().unlock();
        }
    }

    public ListenableFuture upload(RenderLayer var1, BufferBuilder var2, BuiltChunk var3, ChunkAssemblyHelper var4) {
        if (MinecraftClient.getInstance().isOnThread()) {
            if (GLX.supportsVbo()) {
                this.uploadVertexBuffer(var2, var3.method_10165(var1.ordinal()));
            } else {
                this.uploadGlList(var2, ((ChunkRenderHelperImpl)var3).method_10153(var1, var4), var3);
            }

            var2.offset(0.0, 0.0, 0.0);
            return Futures.immediateFuture(null);
        } else {
            ListenableFutureTask var5 = ListenableFutureTask.create(new class_4807(this, var1, var2, var3, var4), null);
            synchronized (this.uploadQueue) {
                this.uploadQueue.add(var5);
                return var5;
            }
        }
    }

    private void uploadGlList(BufferBuilder var1, int var2, BuiltChunk var3) {
        GL11.glNewList(var2, 4864);
        GlStateManager.pushMatrix();
        var3.method_10169();
        this.bufferRenderer.draw(var1);
        GlStateManager.popMatrix();
        GL11.glEndList();
    }

    private void uploadVertexBuffer(BufferBuilder var1, VertexBuffer var2) {
        this.vertexUploader.setBuffer(var2);
        this.vertexUploader.draw(var1);
    }

    public void clear() {
        while (!this.rebuildQueue.isEmpty()) {
            net.minecraft.client.world.ChunkBuilder var1 = (net.minecraft.client.world.ChunkBuilder)this.rebuildQueue.poll();
            if (var1 != null) {
                var1.method_10118();
            }
        }
    }
}

