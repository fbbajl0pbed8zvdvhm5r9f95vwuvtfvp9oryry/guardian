package net.minecraft;

import java.util.concurrent.Callable;
import net.minecraft.world.CommandBlockExecutor;

class class_4603 implements Callable {
    class_4603(CommandBlockExecutor var1) {
        this.field_9198 = var1;
    }

    public String call() {
        return this.field_9198.getTranslationKey();
    }
}

