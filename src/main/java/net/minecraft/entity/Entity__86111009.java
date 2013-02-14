package net.minecraft.entity;

import java.util.concurrent.Callable;

class Entity__86111009 implements Callable<String> {
    Entity__86111009(Entity var1) {
        this.f_43263918 = var1;
    }

    public String call() {
        return this.f_43263918.getName();
    }
}

