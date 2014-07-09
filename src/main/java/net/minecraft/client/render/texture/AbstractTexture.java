package net.minecraft.client.render.texture;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public abstract class AbstractTexture implements Texture {
    protected int glId = -1;
    protected boolean blur;
    protected boolean mipmap;
    protected boolean prevBlur;
    protected boolean prevMipmap;

    public void setFilter(boolean var1, boolean var2) {
        this.blur = var1;
        this.mipmap = var2;
        int var3 = -1;
        short var4 = -1;
        if (var1) {
            var3 = var2 ? 9987 : 9729;
            var4 = 9729;
        } else {
            var3 = var2 ? 9986 : 9729;
            var4 = 9728;
        }

        GL11.glTexParameteri(3553, 10241, var3);
        GL11.glTexParameteri(3553, 10240, var4);
    }

    @Override
    public void pushFilter(boolean var1, boolean var2) {
        this.prevBlur = this.blur;
        this.prevMipmap = this.mipmap;
        this.setFilter(var1, var2);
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

