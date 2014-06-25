package net.minecraft.client.render.platform;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
class GlStateManager__GlState {
    private final int cap;
    private boolean enabled = false;

    public GlStateManager__GlState(int var1) {
        this.cap = var1;
    }

    public void disable() {
        this.setEnabled(false);
    }

    public void enable() {
        this.setEnabled(true);
    }

    public void setEnabled(boolean var1) {
        if (var1 != this.enabled) {
            this.enabled = var1;
            if (var1) {
                GL11.glEnable(this.cap);
            } else {
                GL11.glDisable(this.cap);
            }
        }
    }
}

