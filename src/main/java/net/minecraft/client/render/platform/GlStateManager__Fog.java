package net.minecraft.client.render.platform;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class GlStateManager__Fog {
    public GlStateManager__GlState state = new GlStateManager__GlState(2912);
    public int mode = 2048;
    public float density = 1.0F;
    public float start = 0.0F;
    public float end = 1.0F;

    private GlStateManager__Fog() {
    }
}

