package net.minecraft.client.texture;

import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.BufferManager;
import org.jspecify.annotations.Nullable;

@Environment(EnvType.CLIENT)
public class GlTextureView extends GpuTextureView {
    private boolean closed;
    private final Int2IntMap field_64187 = new Int2IntOpenHashMap();

    protected GlTextureView(GlTexture glTexture, int baseMipLevel, int mipLevels) {
        super(glTexture, baseMipLevel, mipLevels);
        glTexture.incrementRefCount();
    }

    @Override
    public boolean isClosed() {
        return this.closed;
    }

    @Override
    public void close() {
        if (!this.closed) {
            this.closed = true;
            this.texture().decrementRefCount();

            for (int i : this.field_64187.values()) {
                GlStateManager._glDeleteFramebuffers(i);
            }
        }
    }

    public int method_76232(BufferManager bufferManager, @Nullable GpuTexture gpuTexture) {
        int i = gpuTexture == null ? 0 : ((GlTexture)gpuTexture).glId;
        return this.field_64187.computeIfAbsent(i, j -> {
            int k = bufferManager.createFramebuffer();
            bufferManager.setupFramebuffer(k, this.texture().glId, i, this.baseMipLevel(), 0);
            return k;
        });
    }

    public GlTexture texture() {
        return (GlTexture)super.texture();
    }
}

