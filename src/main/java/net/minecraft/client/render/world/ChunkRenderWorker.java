package net.minecraft.client.render.world;

import com.google.common.collect.Lists;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import java.util.ArrayList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.Entity;
import net.minecraft.util.crash.CrashReport;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ChunkRenderWorker implements Runnable {
    private static final Logger LOGGER = LogManager.getLogger();
    private final ChunkRenderDispatcher dispatcher;

    public ChunkRenderWorker(ChunkRenderDispatcher var1) {
        this.dispatcher = var1;
    }

    @Override
    public void run() {
        while (true) {
            try {
                this.runTask(this.dispatcher.takeTask());
            } catch (InterruptedException var3) {
                LOGGER.debug("Stopping due to interrupt");
                return;
            } catch (Throwable var4) {
                CrashReport var2 = CrashReport.of(var4, "Batching chunks");
                Minecraft.getInstance().integratedServerCrashed(var2);
                return;
            }
        }
    }

    protected void runTask(ChunkCompileTask var1) {
        var1.getLock().lock();

        try {
            if (var1.getStatus() != ChunkCompileTask__Status.PENDING) {
                if (!var1.isCancelled()) {
                    LOGGER.warn("Chunk render task was " + var1.getStatus() + " when I expected it to be pending; ignoring task");
                }

                return;
            }

            var1.setStatus(ChunkCompileTask__Status.COMPILING);
        } finally {
            var1.getLock().unlock();
        }

        Entity var2 = Minecraft.getInstance().getCamera();
        if (var2 == null) {
            var1.cancel();
        } else {
            var1.setBuffers(this.dispatcher.takeBuffer());
            float var3 = (float)var2.x;
            float var4 = (float)var2.y + var2.getEyeHeight();
            float var5 = (float)var2.z;
            ChunkCompileTask__Type var6 = var1.getType();
            if (var6 == ChunkCompileTask__Type.REBUILD_CHUNK) {
                var1.getChunk().compile(var3, var4, var5, var1);
            } else if (var6 == ChunkCompileTask__Type.RESORT_TRANSPARENCY) {
                var1.getChunk().rebuildTranslucent(var3, var4, var5, var1);
            }

            var1.getLock().lock();

            try {
                if (var1.getStatus() != ChunkCompileTask__Status.COMPILING) {
                    if (!var1.isCancelled()) {
                        LOGGER.warn("Chunk render task was " + var1.getStatus() + " when I expected it to be compiling; aborting task");
                    }

                    this.releaseBuffer(var1);
                    return;
                }

                var1.setStatus(ChunkCompileTask__Status.UPLOADING);
            } finally {
                var1.getLock().unlock();
            }

            CompiledChunk var7 = var1.getCompiledChunk();
            ArrayList var8 = Lists.newArrayList();
            if (var6 == ChunkCompileTask__Type.REBUILD_CHUNK) {
                for (BlockLayer var12 : BlockLayer.values()) {
                    if (var7.hasLayer(var12)) {
                        var8.add(this.dispatcher.upload(var12, var1.getBuffers().get(var12), var1.getChunk(), var7));
                    }
                }
            } else if (var6 == ChunkCompileTask__Type.RESORT_TRANSPARENCY) {
                var8.add(this.dispatcher.upload(BlockLayer.TRANSLUCENT, var1.getBuffers().get(BlockLayer.TRANSLUCENT), var1.getChunk(), var7));
            }

            ListenableFuture var26 = Futures.allAsList(var8);
            var1.getLock().lock();

            label273: {
                try {
                    if (var1.getStatus() == ChunkCompileTask__Status.UPLOADING) {
                        var1.registerCancelListener(new ChunkRenderWorker__49095351(this, var26));
                        break label273;
                    }

                    if (!var1.isCancelled()) {
                        LOGGER.warn("Chunk render task was " + var1.getStatus() + " when I expected it to be uploading; aborting task");
                    }

                    this.releaseBuffer(var1);
                } finally {
                    var1.getLock().unlock();
                }

                return;
            }

            Futures.addCallback(var26, new ChunkRenderWorker__65190257(this, var1, var7));
        }
    }

    private void releaseBuffer(ChunkCompileTask var1) {
        this.dispatcher.releaseBuffer(var1.getBuffers());
    }
}

