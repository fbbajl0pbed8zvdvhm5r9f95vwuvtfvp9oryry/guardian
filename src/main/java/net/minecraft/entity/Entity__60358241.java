package net.minecraft.entity;

import java.util.concurrent.Callable;

class Entity__60358241 implements Callable {
    Entity__60358241(Entity var1) {
        this.f_60079879 = var1;
    }

    public String call() {
        return this.f_60079879.vehicle.toString();
    }
}

