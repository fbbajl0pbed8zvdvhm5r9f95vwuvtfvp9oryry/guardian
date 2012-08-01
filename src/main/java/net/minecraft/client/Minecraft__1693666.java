package net.minecraft.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.Sys;

@Environment(EnvType.CLIENT)
public class Minecraft__1693666 implements Callable {
    public Minecraft__1693666(Minecraft var1) {
        this.f_5345822 = var1;
    }

    public String call() {
        return Sys.getVersion();
    }
}

