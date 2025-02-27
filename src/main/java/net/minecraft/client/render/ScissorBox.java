package net.minecraft.client.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ScissorBox {
    private boolean active;
    private int x;
    private int y;
    private int width;
    private int height;

    public void activateAndSet(int x, int y, int width, int height) {
        this.active = true;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public void deactivate() {
        this.active = false;
    }

    public boolean isActive() {
        return this.active;
    }

    public int getX() {
        return this.x;
    }

    public int getY() {
        return this.y;
    }

    public int getWidth() {
        return this.width;
    }

    public int getHeight() {
        return this.height;
    }

    public void copyFrom(ScissorBox from) {
        this.active = from.active;
        this.x = from.x;
        this.y = from.y;
        this.width = from.width;
        this.height = from.height;
    }
}

