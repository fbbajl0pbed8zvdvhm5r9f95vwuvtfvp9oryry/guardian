package net.minecraft.client;

import java.awt.Component;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class Mouse {
    private Component component;
    public int x;
    public int y;

    public Mouse(Component var1) {
        this.component = var1;
    }

    public void lock() {
        org.lwjgl.input.Mouse.setGrabbed(true);
        this.x = 0;
        this.y = 0;
    }

    public void unlock() {
        org.lwjgl.input.Mouse.setCursorPosition(this.component.getWidth() / 2, this.component.getHeight() / 2);
        org.lwjgl.input.Mouse.setGrabbed(false);
    }

    public void tick() {
        this.x = org.lwjgl.input.Mouse.getDX();
        this.y = org.lwjgl.input.Mouse.getDY();
    }
}

