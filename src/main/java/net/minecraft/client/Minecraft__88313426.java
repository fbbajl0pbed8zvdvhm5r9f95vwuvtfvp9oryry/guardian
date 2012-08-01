package net.minecraft.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.Sys;

@Environment(EnvType.CLIENT)
public class Minecraft__88313426 implements Callable {
    public Minecraft__88313426(Minecraft var1) {
        this.f_55820670 = var1;
    }

    public String call() {
        return Sys.getVersion();
    }
}

