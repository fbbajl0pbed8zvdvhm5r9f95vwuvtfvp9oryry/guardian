package net.minecraft.client.render.platform;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class GlStateManager__Blend {
    public GlStateManager__GlState state = new GlStateManager__GlState(3042);
    public int sfactorRGB = 1;
    public int dfactorRGB = 0;
    public int sfactorAlpha = 1;
    public int dfactorAlpha = 0;

    private GlStateManager__Blend() {
    }
}

