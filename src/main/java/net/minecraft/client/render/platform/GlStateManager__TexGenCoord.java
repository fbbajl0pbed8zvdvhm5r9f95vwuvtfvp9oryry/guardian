package net.minecraft.client.render.platform;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class GlStateManager__TexGenCoord {
    public GlStateManager__GlState state;
    public int coord;
    public int mode = -1;

    public GlStateManager__TexGenCoord(int var1, int var2) {
        this.coord = var1;
        this.state = new GlStateManager__GlState(var2);
    }
}

