package net.minecraft.client.render.platform;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class GlStateManager__Viewport {
    public int x = 0;
    public int y = 0;
    public int width = 0;
    public int height = 0;

    private GlStateManager__Viewport() {
    }
}

