package net.minecraft;

import java.util.concurrent.Callable;
import net.minecraft.entity.Entity;

class class_4978 implements Callable {
    class_4978(Entity var1) {
        this.field_11905 = var1;
    }

    public String call() {
        return this.field_11905.rider.toString();
    }
}

