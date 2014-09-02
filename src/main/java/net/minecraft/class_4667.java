package net.minecraft;

import java.util.concurrent.Callable;
import net.minecraft.block.entity.BlockEntity;

class class_4667 implements Callable {
    class_4667(BlockEntity var1) {
        this.field_5037 = var1;
    }

    public String call() {
        return (String)BlockEntity.method_4217().get(this.field_5037.getClass()) + " // " + this.field_5037.getClass().getCanonicalName();
    }
}

