package net.minecraft.entity;

import java.util.concurrent.Callable;

class Entity__7846441 implements Callable<String> {
    Entity__7846441(Entity var1) {
        this.f_1921924 = var1;
    }

    public String call() {
        return Entities.getKey(this.f_1921924) + " (" + this.f_1921924.getClass().getCanonicalName() + ")";
    }
}

