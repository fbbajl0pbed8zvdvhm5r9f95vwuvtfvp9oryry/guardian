package net.minecraft;

import java.util.concurrent.Callable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;

class class_4976 implements Callable {
    class_4976(Entity var1) {
        this.field_5326 = var1;
    }

    public String call() {
        return EntityType.getEntityName(this.field_5326) + " (" + this.field_5326.getClass().getCanonicalName() + ")";
    }
}

