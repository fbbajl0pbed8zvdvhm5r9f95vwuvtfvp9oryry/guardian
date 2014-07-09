package net.minecraft.client.render.platform;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class GlStateManager__Clear {
    public double depth = 1.0;
    public GlStateManager__Color color = new GlStateManager__Color(0.0F, 0.0F, 0.0F, 0.0F);
    public int stencil = 0;

    private GlStateManager__Clear() {
    }
}

