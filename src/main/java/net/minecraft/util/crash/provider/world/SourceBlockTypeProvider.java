package net.minecraft.util.crash.provider.world;

import java.util.concurrent.Callable;
import net.minecraft.world.World;

class SourceBlockTypeProvider implements Callable {
    SourceBlockTypeProvider(World var1) {
        this.world = var1;
    }

    public String call() {
        return this.world.loadedEntities.size() + " total; " + this.world.loadedEntities.toString();
    }
}

