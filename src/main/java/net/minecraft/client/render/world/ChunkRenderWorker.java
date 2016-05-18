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
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.Entity;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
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
                    LOGGER.warn("Chunk render task was {} when I expected it to be pending; ignoring task", new Object[]{chunkCompileTask.getStatus()});
                }

                return;
            }

            BlockPos blockPos = new BlockPos(Minecraft.getInstance().player);
            BlockPos blockPos2 = chunkCompileTask.getChunk().getOrigin();
            int i = 16;
            int j = 8;
            int k = 24;
            if (blockPos2.add(8, 8, 8).squaredDistanceTo(blockPos) > 576.0) {
                World world = chunkCompileTask.getChunk().getWorld();
                BlockPos.Mutable mutable = new BlockPos.Mutable(blockPos2);
                if (!this.exists(mutable.set(blockPos2).move(Direction.WEST, 16), world)
                    || !this.exists(mutable.set(blockPos2).move(Direction.NORTH, 16), world)
                    || !this.exists(mutable.set(blockPos2).move(Direction.EAST, 16), world)
                    || !this.exists(mutable.set(blockPos2).move(Direction.SOUTH, 16), world)) {
                    return;
                }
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
            float f = (float)entity.x;
            float g = (float)entity.y + entity.getEyeHeight();
            float h = (float)entity.z;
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
                        LOGGER.warn("Chunk render task was {} when I expected it to be compiling; aborting task", new Object[]{chunkCompileTask.getStatus()});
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

            final ListenableFuture<List<Object>> listenableFuture = Futures.allAsList(list);
            chunkCompileTask.registerCancelListener(new Runnable() {
                @Override
                public void run() {
                    listenableFuture.cancel(false);
                }
            });
            Futures.addCallback(
                listenableFuture,
                new FutureCallback<List<Object>>() {
                    public void onSuccess(@Nullable List<Object> list) {
                        ChunkRenderWorker.this.releaseBuffer(chunkCompileTask);
                        chunkCompileTask.getLock().lock();

                        label44: {
                            try {
                                if (chunkCompileTask.getStatus() == ChunkCompileTask.Status.UPLOADING) {
                                    chunkCompileTask.setStatus(ChunkCompileTask.Status.DONE);
                                    break label44;
                                }

                                if (!chunkCompileTask.isCancelled()) {
                                    ChunkRenderWorker.LOGGER
                                        .warn(
                                            "Chunk render task was {} when I expected it to be uploading; aborting task",
                                            new Object[]{chunkCompileTask.getStatus()}
                                        );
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

    private boolean exists(BlockPos blockPos, World world) {
        return !world.getChunkAt(blockPos.getX() >> 4, blockPos.getZ() >> 4).isEmpty();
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

