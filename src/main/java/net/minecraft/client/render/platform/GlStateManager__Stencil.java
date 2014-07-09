package net.minecraft.client.render.platform;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class GlStateManager__Stencil {
    public GlStateManager__StencilFunc func = new GlStateManager__StencilFunc(null);
    public int mask = -1;
    public int fail = 7680;
    public int zfail = 7680;
    public int zpass = 7680;

    private GlStateManager__Stencil() {
    }
}

