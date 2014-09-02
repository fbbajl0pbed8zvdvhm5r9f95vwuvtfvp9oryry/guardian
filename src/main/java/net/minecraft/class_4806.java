package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.chunk.ChunkBuilder;

@Environment(EnvType.CLIENT)
class class_4806 implements Runnable {
    class_4806(ChunkBuilder var1, net.minecraft.client.world.ChunkBuilder var2) {
        this.field_11047 = var1;
        this.field_11046 = var2;
    }

    @Override
    public void run() {
        ChunkBuilder.method_10128(this.field_11047).remove(this.field_11046);
    }
}

