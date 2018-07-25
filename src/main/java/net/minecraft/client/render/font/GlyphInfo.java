package net.minecraft.client.render.font;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface GlyphInfo {
    float getWidth();

    default float getWidth(boolean bl) {
        return this.getWidth() + (bl ? this.getBoldOffset() : 0.0F);
    }

    default float getBearingX() {
        return 0.0F;
    }

    default float getBoldOffset() {
        return 1.0F;
    }

    default float getShadowOffset() {
        return 1.0F;
    }
}

