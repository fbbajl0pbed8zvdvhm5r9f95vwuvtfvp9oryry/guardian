package net.minecraft.world;

import java.util.concurrent.Callable;

class World__81161911 implements Callable<String> {
    World__81161911(World var1) {
        this.f_50296032 = var1;
    }

    public String call() {
        return this.f_50296032.players.size() + " total; " + this.f_50296032.players.toString();
    }
}

