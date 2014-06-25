package net.minecraft.client.render.platform;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class GlStateManager__Depth {
    public GlStateManager__GlState state = new GlStateManager__GlState(2929);
    public boolean mask = true;
    public int func = 513;

    private GlStateManager__Depth() {
    }
}

