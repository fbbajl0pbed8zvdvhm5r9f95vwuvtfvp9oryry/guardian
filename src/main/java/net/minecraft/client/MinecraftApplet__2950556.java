package net.minecraft.client;

import java.awt.Canvas;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class MinecraftApplet__2950556 extends Canvas {
    public MinecraftApplet__2950556(MinecraftApplet var1) {
        this.f_2664062 = var1;
    }

    @Override
    public synchronized void addNotify() {
        super.addNotify();
        this.f_2664062.startThread();
    }

    @Override
    public synchronized void removeNotify() {
        this.f_2664062.stopThread();
        super.removeNotify();
    }
}

