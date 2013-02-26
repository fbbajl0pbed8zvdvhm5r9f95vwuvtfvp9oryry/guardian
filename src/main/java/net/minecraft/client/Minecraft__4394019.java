package net.minecraft.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class Minecraft__4394019 implements Callable {
    public Minecraft__4394019(Minecraft var1) {
        this.f_2048459 = var1;
    }

    public String call() {
        return this.f_2048459.screen.getClass().getCanonicalName();
    }
}

