package net.minecraft.client;

import java.awt.Component;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.input.Mouse;

@Environment(EnvType.CLIENT)
public class MouseInput {
    private Component origin;
    public int x;
    public int y;

    public MouseInput(Component var1) {
        this.origin = var1;
    }

    public void lockMouse() {
        Mouse.setGrabbed(true);
        this.x = 0;
        this.y = 0;
    }

    public void grabMouse() {
        Mouse.setCursorPosition(this.origin.getWidth() / 2, this.origin.getHeight() / 2);
        Mouse.setGrabbed(false);
    }

    public void updateMouse() {
        this.x = Mouse.getDX();
        this.y = Mouse.getDY();
    }
}

