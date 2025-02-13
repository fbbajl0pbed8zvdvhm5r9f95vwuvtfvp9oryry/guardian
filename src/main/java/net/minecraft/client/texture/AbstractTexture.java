package net.minecraft.client.texture;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.TriState;

@Environment(EnvType.CLIENT)
public abstract class AbstractTexture implements AutoCloseable {
    @Nullable
    protected DrawableTexture field_56974;
    protected boolean bilinear;

    public void setClamp(boolean clamp) {
        if (this.field_56974 == null) {
            throw new IllegalStateException("Texture does not exist, can't change its clamp before something initializes it");
        }

        this.field_56974.setClamp(clamp ? ClampedTexture.CLAMP_TO_EDGE : ClampedTexture.REPEAT);
    }

    public void setFilter(TriState bilinear, boolean mipmap) {
        this.setFilter(bilinear.asBoolean(this.bilinear), mipmap);
    }

    public void setFilter(boolean bilinear, boolean mipmap) {
        if (this.field_56974 == null) {
            throw new IllegalStateException("Texture does not exist, can't get change its filter before something initializes it");
        }

        this.field_56974.setFilter(bilinear ? FilteredTexture.LINEAR : FilteredTexture.NEAREST, mipmap);
    }

    public int getGlId() {
        if (this.field_56974 == null) {
            throw new IllegalStateException("Texture does not exist, can't get its ID before something initializes it");
        } else {
            return this.field_56974.getGlId();
        }
    }

    public void clearGlId() {
        if (this.field_56974 != null) {
            this.field_56974.close();
            this.field_56974 = null;
        }
    }

    public void bindTexture() {
        if (this.field_56974 == null) {
            throw new IllegalStateException("Texture does not exist, can't bind it before something initializes it");
        }

        this.field_56974.bindTexture();
    }

    @Override
    public void close() {
    }

    public DrawableTexture get() {
        if (this.field_56974 == null) {
            throw new IllegalStateException("Texture does not exist, can't get it before something initializes it");
        } else {
            return this.field_56974;
        }
    }
}

