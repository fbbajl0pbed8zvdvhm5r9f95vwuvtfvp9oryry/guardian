package net.minecraft.client;

import java.awt.Component;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.options.GameOptions;

@Environment(EnvType.CLIENT)
public class Mouse {
    private final Component component;
    private final GameOptions options;
    public int x;
    public int y;

    public Mouse(Component var1, GameOptions var2) {
        this.component = var1;
        this.options = var2;
    }

    public void lock() {
        if (!this.options.touchscreen) {
            org.lwjgl.input.Mouse.setGrabbed(true);
        }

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

