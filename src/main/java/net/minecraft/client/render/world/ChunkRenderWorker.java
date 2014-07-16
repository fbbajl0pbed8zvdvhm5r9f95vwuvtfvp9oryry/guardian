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
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ChunkRenderWorker implements Runnable {
    private static final Logger LOGGER = LogManager.getLogger();
    private final ChunkRenderDispatcher dispatcher;
    private Thread thread;

    public ChunkRenderWorker(ChunkRenderDispatcher var1) {
        this.dispatcher = var1;
    }

    @Override
    public void run() {
        while (true) {
            try {
                ChunkCompileTask var1 = this.dispatcher.takeTask();
                var1.getLock().lock();

                try {
                    if (var1.getStatus() != ChunkCompileTask__Status.PENDING) {
                        LOGGER.debug("Chunk render task was " + var1.getStatus() + " when I expected it to be pending; ignoring task");
                        continue;
                    }

                    var1.setStatus(ChunkCompileTask__Status.COMPILING);
                } finally {
                    var1.getLock().unlock();
                }

                this.runTask(var1);
            } catch (InterruptedException var6) {
                LOGGER.debug("Stopping due to interrupt");
                return;
            }
        }
    }

    protected void runTask(ChunkCompileTask var1) {
        Entity var2 = Minecraft.getInstance().getCamera();
        if (var2 == null) {
            var1.cancel();
        } else {
            var1.setBuffers(this.dispatcher.takeBuffer());
            if (var1.getType() == ChunkCompileTask__Type.REBUILD_CHUNK) {
                var1.getChunk().compile((float)var2.x, (float)var2.y + var2.getEyeHeight(), (float)var2.z, var1);
            } else if (var1.getType() == ChunkCompileTask__Type.RESORT_TRANSPARENCY) {
                var1.getChunk().rebuildTranslucent((float)var2.x, (float)var2.y + var2.getEyeHeight(), (float)var2.z, var1);
            }

            var1.getLock().lock();

            try {
                if (var1.getStatus() != ChunkCompileTask__Status.COMPILING) {
                    LOGGER.debug("Chunk render task was " + var1.getStatus() + " when I expected it to be compiling; aborting task");
                    this.releaseBuffer(var1);
                    return;
                }

                var1.setStatus(ChunkCompileTask__Status.UPLOADING);
            } finally {
                var1.getLock().unlock();
            }

            if (var1.getCompiledChunk().isEmpty()) {
                this.releaseBuffer(var1);
            } else {
                ArrayList var3 = Lists.newArrayList();
                if (var1.getType() == ChunkCompileTask__Type.REBUILD_CHUNK) {
                    for (BlockLayer var7 : BlockLayer.values()) {
                        if (var1.getCompiledChunk().hasLayer(var7)) {
                            var3.add(this.dispatcher.upload(var7, var1.getBuffers().get(var7), var1.getChunk(), var1.getCompiledChunk()));
                        }
                    }
                } else if (var1.getType() == ChunkCompileTask__Type.RESORT_TRANSPARENCY) {
                    var3.add(
                        this.dispatcher.upload(BlockLayer.TRANSLUCENT, var1.getBuffers().get(BlockLayer.TRANSLUCENT), var1.getChunk(), var1.getCompiledChunk())
                    );
                }

                ListenableFuture var15 = Futures.allAsList(var3);
                var1.getLock().lock();

                label154: {
                    try {
                        if (var1.getStatus() == ChunkCompileTask__Status.UPLOADING) {
                            var1.registerCancelListener(new ChunkRenderWorker__49095351(this, var15));
                            break label154;
                        }

                        LOGGER.debug("Chunk render task was " + var1.getStatus() + " when I expected it to be uploading; aborting task");
                        this.releaseBuffer(var1);
                    } finally {
                        var1.getLock().unlock();
                    }

                    return;
                }

                Futures.addCallback(var15, new ChunkRenderWorker__65190257(this, var1));
            }
        }
    }

    private void releaseBuffer(ChunkCompileTask var1) {
        this.dispatcher.releaseBuffer(var1.getBuffers());
    }

    public void setThread(Thread var1) {
        this.thread = var1;
    }
}

