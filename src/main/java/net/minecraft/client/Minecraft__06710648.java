package net.minecraft.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class Minecraft__06710648 implements Callable {
    public Minecraft__06710648(Minecraft var1) {
        this.f_16767274 = var1;
    }

    public String call() {
        return this.f_16767274.options.skin;
    }
}

