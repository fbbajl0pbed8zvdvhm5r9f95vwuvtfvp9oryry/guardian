package net.minecraft.client.texture;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.TriState;

@Environment(EnvType.CLIENT)
public abstract class AbstractTexture implements AutoCloseable {
    @Nullable
    protected DrawableTexture glTexture;
    protected boolean bilinear;

    public void setClamp(boolean clamp) {
        if (this.glTexture == null) {
            throw new IllegalStateException("Texture does not exist, can't change its clamp before something initializes it");
        }

        this.glTexture.setClamp(clamp ? ClampedTexture.CLAMP_TO_EDGE : ClampedTexture.REPEAT);
    }

    public void setFilter(TriState bilinear, boolean mipmap) {
        this.setFilter(bilinear.asBoolean(this.bilinear), mipmap);
    }

    public void setFilter(boolean bilinear, boolean mipmap) {
        if (this.glTexture == null) {
            throw new IllegalStateException("Texture does not exist, can't get change its filter before something initializes it");
        }

        this.glTexture.setFilter(bilinear ? FilteredTexture.LINEAR : FilteredTexture.NEAREST, mipmap);
    }

    public void bindTexture() {
        if (this.glTexture == null) {
            throw new IllegalStateException("Texture does not exist, can't bind it before something initializes it");
        }

        this.glTexture.bindTexture();
    }

    @Override
    public void close() {
        if (this.glTexture != null) {
            this.glTexture.close();
            this.glTexture = null;
        }
    }

    public DrawableTexture getGlTexture() {
        if (this.glTexture == null) {
            throw new IllegalStateException("Texture does not exist, can't get it before something initializes it");
        } else {
            return this.glTexture;
        }
    }
}

