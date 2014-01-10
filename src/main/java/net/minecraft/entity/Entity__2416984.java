package net.minecraft.entity;

import java.util.concurrent.Callable;

class Entity__2416984 implements Callable {
    Entity__2416984(Entity var1) {
        this.f_2445261 = var1;
    }

    public String call() {
        return this.f_2445261.rider.toString();
    }
}

