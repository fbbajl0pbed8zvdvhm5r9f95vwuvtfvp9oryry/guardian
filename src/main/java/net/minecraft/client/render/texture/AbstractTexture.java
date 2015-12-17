package net.minecraft.client.render.texture;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.platform.GlStateManager;

@Environment(EnvType.CLIENT)
public abstract class AbstractTexture implements Texture {
    protected int glId = -1;
    protected boolean blur;
    protected boolean mipmap;
    protected boolean prevBlur;
    protected boolean prevMipmap;

    public void setFilter(boolean bl, boolean bl2) {
        this.blur = bl;
        this.mipmap = bl2;
        int i = -1;
        int j = -1;
        short var6;
        if (bl) {
            i = bl2 ? 9987 : 9729;
            var6 = 9729;
        } else {
            i = bl2 ? 9986 : 9728;
            var6 = 9728;
        }

        GlStateManager.texParameter(3553, 10241, i);
        GlStateManager.texParameter(3553, 10240, var6);
    }

    @Override
    public void pushFilter(boolean bl, boolean bl2) {
        this.prevBlur = this.blur;
        this.prevMipmap = this.mipmap;
        this.setFilter(bl, bl2);
    }

    @Override
    public void popFilter() {
        this.setFilter(this.prevBlur, this.prevMipmap);
    }

    @Override
    public int getGlId() {
        if (this.glId == -1) {
            this.glId = TextureUtil.genTextures();
        }

        return this.glId;
    }

    public void clearGlId() {
        if (this.glId != -1) {
            TextureUtil.deleteTextures(this.glId);
            this.glId = -1;
        }
    }
}

