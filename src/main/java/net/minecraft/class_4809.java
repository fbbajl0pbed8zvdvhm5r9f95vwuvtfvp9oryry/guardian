package net.minecraft;

import com.google.common.util.concurrent.FutureCallback;
import java.util.List;
import java.util.concurrent.CancellationException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ChunkAssemblyHelper;
import net.minecraft.client.world.ChunkBuilder;
import net.minecraft.client.world.ChunkRenderThread;
import net.minecraft.util.crash.CrashReport;

@Environment(EnvType.CLIENT)
class class_4809 implements FutureCallback {
    class_4809(ChunkRenderThread var1, ChunkBuilder var2, ChunkAssemblyHelper var3) {
        this.field_11060 = var1;
        this.field_11058 = var2;
        this.field_11059 = var3;
    }

    public void onSuccess(List var1) {
        ChunkRenderThread.method_10138(this.field_11060, this.field_11058);
        this.field_11058.getLock().lock();

        label44: {
            try {
                if (this.field_11058.method_10110() == class_2474.UPLOADING) {
                    this.field_11058.method_10112(class_2474.DONE);
                    break label44;
                }

                if (!this.field_11058.method_10121()) {
                    ChunkRenderThread.method_10136()
                        .warn("Chunk render task was " + this.field_11058.method_10110() + " when I expected it to be uploading; aborting task");
                }
            } finally {
                this.field_11058.getLock().unlock();
            }

            return;
        }

        this.field_11058.getBuiltChunk().method_10159(this.field_11059);
    }

    @Override
    public void onFailure(Throwable var1) {
        ChunkRenderThread.method_10138(this.field_11060, this.field_11058);
        if (!(var1 instanceof CancellationException) && !(var1 instanceof InterruptedException)) {
            MinecraftClient.getInstance().crash(CrashReport.create(var1, "Rendering chunk"));
        }
    }
}

