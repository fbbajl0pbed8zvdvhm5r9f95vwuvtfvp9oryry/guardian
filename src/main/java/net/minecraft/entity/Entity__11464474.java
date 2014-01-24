package net.minecraft.entity;

import java.util.concurrent.Callable;

class Entity__11464474 implements Callable {
    Entity__11464474(Entity var1) {
        this.f_44209356 = var1;
    }

    public String call() {
        return this.f_44209356.rider.toString();
    }
}

