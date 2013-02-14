package net.minecraft.entity;

import java.util.concurrent.Callable;

class Entity__3192569 implements Callable<String> {
    Entity__3192569(Entity var1) {
        this.f_0685430 = var1;
    }

    public String call() {
        return this.f_0685430.getName();
    }
}

