package net.minecraft.client.renderer.texture;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.TextureUtil;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class AbstractTexture implements TextureObject {
    protected int id = -1;
    protected boolean blur;
    protected boolean mipmap;
    protected boolean oldBlur;
    protected boolean oldMipmap;

    public void setFilter(boolean bl, boolean bl2) {
        this.blur = bl;
        this.mipmap = bl2;
        int k;
        short l;
        if (bl) {
            k = bl2 ? 9987 : 9729;
            l = 9729;
        } else {
            k = bl2 ? 9986 : 9728;
            l = 9728;
        }

        GlStateManager.texParameter(3553, 10241, k);
        GlStateManager.texParameter(3553, 10240, l);
    }

    public void pushFilter(boolean bl, boolean bl2) {
        this.oldBlur = this.blur;
        this.oldMipmap = this.mipmap;
        this.setFilter(bl, bl2);
    }

    public void popFilter() {
        this.setFilter(this.oldBlur, this.oldMipmap);
    }

    public int getId() {
        if (this.id == -1) {
            this.id = TextureUtil.generateTextureId();
        }

        return this.id;
    }

    public void releaseId() {
        if (this.id != -1) {
            TextureUtil.releaseTextureId(this.id);
            this.id = -1;
        }

    }
}

