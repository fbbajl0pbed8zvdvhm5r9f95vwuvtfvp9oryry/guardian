package net.minecraft;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.Sys;

@Environment(EnvType.CLIENT)
class class_4729 implements Callable {
    class_4729(MinecraftClient var1) {
        this.field_10315 = var1;
    }

    public String call() {
        return Sys.getVersion();
    }
}

