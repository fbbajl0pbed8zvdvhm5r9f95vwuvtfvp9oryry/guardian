package net.minecraft.client.render.platform;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class GlStateManager__TexGen {
    public GlStateManager__TexGenCoord s = new GlStateManager__TexGenCoord(8192, 3168);
    public GlStateManager__TexGenCoord t = new GlStateManager__TexGenCoord(8193, 3169);
    public GlStateManager__TexGenCoord r = new GlStateManager__TexGenCoord(8194, 3170);
    public GlStateManager__TexGenCoord q = new GlStateManager__TexGenCoord(8195, 3171);

    private GlStateManager__TexGen() {
    }
}

