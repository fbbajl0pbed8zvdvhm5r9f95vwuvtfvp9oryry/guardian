package net.minecraft.client.render.platform;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class GlStateManager__ColorMask {
    public boolean r = true;
    public boolean g = true;
    public boolean b = true;
    public boolean a = true;

    private GlStateManager__ColorMask() {
    }
}

