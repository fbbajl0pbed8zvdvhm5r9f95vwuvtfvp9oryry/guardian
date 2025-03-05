package net.minecraft.client.texture;

import com.mojang.blaze3d.platform.GlConst;
import com.mojang.blaze3d.platform.GlStateManager;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.FramebufferManager;

@Environment(EnvType.CLIENT)
public class GlTexture extends DrawableTexture {
    protected final int glId;
    private final Int2IntMap depthTexToFramebufferIdCache = new Int2IntOpenHashMap();
    protected boolean closed;
    protected boolean needsReinit = true;

    protected GlTexture(String name, TextureType type, int width, int height, int mipLevels, int glId) {
        super(name, type, width, height, mipLevels);
        this.glId = glId;
    }

    @Override
    public void close() {
        if (!this.closed) {
            this.closed = true;
            GlStateManager._deleteTexture(this.glId);

            for (int i : this.depthTexToFramebufferIdCache.values()) {
                GlStateManager._glDeleteFramebuffers(i);
            }
        }
    }

    /**
     * Gets or creates a framebuffer, which has {@code this} texture as color attachment, and {@code depthTexture} as depth attachment (or texture '0' if null).
     * The framebuffers created by this method are closed automatically when {@link #close()} is called.
     */
    public int getOrCreateFramebuffer(FramebufferManager fbManager, @Nullable DrawableTexture depthTexture) {
        int i = depthTexture == null ? 0 : ((GlTexture)depthTexture).glId;
        return this.depthTexToFramebufferIdCache.computeIfAbsent(i, unused -> {
            int j = fbManager.createFramebuffer();
            fbManager.setupFramebuffer(j, this.glId, i, 0, false);
            return j;
        });
    }

    public void checkDirty() {
        if (this.needsReinit) {
            GlStateManager._texParameter(GlConst.GL_TEXTURE_2D, GlConst.GL_TEXTURE_WRAP_S, GlConst.toGl(this.clampedU));
            GlStateManager._texParameter(GlConst.GL_TEXTURE_2D, GlConst.GL_TEXTURE_WRAP_T, GlConst.toGl(this.clampedV));
            switch (this.nearFilter) {
                case NEAREST:
                    GlStateManager._texParameter(
                        GlConst.GL_TEXTURE_2D, GlConst.GL_TEXTURE_MIN_FILTER, this.hasMipmap ? GlConst.GL_NEAREST_MIPMAP_LINEAR : GlConst.GL_NEAREST
                    );
                    break;
                case LINEAR:
                    GlStateManager._texParameter(
                        GlConst.GL_TEXTURE_2D, GlConst.GL_TEXTURE_MIN_FILTER, this.hasMipmap ? GlConst.GL_LINEAR_MIPMAP_LINEAR : GlConst.GL_LINEAR
                    );
            }

            switch (this.farFilter) {
                case NEAREST:
                    GlStateManager._texParameter(GlConst.GL_TEXTURE_2D, GlConst.GL_TEXTURE_MAG_FILTER, GlConst.GL_NEAREST);
                    break;
                case LINEAR:
                    GlStateManager._texParameter(GlConst.GL_TEXTURE_2D, GlConst.GL_TEXTURE_MAG_FILTER, GlConst.GL_LINEAR);
            }

            this.needsReinit = false;
        }
    }

    public int getGlId() {
        return this.glId;
    }

    @Override
    public void setClamp(TextureClampMode u, TextureClampMode v) {
        super.setClamp(u, v);
        this.needsReinit = true;
    }

    @Override
    public void setFilter(FilteredTexture near, FilteredTexture far, boolean hasMipMap) {
        super.setFilter(near, far, hasMipMap);
        this.needsReinit = true;
    }
}

