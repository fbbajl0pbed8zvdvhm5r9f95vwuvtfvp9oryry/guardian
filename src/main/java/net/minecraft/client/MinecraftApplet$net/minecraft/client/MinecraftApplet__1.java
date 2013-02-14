package net.minecraft.client.MinecraftApplet$net.minecraft.client;

import java.awt.Canvas;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftApplet;

@Environment(EnvType.CLIENT)
class MinecraftApplet__1 extends Canvas {
    MinecraftApplet__1(MinecraftApplet var1) {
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

