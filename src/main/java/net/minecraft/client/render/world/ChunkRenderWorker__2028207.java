package net.minecraft.client.render.world;

import com.google.common.util.concurrent.FutureCallback;
import java.util.List;
import java.util.concurrent.CancellationException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.util.crash.CrashReport;

@Environment(EnvType.CLIENT)
class ChunkRenderWorker__2028207 implements FutureCallback {
    ChunkRenderWorker__2028207(ChunkRenderWorker var1, ChunkCompileTask var2, CompiledChunk var3) {
        this.f_9944227 = var1;
        this.f_1403720 = var2;
        this.f_5072426 = var3;
    }

    public void onSuccess(List var1) {
        ChunkRenderWorker.m_2317118(this.f_9944227, this.f_1403720);
        this.f_1403720.getLock().lock();

        label44: {
            try {
                if (this.f_1403720.getStatus() == ChunkCompileTask__Status.UPLOADING) {
                    this.f_1403720.setStatus(ChunkCompileTask__Status.DONE);
                    break label44;
                }

                if (!this.f_1403720.isCancelled()) {
                    ChunkRenderWorker.m_2905079()
                        .warn("Chunk render task was " + this.f_1403720.getStatus() + " when I expected it to be uploading; aborting task");
                }
            } finally {
                this.f_1403720.getLock().unlock();
            }

            return;
        }

        this.f_1403720.getChunk().setCompiledChunk(this.f_5072426);
    }

    @Override
    public void onFailure(Throwable var1) {
        ChunkRenderWorker.m_2317118(this.f_9944227, this.f_1403720);
        if (!(var1 instanceof CancellationException) && !(var1 instanceof InterruptedException)) {
            Minecraft.getInstance().integratedServerCrashed(CrashReport.of(var1, "Rendering chunk"));
        }
    }
}

