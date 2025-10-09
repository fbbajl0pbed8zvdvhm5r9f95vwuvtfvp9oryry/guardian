package net.minecraft.client.texture;

import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.TextureFormat;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.BufferManager;

@Environment(EnvType.CLIENT)
public class GlTexture extends GpuTexture {
    protected final int glId;
    private final Int2IntMap depthTexToFramebufferIdCache = new Int2IntOpenHashMap();
    protected boolean closed;
    private int refCount;

    protected GlTexture(
        @GpuTexture.class_12115 int usage, String label, TextureFormat format, int width, int height, int depthOrLayers, int mipLevels, int glId
    ) {
        super(usage, label, format, width, height, depthOrLayers, mipLevels);
        this.glId = glId;
    }

    @Override
    public void close() {
        if (!this.closed) {
            this.closed = true;
            if (this.refCount == 0) {
                this.free();
            }
        }
    }

    private void free() {
        GlStateManager._deleteTexture(this.glId);

        for (int i : this.depthTexToFramebufferIdCache.values()) {
            GlStateManager._glDeleteFramebuffers(i);
        }
    }

    @Override
    public boolean isClosed() {
        return this.closed;
    }

    public int getOrCreateFramebuffer(BufferManager manager, @Nullable GpuTexture depthTexture) {
        int i = depthTexture == null ? 0 : ((GlTexture)depthTexture).glId;
        return this.depthTexToFramebufferIdCache.computeIfAbsent(i, unused -> {
            int j = manager.createFramebuffer();
            manager.setupFramebuffer(j, this.glId, i, 0, 0);
            return j;
        });
    }

    public int getGlId() {
        return this.glId;
    }

    public void incrementRefCount() {
        this.refCount++;
    }

    public void decrementRefCount() {
        this.refCount--;
        if (this.closed && this.refCount == 0) {
            this.free();
        }
    }
}

