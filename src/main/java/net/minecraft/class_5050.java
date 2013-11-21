package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class class_5050 extends ThreadGroup {
    class_5050(class_5049 var1, String var2) {
        super(var2);
        this.field_22795 = var1;
    }

    @Override
    public void uncaughtException(Thread var1, Throwable var2) {
        class_5049.method_22230().error("Uncaught in thread {}: {}", var1.getName(), var2);
    }
}

