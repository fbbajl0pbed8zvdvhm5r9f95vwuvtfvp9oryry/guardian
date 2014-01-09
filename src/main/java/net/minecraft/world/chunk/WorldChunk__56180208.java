package net.minecraft.world.chunk;

import java.util.concurrent.Callable;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;

class WorldChunk__56180208 implements Callable {
    WorldChunk__56180208(WorldChunk var1, int var2, int var3, int var4) {
        this.chunk = var1;
        this.x = var2;
        this.y = var3;
        this.z = var4;
    }

    public String call() {
        return CrashReportCategory.formatPosition(new BlockPos(this.chunk.chunkX * 16 + this.x, this.y, this.chunk.chunkZ * 16 + this.z));
    }
}

