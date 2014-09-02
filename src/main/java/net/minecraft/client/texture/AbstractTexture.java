package net.minecraft.client.texture;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public abstract class AbstractTexture implements Texture {
    protected int glId = -1;
    protected boolean bilinear;
    protected boolean mipmap;
    protected boolean lastBilinear;
    protected boolean lastMipmap;

    public void setFilter(boolean var1, boolean var2) {
        this.bilinear = var1;
        this.mipmap = var2;
        int var3 = -1;
        short var4 = -1;
        if (var1) {
            var3 = var2 ? 9987 : 9729;
            var4 = 9729;
        } else {
            var3 = var2 ? 9986 : 9728;
            var4 = 9728;
        }

        GL11.glTexParameteri(3553, 10241, var3);
        GL11.glTexParameteri(3553, 10240, var4);
    }

    @Override
    public void pushFilter(boolean var1, boolean var2) {
        this.lastBilinear = this.bilinear;
        this.lastMipmap = this.mipmap;
        this.setFilter(var1, var2);
    }

    @Override
    public void pop() {
        this.setFilter(this.lastBilinear, this.lastMipmap);
    }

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

