package net.minecraft.entity;

import java.util.concurrent.Callable;

class Entity__6522213 implements Callable {
    Entity__6522213(Entity var1) {
        this.f_1217114 = var1;
    }

    public String call() {
        return this.f_1217114.vehicle.toString();
    }
}

