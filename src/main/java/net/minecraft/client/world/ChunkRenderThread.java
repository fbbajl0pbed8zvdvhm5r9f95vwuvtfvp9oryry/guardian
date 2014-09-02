package net.minecraft.client.world;

import com.google.common.collect.Lists;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import java.util.ArrayList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2474;
import net.minecraft.class_2475;
import net.minecraft.class_4808;
import net.minecraft.class_4809;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BlockBufferBuilderStorage;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.entity.Entity;
import net.minecraft.util.crash.CrashReport;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ChunkRenderThread implements Runnable {
    private static final Logger LOGGER = LogManager.getLogger();
    private final net.minecraft.client.render.chunk.ChunkBuilder chunkBuilder;
    private final BlockBufferBuilderStorage buffers;

    public ChunkRenderThread(net.minecraft.client.render.chunk.ChunkBuilder var1) {
        this(var1, null);
    }

    public ChunkRenderThread(net.minecraft.client.render.chunk.ChunkBuilder var1, BlockBufferBuilderStorage var2) {
        this.chunkBuilder = var1;
        this.buffers = var2;
    }

    @Override
    public void run() {
        while (true) {
            try {
                this.method_10137(this.chunkBuilder.takeRebuildQueue());
            } catch (InterruptedException var3) {
                LOGGER.debug("Stopping due to interrupt");
                return;
            } catch (Throwable var4) {
                CrashReport var2 = CrashReport.create(var4, "Batching chunks");
                MinecraftClient.getInstance().crash(MinecraftClient.getInstance().addSystemDetailsToCrashReport(var2));
                return;
            }
        }
    }

    protected void method_10137(ChunkBuilder var1) {
        var1.getLock().lock();

        try {
            if (var1.method_10110() != class_2474.PENDING) {
                if (!var1.method_10121()) {
                    LOGGER.warn("Chunk render task was " + var1.method_10110() + " when I expected it to be pending; ignoring task");
                }

                return;
            }

            var1.method_10112(class_2474.COMPILING);
        } finally {
            var1.getLock().unlock();
        }

        Entity var2 = MinecraftClient.getInstance().getCameraEntity();
        if (var2 == null) {
            var1.method_10118();
        } else {
            var1.setRenderLayerBuffers(this.method_10139());
            float var3 = (float)var2.x;
            float var4 = (float)var2.y + var2.getEyeHeight();
            float var5 = (float)var2.z;
            class_2475 var6 = var1.method_10120();
            if (var6 == class_2475.REBUILD_CHUNK) {
                var1.getBuiltChunk().method_10164(var3, var4, var5, var1);
            } else if (var6 == class_2475.RESORT_TRANSPARENCY) {
                var1.getBuiltChunk().method_10155(var3, var4, var5, var1);
            }

            var1.getLock().lock();

            try {
                if (var1.method_10110() != class_2474.COMPILING) {
                    if (!var1.method_10121()) {
                        LOGGER.warn("Chunk render task was " + var1.method_10110() + " when I expected it to be compiling; aborting task");
                    }

                    this.method_10140(var1);
                    return;
                }

                var1.method_10112(class_2474.UPLOADING);
            } finally {
                var1.getLock().unlock();
            }

            ChunkAssemblyHelper var7 = var1.getChunkAssemblyHelper();
            ArrayList var8 = Lists.newArrayList();
            if (var6 == class_2475.REBUILD_CHUNK) {
                for (RenderLayer var12 : RenderLayer.values()) {
                    if (var7.isUnused(var12)) {
                        var8.add(this.chunkBuilder.upload(var12, var1.getRenderLaterBuffers().get(var12), var1.getBuiltChunk(), var7));
                    }
                }
            } else if (var6 == class_2475.RESORT_TRANSPARENCY) {
                var8.add(
                    this.chunkBuilder.upload(RenderLayer.TRANSLUCENT, var1.getRenderLaterBuffers().get(RenderLayer.TRANSLUCENT), var1.getBuiltChunk(), var7)
                );
            }

            ListenableFuture var19 = Futures.allAsList(var8);
            var1.method_10114(new class_4808(this, var19));
            Futures.addCallback(var19, new class_4809(this, var1, var7));
        }
    }

    private BlockBufferBuilderStorage method_10139() {
        return this.buffers != null ? this.buffers : this.chunkBuilder.takeBuffer();
    }

    private void method_10140(ChunkBuilder var1) {
        if (this.buffers == null) {
            this.chunkBuilder.addThreadBuffer(var1.getRenderLaterBuffers());
        }
    }
}

