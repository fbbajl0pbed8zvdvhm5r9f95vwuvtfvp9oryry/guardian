package net.minecraft.entity;

import java.util.concurrent.Callable;

class Entity__91836059 implements Callable<String> {
    Entity__91836059(Entity var1) {
        this.f_02416543 = var1;
    }

    public String call() {
        return Entities.getKey(this.f_02416543) + " (" + this.f_02416543.getClass().getCanonicalName() + ")";
    }
}

