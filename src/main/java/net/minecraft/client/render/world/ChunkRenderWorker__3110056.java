package net.minecraft.client.render.world;

import com.google.common.util.concurrent.ListenableFuture;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class ChunkRenderWorker__3110056 implements Runnable {
    ChunkRenderWorker__3110056(ChunkRenderWorker var1, ListenableFuture var2) {
        this.f_8148486 = var1;
        this.f_2451907 = var2;
    }

    @Override
    public void run() {
        this.f_2451907.cancel(false);
    }
}

