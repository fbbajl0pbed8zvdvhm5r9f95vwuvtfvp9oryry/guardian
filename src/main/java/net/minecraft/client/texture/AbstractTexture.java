package net.minecraft.client.texture;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class AbstractTexture implements Texture {
    protected int glId = -1;

    @Override
    public int getGlId() {
        if (this.glId == -1) {
            this.glId = TextureUtil.getTexLevelParameter();
        }

        return this.glId;
    }

    public void clearGlId() {
        if (this.glId != -1) {
            TextureUtil.deleteTexture(this.glId);
            this.glId = -1;
        }
    }
}

