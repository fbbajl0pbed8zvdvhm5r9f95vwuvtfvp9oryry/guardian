package net.minecraft.client.render.world;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.BlockPos;

@Environment(EnvType.CLIENT)
class WorldRenderer__14597591 implements Callable {
    WorldRenderer__14597591(WorldRenderer var1, BlockPos var2) {
        this.f_76317602 = var1;
        this.f_31729960 = var2;
    }

    public String call() {
        return String.format("%d, %d, %d", this.f_31729960.getX(), this.f_31729960.getY(), this.f_31729960.getZ());
    }
}

