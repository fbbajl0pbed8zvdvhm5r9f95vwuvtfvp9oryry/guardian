package net.minecraft;

import java.util.concurrent.Callable;
import net.minecraft.world.CommandBlockExecutor;

class class_4602 implements Callable {
    class_4602(CommandBlockExecutor var1) {
        this.field_9197 = var1;
    }

    public String call() {
        return this.field_9197.getCommand();
    }
}

