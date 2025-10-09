package net.minecraft.client.texture;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.AddressMode;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.GpuSampler;

@Environment(EnvType.CLIENT)
public abstract class AbstractTexture implements AutoCloseable {
    @Nullable
    protected GpuTexture glTexture;
    @Nullable
    protected GpuTextureView glTextureView;
    protected GpuSampler field_63613 = RenderSystem.getSamplerCache().get(AddressMode.REPEAT, AddressMode.REPEAT, FilterMode.NEAREST, FilterMode.LINEAR);

    @Override
    public void close() {
        if (this.glTexture != null) {
            this.glTexture.close();
            this.glTexture = null;
        }

        if (this.glTextureView != null) {
            this.glTextureView.close();
            this.glTextureView = null;
        }
    }

    public GpuTexture getGlTexture() {
        if (this.glTexture == null) {
            throw new IllegalStateException("Texture does not exist, can't get it before something initializes it");
        } else {
            return this.glTexture;
        }
    }

    public GpuTextureView getGlTextureView() {
        if (this.glTextureView == null) {
            throw new IllegalStateException("Texture view does not exist, can't get it before something initializes it");
        } else {
            return this.glTextureView;
        }
    }

    public GpuSampler method_75484() {
        return this.field_63613;
    }
}

