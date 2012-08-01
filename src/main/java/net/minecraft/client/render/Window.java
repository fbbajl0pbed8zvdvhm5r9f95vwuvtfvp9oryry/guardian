package net.minecraft.client.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.options.GameOptions;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class Window {
    private int width;
    private int height;
    private double scaledWidth;
    private double scaledHeight;
    private int scale;

    public Window(GameOptions var1, int var2, int var3) {
        this.width = var2;
        this.height = var3;
        this.scale = 1;
        int var4 = var1.guiScale;
        if (var4 == 0) {
            var4 = 1000;
        }

        while (this.scale < var4 && this.width / (this.scale + 1) >= 320 && this.height / (this.scale + 1) >= 240) {
            this.scale++;
        }

        this.scaledWidth = (double)this.width / this.scale;
        this.scaledHeight = (double)this.height / this.scale;
        this.width = MathHelper.ceil(this.scaledWidth);
        this.height = MathHelper.ceil(this.scaledHeight);
    }

    public int getWidth() {
        return this.width;
    }

    public int getHeight() {
        return this.height;
    }

    public double getScaledWidth() {
        return this.scaledWidth;
    }

    public double getScaledHeight() {
        return this.scaledHeight;
    }

    public int getScale() {
        return this.scale;
    }
}

