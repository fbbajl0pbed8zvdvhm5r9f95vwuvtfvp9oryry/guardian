package net.minecraft.client.awt;

import java.awt.Canvas;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftApplet;

@Environment(EnvType.CLIENT)
public class AppletCanvas extends Canvas {
    public AppletCanvas(MinecraftApplet var1) {
        this.applet = var1;
    }

    @Override
    public synchronized void addNotify() {
        super.addNotify();
        this.applet.startMainThread();
    }

    @Override
    public synchronized void removeNotify() {
        this.applet.stopMainThread();
        super.removeNotify();
    }
}

