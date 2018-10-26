package net.minecraft.client.render.texture;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.client.renderer.system.TextureUtil;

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
        int i;
        int j;
        if (bl) {
            i = bl2 ? 9987 : 9729;
            j = 9729;
        } else {
            i = bl2 ? 9986 : 9728;
            j = 9728;
        }

        GlStateManager.texParameter(3553, 10241, i);
        GlStateManager.texParameter(3553, 10240, j);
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
            this.glId = TextureUtil.generateTextureId();
        }

        return this.glId;
    }

    public void clearGlId() {
        if (this.glId != -1) {
            TextureUtil.releaseTextureId(this.glId);
            this.glId = -1;
        }
    }
}

