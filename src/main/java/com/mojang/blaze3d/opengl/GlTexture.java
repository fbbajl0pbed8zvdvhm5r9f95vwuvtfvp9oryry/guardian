package com.mojang.blaze3d.opengl;

import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.TextureFormat;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.jspecify.annotations.Nullable;

@Environment(EnvType.CLIENT)
public class GlTexture extends GpuTexture {
    protected final int id;
    private final Int2IntMap fboCache = new Int2IntOpenHashMap();
    protected boolean closed;
    private int views;

    protected GlTexture(
        @GpuTexture.Usage final int usage,
        final String label,
        final TextureFormat format,
        final int width,
        final int height,
        final int depthOrLayers,
        final int mipLevels,
        final int id
    ) {
        super(usage, label, format, width, height, depthOrLayers, mipLevels);
        this.id = id;
    }

    @Override
    public void close() {
        if (!this.closed) {
            this.closed = true;
            if (this.views == 0) {
                this.destroyImmediately();
            }
        }
    }

    private void destroyImmediately() {
        GlStateManager._deleteTexture(this.id);

        for (int fbo : this.fboCache.values()) {
            GlStateManager._glDeleteFramebuffers(fbo);
        }
    }

    @Override
    public boolean isClosed() {
        return this.closed;
    }

    public int getFbo(final DirectStateAccess dsa, final @Nullable GpuTexture depth) {
        int depthid = depth == null ? 0 : ((GlTexture)depth).id;
        return this.fboCache.computeIfAbsent(depthid, ignored -> {
            int fbo = dsa.createFrameBufferObject();
            dsa.bindFrameBufferTextures(fbo, this.id, depthid, 0, 0);
            return fbo;
        });
    }

    public int glId() {
        return this.id;
    }

    public void addViews() {
        this.views++;
    }

    public void removeViews() {
        this.views--;
        if (this.closed && this.views == 0) {
            this.destroyImmediately();
        }
    }
}

