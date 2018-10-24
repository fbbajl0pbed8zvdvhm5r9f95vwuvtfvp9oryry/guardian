package net.minecraft.client.render.world;

import com.google.common.collect.Lists;
import com.google.common.util.concurrent.FutureCallback;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import java.util.List;
import java.util.concurrent.CancellationException;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.Entity;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.math.Vec3d;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ChunkRenderWorker implements Runnable {
    private static final Logger LOGGER = LogManager.getLogger();
    private final ChunkRenderDispatcher dispatcher;
    private final ChunkBufferBuilders fixedBuffers;
    private boolean running = true;

    public ChunkRenderWorker(ChunkRenderDispatcher chunkRenderDispatcher) {
        this(chunkRenderDispatcher, null);
    }

    public ChunkRenderWorker(ChunkRenderDispatcher chunkRenderDispatcher, @Nullable ChunkBufferBuilders chunkBufferBuilders) {
        this.dispatcher = chunkRenderDispatcher;
        this.fixedBuffers = chunkBufferBuilders;
    }

    @Override
    public void run() {
        while (this.running) {
            try {
                this.runTask(this.dispatcher.takeTask());
            } catch (InterruptedException interruptedException) {
                LOGGER.debug("Stopping chunk worker due to interrupt");
                return;
            } catch (Throwable throwable) {
                CrashReport crashReport = CrashReport.of(throwable, "Batching chunks");
                Minecraft.getInstance().integratedServerCrashed(Minecraft.getInstance().populateCrashReport(crashReport));
                return;
            }
        }
    }

    protected void runTask(final ChunkCompileTask chunkCompileTask) throws InterruptedException {
        chunkCompileTask.getLock().lock();

        try {
            if (chunkCompileTask.getStatus() != ChunkCompileTask.Status.PENDING) {
                if (!chunkCompileTask.isCancelled()) {
                    LOGGER.warn("Chunk render task was {} when I expected it to be pending; ignoring task", chunkCompileTask.getStatus());
                }

                return;
            }

            if (!chunkCompileTask.getChunk().m_61485612()) {
                chunkCompileTask.cancel();
                return;
            }

            chunkCompileTask.setStatus(ChunkCompileTask.Status.COMPILING);
        } finally {
            chunkCompileTask.getLock().unlock();
        }

        Entity entity = Minecraft.getInstance().getCamera();
        if (entity == null) {
            chunkCompileTask.cancel();
        } else {
            chunkCompileTask.setBuffers(this.takeBuffers());
            Vec3d vec3d = Camera.getPos(entity, 1.0);
            float f = (float)vec3d.x;
            float g = (float)vec3d.y;
            float h = (float)vec3d.z;
            ChunkCompileTask.Type type = chunkCompileTask.getType();
            if (type == ChunkCompileTask.Type.REBUILD_CHUNK) {
                chunkCompileTask.getChunk().compile(f, g, h, chunkCompileTask);
            } else if (type == ChunkCompileTask.Type.RESORT_TRANSPARENCY) {
                chunkCompileTask.getChunk().rebuildTranslucent(f, g, h, chunkCompileTask);
            }

            chunkCompileTask.getLock().lock();

            try {
                if (chunkCompileTask.getStatus() != ChunkCompileTask.Status.COMPILING) {
                    if (!chunkCompileTask.isCancelled()) {
                        LOGGER.warn("Chunk render task was {} when I expected it to be compiling; aborting task", chunkCompileTask.getStatus());
                    }

                    this.releaseBuffer(chunkCompileTask);
                    return;
                }

                chunkCompileTask.setStatus(ChunkCompileTask.Status.UPLOADING);
            } finally {
                chunkCompileTask.getLock().unlock();
            }

            final CompiledChunk compiledChunk = chunkCompileTask.getCompiledChunk();
            List<ListenableFuture<Object>> list = Lists.newArrayList();
            if (type == ChunkCompileTask.Type.REBUILD_CHUNK) {
                for (BlockLayer blockLayer : BlockLayer.values()) {
                    if (compiledChunk.hasLayer(blockLayer)) {
                        list.add(
                            this.dispatcher
                                .upload(
                                    blockLayer,
                                    chunkCompileTask.getBuffers().get(blockLayer),
                                    chunkCompileTask.getChunk(),
                                    compiledChunk,
                                    chunkCompileTask.getDistanceAtCreation()
                                )
                        );
                    }
                }
            } else if (type == ChunkCompileTask.Type.RESORT_TRANSPARENCY) {
                list.add(
                    this.dispatcher
                        .upload(
                            BlockLayer.TRANSLUCENT,
                            chunkCompileTask.getBuffers().get(BlockLayer.TRANSLUCENT),
                            chunkCompileTask.getChunk(),
                            compiledChunk,
                            chunkCompileTask.getDistanceAtCreation()
                        )
                );
            }

            ListenableFuture<List<Object>> listenableFuture = Futures.allAsList(list);
            chunkCompileTask.registerCancelListener(() -> listenableFuture.cancel(false));
            Futures.addCallback(
                listenableFuture,
                new FutureCallback<List<Object>>() {
                    public void onSuccess(@Nullable List<Object> list) {
                        ChunkRenderWorker.this.releaseBuffer(chunkCompileTask);
                        chunkCompileTask.getLock().lock();

                        label43: {
                            try {
                                if (chunkCompileTask.getStatus() == ChunkCompileTask.Status.UPLOADING) {
                                    chunkCompileTask.setStatus(ChunkCompileTask.Status.DONE);
                                    break label43;
                                }

                                if (!chunkCompileTask.isCancelled()) {
                                    ChunkRenderWorker.LOGGER
                                        .warn("Chunk render task was {} when I expected it to be uploading; aborting task", chunkCompileTask.getStatus());
                                }
                            } finally {
                                chunkCompileTask.getLock().unlock();
                            }

                            return;
                        }

                        chunkCompileTask.getChunk().setCompiledChunk(compiledChunk);
                    }

                    @Override
                    public void onFailure(Throwable throwable) {
                        ChunkRenderWorker.this.releaseBuffer(chunkCompileTask);
                        if (!(throwable instanceof CancellationException) && !(throwable instanceof InterruptedException)) {
                            Minecraft.getInstance().integratedServerCrashed(CrashReport.of(throwable, "Rendering chunk"));
                        }
                    }
                }
            );
        }
    }

    private ChunkBufferBuilders takeBuffers() throws InterruptedException {
        return this.fixedBuffers != null ? this.fixedBuffers : this.dispatcher.takeBuffer();
    }

    private void releaseBuffer(ChunkCompileTask chunkCompileTask) {
        if (this.fixedBuffers == null) {
            this.dispatcher.releaseBuffer(chunkCompileTask.getBuffers());
        }
    }

    public void stop() {
        this.running = false;
    }
}

