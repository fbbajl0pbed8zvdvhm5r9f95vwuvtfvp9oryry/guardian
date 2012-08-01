package net.minecraft.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class Minecraft__6607485 implements Callable {
    public Minecraft__6607485(Minecraft var1) {
        this.f_6229147 = var1;
    }

    public String call() {
        return this.f_6229147.options.skin;
    }
}

