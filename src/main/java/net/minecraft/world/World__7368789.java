package net.minecraft.world;

import java.util.concurrent.Callable;

class World__7368789 implements Callable<String> {
    World__7368789(World var1) {
        this.f_8329625 = var1;
    }

    public String call() {
        return this.f_8329625.players.size() + " total; " + this.f_8329625.players.toString();
    }
}

