package net.minecraft.client.renderer.chunk;

import com.google.common.collect.Lists;
import com.google.common.util.concurrent.FutureCallback;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CancellationException;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.CrashReport;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ChunkBufferBuilderPack;
import net.minecraft.world.level.BlockLayer;
import net.minecraft.world.phys.Vec3;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ChunkRenderWorker implements Runnable {
    private static final Logger LOGGER = LogManager.getLogger();
    private final ChunkRenderDispatcher dispatcher;
    private final ChunkBufferBuilderPack fixedBuffers;
    private boolean running;

    public ChunkRenderWorker(ChunkRenderDispatcher chunkRenderDispatcher) {
        this(chunkRenderDispatcher, (ChunkBufferBuilderPack)null);
    }

    public ChunkRenderWorker(ChunkRenderDispatcher chunkRenderDispatcher, @Nullable ChunkBufferBuilderPack chunkBufferBuilderPack) {
        this.running = true;
        this.dispatcher = chunkRenderDispatcher;
        this.fixedBuffers = chunkBufferBuilderPack;
    }

    public void run() {
        while(this.running) {
            try {
                this.doTask(this.dispatcher.takeChunk());
            } catch (InterruptedException var3) {
                LOGGER.debug("Stopping chunk worker due to interrupt");
                return;
            } catch (Throwable var4) {
                CrashReport crashReport = CrashReport.forThrowable(var4, "Batching chunks");
                Minecraft.getInstance().delayCrash(Minecraft.getInstance().fillReport(crashReport));
                return;
            }
        }

    }

    void doTask(final ChunkCompileTask chunkCompileTask) throws InterruptedException {
        chunkCompileTask.getStatusLock().lock();

        try {
            if (!checkState(chunkCompileTask, ChunkCompileTask.Status.PENDING)) {
                return;
            }

            if (!chunkCompileTask.getChunk().hasAllNeighbors()) {
                chunkCompileTask.cancel();
                return;
            }

            chunkCompileTask.setStatus(ChunkCompileTask.Status.COMPILING);
        } finally {
            chunkCompileTask.getStatusLock().unlock();
        }

        final ChunkBufferBuilderPack chunkBufferBuilderPack = this.takeBuffers();
        chunkCompileTask.getStatusLock().lock();

        try {
            if (!checkState(chunkCompileTask, ChunkCompileTask.Status.COMPILING)) {
                this.releaseBuffers(chunkBufferBuilderPack);
                return;
            }
        } finally {
            chunkCompileTask.getStatusLock().unlock();
        }

        chunkCompileTask.setBuilders(chunkBufferBuilderPack);
        Vec3 vec3 = this.dispatcher.getCameraPosition();
        float f = (float)vec3.x;
        float g = (float)vec3.y;
        float h = (float)vec3.z;
        ChunkCompileTask.Type type = chunkCompileTask.getType();
        if (type == ChunkCompileTask.Type.REBUILD_CHUNK) {
            chunkCompileTask.getChunk().compile(f, g, h, chunkCompileTask);
        } else if (type == ChunkCompileTask.Type.RESORT_TRANSPARENCY) {
            chunkCompileTask.getChunk().rebuildTransparent(f, g, h, chunkCompileTask);
        }

        chunkCompileTask.getStatusLock().lock();

        label323: {
            try {
                if (checkState(chunkCompileTask, ChunkCompileTask.Status.COMPILING)) {
                    chunkCompileTask.setStatus(ChunkCompileTask.Status.UPLOADING);
                    break label323;
                }

                this.releaseBuffers(chunkBufferBuilderPack);
            } finally {
                chunkCompileTask.getStatusLock().unlock();
            }

            return;
        }

        final CompiledChunk compiledChunk = chunkCompileTask.getCompiledChunk();
        ArrayList list = Lists.newArrayList();
        if (type == ChunkCompileTask.Type.REBUILD_CHUNK) {
            BlockLayer[] var10 = BlockLayer.values();
            int var11 = var10.length;

            for(int var12 = 0; var12 < var11; ++var12) {
                BlockLayer blockLayer = var10[var12];
                if (compiledChunk.hasLayer(blockLayer)) {
                    list.add(this.dispatcher.uploadChunkLayer(blockLayer, chunkCompileTask.getBuilders().builder(blockLayer), chunkCompileTask.getChunk(), compiledChunk, chunkCompileTask.getDistAtCreation()));
                }
            }
        } else if (type == ChunkCompileTask.Type.RESORT_TRANSPARENCY) {
            list.add(this.dispatcher.uploadChunkLayer(BlockLayer.TRANSLUCENT, chunkCompileTask.getBuilders().builder(BlockLayer.TRANSLUCENT), chunkCompileTask.getChunk(), compiledChunk, chunkCompileTask.getDistAtCreation()));
        }

        ListenableFuture<List<Void>> listenableFuture = Futures.allAsList((Iterable)list);
        chunkCompileTask.addCancelListener(() -> {
            listenableFuture.cancel(false);
        });
        Futures.addCallback(listenableFuture, new FutureCallback<List<Void>>() {
            public void onSuccess(@Nullable List<Void> list) {
                ChunkRenderWorker.this.releaseBuffers(chunkBufferBuilderPack);
                chunkCompileTask.getStatusLock().lock();

                label38: {
                    try {
                        if (ChunkRenderWorker.checkState(chunkCompileTask, ChunkCompileTask.Status.UPLOADING)) {
                            chunkCompileTask.setStatus(ChunkCompileTask.Status.DONE);
                            break label38;
                        }
                    } finally {
                        chunkCompileTask.getStatusLock().unlock();
                    }

                    return;
                }

                chunkCompileTask.getChunk().setCompiledChunk(compiledChunk);
            }

            public void onFailure(Throwable throwable) {
                ChunkRenderWorker.this.releaseBuffers(chunkBufferBuilderPack);
                if (!(throwable instanceof CancellationException) && !(throwable instanceof InterruptedException)) {
                    Minecraft.getInstance().delayCrash(CrashReport.forThrowable(throwable, "Rendering chunk"));
                }

            }
        });
    }

    private static boolean checkState(ChunkCompileTask chunkCompileTask, ChunkCompileTask.Status status) {
        if (chunkCompileTask.getStatus() != status) {
            if (!chunkCompileTask.wasCancelled()) {
                LOGGER.warn((String)"Chunk render task was {} when I expected it to be {}; ignoring task", (Object)chunkCompileTask.getStatus(), (Object)status);
            }

            return false;
        } else {
            return true;
        }
    }

    private ChunkBufferBuilderPack takeBuffers() throws InterruptedException {
        return this.fixedBuffers != null ? this.fixedBuffers : this.dispatcher.takeChunkBufferBuilder();
    }

    private void releaseBuffers(ChunkBufferBuilderPack chunkBufferBuilderPack) {
        if (chunkBufferBuilderPack != this.fixedBuffers) {
            this.dispatcher.releaseChunkBufferBuilder(chunkBufferBuilderPack);
        }

    }

    public void stop() {
        this.running = false;
    }
}

