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

    protected GlTextureView(final GlTexture texture, final int baseMipLevel, final int mipLevels) {
        super(texture, baseMipLevel, mipLevels);
        texture.addViews();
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

            for (int fbo : this.fboCache.values()) {
                GlStateManager._glDeleteFramebuffers(fbo);
            }
        }
    }

    public int getFbo(final DirectStateAccess dsa, final @Nullable GpuTexture depth) {
        int depthid = depth == null ? 0 : ((GlTexture)depth).id;
        return this.fboCache.computeIfAbsent(depthid, ignored -> {
            int fbo = dsa.createFrameBufferObject();
            dsa.bindFrameBufferTextures(fbo, this.texture().id, depthid, this.baseMipLevel(), 0);
            return fbo;
        });
    }

    public GlTexture texture() {
        return (GlTexture)super.texture();
    }
}

