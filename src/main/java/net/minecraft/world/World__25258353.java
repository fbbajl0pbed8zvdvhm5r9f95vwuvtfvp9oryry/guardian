package net.minecraft.world;

import java.util.concurrent.Callable;

class World__25258353 implements Callable {
    World__25258353(World var1) {
        this.f_24978310 = var1;
    }

    public String call() {
        return this.f_24978310.players.size() + " total; " + this.f_24978310.players.toString();
    }
}

