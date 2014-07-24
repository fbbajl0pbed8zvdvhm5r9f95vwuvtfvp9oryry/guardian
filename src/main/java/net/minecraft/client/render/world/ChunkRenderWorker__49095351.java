package net.minecraft.client.render.world;

import com.google.common.util.concurrent.ListenableFuture;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class ChunkRenderWorker__49095351 implements Runnable {
    ChunkRenderWorker__49095351(ChunkRenderWorker var1, ListenableFuture var2) {
        this.f_34989970 = var1;
        this.f_85052323 = var2;
    }

    @Override
    public void run() {
        this.f_85052323.cancel(false);
    }
}

