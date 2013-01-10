package net.minecraft.client.render.texture;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class TextureCoordinates {
    private int x;
    private int y;
    private int width;
    private int height;

    public TextureCoordinates(int var1, int var2, int var3, int var4) {
        this.x = var1;
        this.y = var2;
        this.width = var3;
        this.height = var4;
    }

    public TextureCoordinates move(TextureCoordinates var1) {
        int var2 = this.x;
        int var3 = this.y;
        int var4 = this.x + this.width;
        int var5 = this.y + this.height;
        int var6 = var1.getX();
        int var7 = var1.getY();
        int var8 = var6 + var1.getWidth();
        int var9 = var7 + var1.getHeight();
        this.x = Math.max(var2, var6);
        this.y = Math.max(var3, var7);
        this.width = Math.max(0, Math.min(var4, var8) - this.x);
        this.height = Math.max(0, Math.min(var5, var9) - this.y);
        return this;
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
}

