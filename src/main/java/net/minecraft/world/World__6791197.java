package net.minecraft.world;

import java.util.concurrent.Callable;

class World__6791197 implements Callable {
    World__6791197(World var1) {
        this.f_5000756 = var1;
    }

    public String call() {
        return this.f_5000756.players.size() + " total; " + this.f_5000756.players.toString();
    }
}

