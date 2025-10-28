package com.mojang.blaze3d.opengl;

import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.jspecify.annotations.Nullable;

@Environment(EnvType.CLIENT)
public class GlTextureView extends GpuTextureView {
    private boolean closed;
    private final Int2IntMap fboCache = new Int2IntOpenHashMap();

    protected GlTextureView(GlTexture glTexture, int i, int j) {
        super(glTexture, i, j);
        glTexture.addViews();
    }

    @Override
    public boolean isClosed() {
        return this.closed;
    }

    @Override
    public void close() {
        if (!this.closed) {
            this.closed = true;
            this.texture().removeViews();

            for (int i : this.fboCache.values()) {
                GlStateManager._glDeleteFramebuffers(i);
            }
        }
    }

    public int getFbo(DirectStateAccess directStateAccess, @Nullable GpuTexture gpuTexture) {
        int i = gpuTexture == null ? 0 : ((GlTexture)gpuTexture).id;
        return this.fboCache.computeIfAbsent(i, j -> {
            int k = directStateAccess.createFrameBufferObject();
            directStateAccess.bindFrameBufferTextures(k, this.texture().id, i, this.baseMipLevel(), 0);
            return k;
        });
    }

    public GlTexture texture() {
        return (GlTexture)super.texture();
    }
}

