package net.minecraft.client.render.platform;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class GlStateManager__PolygonOffset {
    public GlStateManager__GlState fill = new GlStateManager__GlState(32823);
    public GlStateManager__GlState line = new GlStateManager__GlState(10754);
    public float factor = 0.0F;
    public float units = 0.0F;

    private GlStateManager__PolygonOffset() {
    }
}

