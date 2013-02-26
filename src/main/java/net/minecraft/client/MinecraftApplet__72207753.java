package net.minecraft.client;

import java.awt.Canvas;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class MinecraftApplet__72207753 extends Canvas {
    public MinecraftApplet__72207753(MinecraftApplet var1) {
        this.f_75896559 = var1;
    }

    @Override
    public synchronized void addNotify() {
        super.addNotify();
        this.f_75896559.startThread();
    }

    @Override
    public synchronized void removeNotify() {
        this.f_75896559.stopThread();
        super.removeNotify();
    }
}

