package net.minecraft.client.render.world;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.BlockPos;

@Environment(EnvType.CLIENT)
class WorldRenderer__8779800 implements Callable {
    WorldRenderer__8779800(WorldRenderer var1, BlockPos var2) {
        this.f_9946706 = var1;
        this.f_1949958 = var2;
    }

    public String call() {
        return String.format("%d, %d, %d", this.f_1949958.getX(), this.f_1949958.getY(), this.f_1949958.getZ());
    }
}

