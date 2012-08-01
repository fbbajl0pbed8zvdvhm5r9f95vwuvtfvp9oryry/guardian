package net.minecraft.util.crash.provider.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import org.lwjgl.Sys;

@Environment(EnvType.CLIENT)
public class LWJGLProvider implements Callable {
    public LWJGLProvider(Minecraft var1) {
        this.field_918 = var1;
    }

    public String call() {
        return Sys.getVersion();
    }
}

