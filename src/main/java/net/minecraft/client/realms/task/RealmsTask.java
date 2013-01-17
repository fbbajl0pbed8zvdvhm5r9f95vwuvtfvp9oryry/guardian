package net.minecraft.client.realms.task;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.realms.gui.screen.RealmsLoadingScreen;

@Environment(EnvType.CLIENT)
public abstract class RealmsTask implements Runnable {
    protected RealmsLoadingScreen loadingScreen;

    public void setLoadingScreen(RealmsLoadingScreen var1) {
        this.loadingScreen = var1;
    }

    public void setMessage(String var1) {
        this.loadingScreen.setMessage(var1);
    }

    public void setTitle(String var1) {
        this.loadingScreen.setTitle(var1);
    }

    public Minecraft getMinecraft() {
        return this.loadingScreen.getMinecraft();
    }

    public boolean isCancelled() {
        return this.loadingScreen.isCancelled();
    }

    public void tick() {
    }

    public void buttonClicked(ButtonWidget var1) {
    }

    public void init() {
    }
}

