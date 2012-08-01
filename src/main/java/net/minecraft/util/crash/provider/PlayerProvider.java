package net.minecraft.util.crash.provider;

import java.util.concurrent.Callable;
import net.minecraft.world.World;

class PlayerProvider implements Callable {
    PlayerProvider(World var1) {
        this.world = var1;
    }

    public String call() {
        return this.world.playerEntities.size() + " total; " + this.world.playerEntities.toString();
    }
}

