package net.minecraft.client.render.world;

import com.google.common.util.concurrent.FutureCallback;
import java.util.List;
import java.util.concurrent.CancellationException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.util.crash.CrashReport;

@Environment(EnvType.CLIENT)
class ChunkRenderWorker__65190257 implements FutureCallback {
    ChunkRenderWorker__65190257(ChunkRenderWorker var1, ChunkCompileTask var2) {
        this.f_29706366 = var1;
        this.f_37527654 = var2;
    }

    public void onSuccess(List var1) {
        ChunkRenderWorker.m_94139703(this.f_29706366, this.f_37527654);
        this.f_37527654.getLock().lock();

        label37: {
            try {
                if (this.f_37527654.getStatus() == ChunkCompileTask__Status.UPLOADING) {
                    this.f_37527654.setStatus(ChunkCompileTask__Status.DONE);
                    break label37;
                }

                ChunkRenderWorker.m_64421844()
                    .debug("Chunk render task was " + this.f_37527654.getStatus() + " when I expected it to be uploading; aborting task");
            } finally {
                this.f_37527654.getLock().unlock();
            }

            return;
        }

        this.f_37527654.getChunk().setCompiledChunk(this.f_37527654.getCompiledChunk());
    }

    @Override
    public void onFailure(Throwable var1) {
        ChunkRenderWorker.m_94139703(this.f_29706366, this.f_37527654);
        if (!(var1 instanceof CancellationException) && !(var1 instanceof InterruptedException)) {
            Minecraft.getInstance().integratedServerCrashed(CrashReport.of(var1, "Rendering chunk"));
        }
    }
}

