package net.minecraft;

import java.util.concurrent.Callable;
import net.minecraft.entity.Entity;

class class_4979 implements Callable {
    class_4979(Entity var1) {
        this.field_11906 = var1;
    }

    public String call() {
        return this.field_11906.vehicle.toString();
    }
}

