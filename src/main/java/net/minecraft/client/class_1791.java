package net.minecraft.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class class_1791 implements Callable {
    class_1791(MinecraftClient var1) {
        this.field_7632 = var1;
    }

    public String call() {
        return this.field_7632.options.field_7638 == 1 ? "Off (1)" : "On (" + this.field_7632.options.field_7638 + ")";
    }
}

