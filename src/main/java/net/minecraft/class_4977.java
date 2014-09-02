package net.minecraft;

import java.util.concurrent.Callable;
import net.minecraft.entity.Entity;

class class_4977 implements Callable {
    class_4977(Entity var1) {
        this.field_6118 = var1;
    }

    public String call() {
        return this.field_6118.getTranslationKey();
    }
}

