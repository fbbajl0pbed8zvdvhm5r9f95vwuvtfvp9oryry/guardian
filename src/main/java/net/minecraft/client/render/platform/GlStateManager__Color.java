package net.minecraft.client.render.platform;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class GlStateManager__Color {
    public float r = 1.0F;
    public float g = 1.0F;
    public float b = 1.0F;
    public float a = 1.0F;

    public GlStateManager__Color() {
    }

    public GlStateManager__Color(float var1, float var2, float var3, float var4) {
        this.r = var1;
        this.g = var2;
        this.b = var3;
        this.a = var4;
    }
}

