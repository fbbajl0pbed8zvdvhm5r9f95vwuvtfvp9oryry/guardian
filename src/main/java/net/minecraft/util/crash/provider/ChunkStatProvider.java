package net.minecraft.util.crash.provider;

import java.util.concurrent.Callable;
import net.minecraft.world.World;

class ChunkStatProvider implements Callable {
    ChunkStatProvider(World var1) {
        this.world = var1;
    }

    public String call() {
        return this.world.chunkProvider.getChunkProviderName();
    }
}

