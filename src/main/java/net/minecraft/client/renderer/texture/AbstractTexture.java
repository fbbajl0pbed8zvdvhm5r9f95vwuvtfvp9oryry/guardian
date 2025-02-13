package net.minecraft.client.renderer.texture;

import com.mojang.blaze3d.textures.AddressMode;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.TriState;

@Environment(EnvType.CLIENT)
public abstract class AbstractTexture implements AutoCloseable {
    @Nullable
    protected GpuTexture texture;
    protected boolean defaultBlur;

    public void setClamp(boolean bl) {
        if (this.texture == null) {
            throw new IllegalStateException("Texture does not exist, can't change its clamp before something initializes it");
        }

        this.texture.setAddressMode(bl ? AddressMode.CLAMP_TO_EDGE : AddressMode.REPEAT);
    }

    public void setFilter(TriState triState, boolean bl) {
        this.setFilter(triState.toBoolean(this.defaultBlur), bl);
    }

    public void setFilter(boolean bl, boolean bl2) {
        if (this.texture == null) {
            throw new IllegalStateException("Texture does not exist, can't get change its filter before something initializes it");
        }

        this.texture.setTextureFilter(bl ? FilterMode.LINEAR : FilterMode.NEAREST, bl2);
    }

    public int getId() {
        if (this.texture == null) {
            throw new IllegalStateException("Texture does not exist, can't get its ID before something initializes it");
        } else {
            return this.texture.glId();
        }
    }

    public void releaseId() {
        if (this.texture != null) {
            this.texture.close();
            this.texture = null;
        }
    }

    public void bind() {
        if (this.texture == null) {
            throw new IllegalStateException("Texture does not exist, can't bind it before something initializes it");
        }

        this.texture.bind();
    }

    @Override
    public void close() {
    }

    public GpuTexture getTexture() {
        if (this.texture == null) {
            throw new IllegalStateException("Texture does not exist, can't get it before something initializes it");
        } else {
            return this.texture;
        }
    }
}

