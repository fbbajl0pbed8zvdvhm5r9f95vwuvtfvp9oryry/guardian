package net.minecraft.client.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class Window {
    private final double scaledWidth;
    private final double scaledHeight;
    private int width;
    private int height;
    private int scaleFactor;

    public Window(MinecraftClient var1) {
        this.width = var1.width;
        this.height = var1.height;
        this.scaleFactor = 1;
        boolean var2 = var1.forcesUnicodeFont();
        int var3 = var1.options.guiScale;
        if (var3 == 0) {
            var3 = 1000;
        }

        while (this.scaleFactor < var3 && this.width / (this.scaleFactor + 1) >= 320 && this.height / (this.scaleFactor + 1) >= 240) {
            this.scaleFactor++;
        }

        if (var2 && this.scaleFactor % 2 != 0 && this.scaleFactor != 1) {
            this.scaleFactor--;
        }

        this.scaledWidth = (double)this.width / this.scaleFactor;
        this.scaledHeight = (double)this.height / this.scaleFactor;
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

    public int getScaleFactor() {
        return this.scaleFactor;
    }
}

