package net.minecraft.client.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class Window {
    private final double scaledWidth;
    private final double scaledHeight;
    private int width;
    private int height;
    private int scale;

    public Window(Minecraft var1, int var2, int var3) {
        this.width = var2;
        this.height = var3;
        this.scale = 1;
        boolean var4 = var1.isUnicode();
        int var5 = var1.options.guiScale;
        if (var5 == 0) {
            var5 = 1000;
        }

        while (this.scale < var5 && this.width / (this.scale + 1) >= 320 && this.height / (this.scale + 1) >= 240) {
            this.scale++;
        }

        if (var4 && this.scale % 2 != 0 && this.scale != 1) {
            this.scale--;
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

