package net.minecraft.util.crash.provider.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.Sys;

@Environment(EnvType.CLIENT)
class LWJGLProvider implements Callable {
    LWJGLProvider(MinecraftClient var1) {
        this.client = var1;
    }

    public String call() {
        return Sys.getVersion();
    }
}

