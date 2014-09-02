package net.minecraft;

import com.google.common.util.concurrent.ListenableFuture;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.world.ChunkRenderThread;

@Environment(EnvType.CLIENT)
class class_4808 implements Runnable {
    class_4808(ChunkRenderThread var1, ListenableFuture var2) {
        this.field_11057 = var1;
        this.field_11056 = var2;
    }

    @Override
    public void run() {
        this.field_11056.cancel(false);
    }
}

