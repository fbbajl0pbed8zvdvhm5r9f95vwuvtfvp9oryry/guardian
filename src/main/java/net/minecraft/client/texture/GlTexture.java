package net.minecraft.client.texture;

import com.mojang.blaze3d.opengl.GlConst;
import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.textures.AddressMode;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.TextureFormat;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.FramebufferManager;

@Environment(EnvType.CLIENT)
public class GlTexture extends GpuTexture {
    protected final int glId;
    private final Int2IntMap depthTexToFramebufferIdCache = new Int2IntOpenHashMap();
    protected boolean closed;
    protected boolean needsReinit = true;

    protected GlTexture(String string, TextureFormat textureFormat, int i, int j, int k, int l) {
        super(string, textureFormat, i, j, k);
        this.glId = l;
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

    @Override
    public boolean isClosed() {
        return this.closed;
    }

    public int method_68426(FramebufferManager framebufferManager, @Nullable GpuTexture gpuTexture) {
        int i = gpuTexture == null ? 0 : ((GlTexture)gpuTexture).glId;
        return this.depthTexToFramebufferIdCache.computeIfAbsent(i, unused -> {
            int j = framebufferManager.createFramebuffer();
            framebufferManager.setupFramebuffer(j, this.glId, i, 0, 0);
            return j;
        });
    }

    public void checkDirty() {
        if (this.needsReinit) {
            GlStateManager._texParameter(3553, 10242, GlConst.toGl(this.addressModeU));
            GlStateManager._texParameter(3553, 10243, GlConst.toGl(this.addressModeV));
            switch (this.minFilter) {
                case NEAREST:
                    GlStateManager._texParameter(3553, 10241, this.useMipmaps ? 9986 : 9728);
                    break;
                case LINEAR:
                    GlStateManager._texParameter(3553, 10241, this.useMipmaps ? 9987 : 9729);
            }

            switch (this.magFilter) {
                case NEAREST:
                    GlStateManager._texParameter(3553, 10240, 9728);
                    break;
                case LINEAR:
                    GlStateManager._texParameter(3553, 10240, 9729);
            }

            this.needsReinit = false;
        }
    }

    public int getGlId() {
        return this.glId;
    }

    @Override
    public void setAddressMode(AddressMode addressMode, AddressMode addressMode2) {
        super.setAddressMode(addressMode, addressMode2);
        this.needsReinit = true;
    }

    @Override
    public void setTextureFilter(FilterMode filterMode, FilterMode filterMode2, boolean bl) {
        super.setTextureFilter(filterMode, filterMode2, bl);
        this.needsReinit = true;
    }
}

