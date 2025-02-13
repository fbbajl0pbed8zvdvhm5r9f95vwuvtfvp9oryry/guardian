package com.mojang.blaze3d.pipeline;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.AddressMode;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.TextureFormat;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.client.renderer.RenderType;

@Environment(EnvType.CLIENT)
public abstract class RenderTarget {
    private static int UNNAMED_RENDER_TARGETS = 0;
    private static final int RED_CHANNEL = 0;
    private static final int GREEN_CHANNEL = 1;
    private static final int BLUE_CHANNEL = 2;
    private static final int ALPHA_CHANNEL = 3;
    public int width;
    public int height;
    public int viewWidth;
    public int viewHeight;
    protected final String label;
    public final boolean useDepth;
    public int frameBufferId;
    @Nullable
    protected GpuTexture colorTexture;
    @Nullable
    protected GpuTexture depthTexture;
    private final float[] clearChannels = Util.make(() -> new float[]{1.0F, 1.0F, 1.0F, 0.0F});
    public FilterMode filterMode;

    public RenderTarget(@Nullable String string, boolean bl) {
        this.label = string == null ? "FBO " + UNNAMED_RENDER_TARGETS++ : string;
        this.useDepth = bl;
        this.frameBufferId = -1;
    }

    public void resize(int i, int j) {
        RenderSystem.assertOnRenderThread();
        GlStateManager._enableDepthTest();
        if (this.frameBufferId >= 0) {
            this.destroyBuffers();
        }

        this.createBuffers(i, j);
        GlStateManager._glBindFramebuffer(36160, 0);
    }

    public void destroyBuffers() {
        RenderSystem.assertOnRenderThread();
        this.unbindRead();
        this.unbindWrite();
        if (this.depthTexture != null) {
            this.depthTexture.close();
            this.depthTexture = null;
        }

        if (this.colorTexture != null) {
            this.colorTexture.close();
            this.colorTexture = null;
        }

        if (this.frameBufferId > -1) {
            GlStateManager._glBindFramebuffer(36160, 0);
            GlStateManager._glDeleteFramebuffers(this.frameBufferId);
            this.frameBufferId = -1;
        }
    }

    public void copyDepthFrom(RenderTarget renderTarget) {
        RenderSystem.assertOnRenderThread();
        GlStateManager._glBindFramebuffer(36008, renderTarget.frameBufferId);
        GlStateManager._glBindFramebuffer(36009, this.frameBufferId);
        GlStateManager._glBlitFrameBuffer(0, 0, renderTarget.width, renderTarget.height, 0, 0, this.width, this.height, 256, 9728);
        GlStateManager._glBindFramebuffer(36160, 0);
    }

    public void createBuffers(int i, int j) {
        RenderSystem.assertOnRenderThread();
        int k = RenderSystem.maxSupportedTextureSize();
        if (i > 0 && i <= k && j > 0 && j <= k) {
            this.viewWidth = i;
            this.viewHeight = j;
            this.width = i;
            this.height = j;
            this.frameBufferId = GlStateManager.glGenFramebuffers();
            if (this.useDepth) {
                this.depthTexture = new GpuTexture(() -> this.label + " / Depth", TextureFormat.DEPTH32, i, j, 1);
                this.depthTexture.setTextureFilter(FilterMode.NEAREST, false);
                this.depthTexture.setAddressMode(AddressMode.CLAMP_TO_EDGE);
            }

            this.colorTexture = new GpuTexture(() -> this.label + " / Color", TextureFormat.RGBA8, i, j, 1);
            this.colorTexture.setAddressMode(AddressMode.CLAMP_TO_EDGE);
            this.setFilterMode(FilterMode.NEAREST, true);
            GlStateManager._glBindFramebuffer(36160, this.frameBufferId);
            GlStateManager._glFramebufferTexture2D(36160, 36064, 3553, this.colorTexture.glId(), 0);
            if (this.useDepth) {
                GlStateManager._glFramebufferTexture2D(36160, 36096, 3553, this.depthTexture.glId(), 0);
            }

            this.checkStatus();
            this.clear();
            this.unbindRead();
        } else {
            throw new IllegalArgumentException("Window " + i + "x" + j + " size out of bounds (max. size: " + k + ")");
        }
    }

    public void setFilterMode(FilterMode filterMode) {
        this.setFilterMode(filterMode, false);
    }

    private void setFilterMode(FilterMode filterMode, boolean bl) {
        if (this.colorTexture == null) {
            throw new IllegalStateException("Can't change filter mode, color texture doesn't exist yet");
        }

        if (bl || filterMode != this.filterMode) {
            this.filterMode = filterMode;
            this.colorTexture.setTextureFilter(filterMode, false);
        }
    }

    public void checkStatus() {
        RenderSystem.assertOnRenderThread();
        int i = GlStateManager.glCheckFramebufferStatus(36160);
        if (i != 36053) {
            if (i == 36054) {
                throw new RuntimeException("GL_FRAMEBUFFER_INCOMPLETE_ATTACHMENT");
            } else if (i == 36055) {
                throw new RuntimeException("GL_FRAMEBUFFER_INCOMPLETE_MISSING_ATTACHMENT");
            } else if (i == 36059) {
                throw new RuntimeException("GL_FRAMEBUFFER_INCOMPLETE_DRAW_BUFFER");
            } else if (i == 36060) {
                throw new RuntimeException("GL_FRAMEBUFFER_INCOMPLETE_READ_BUFFER");
            } else if (i == 36061) {
                throw new RuntimeException("GL_FRAMEBUFFER_UNSUPPORTED");
            } else if (i == 1285) {
                throw new RuntimeException("GL_OUT_OF_MEMORY");
            } else {
                throw new RuntimeException("glCheckFramebufferStatus returned unknown status:" + i);
            }
        }
    }

    public void unbindRead() {
        RenderSystem.assertOnRenderThread();
        GlStateManager._bindTexture(0);
    }

    public void bindWrite(boolean bl) {
        RenderSystem.assertOnRenderThread();
        GlStateManager._glBindFramebuffer(36160, this.frameBufferId);
        if (bl) {
            GlStateManager._viewport(0, 0, this.viewWidth, this.viewHeight);
        }
    }

    public void unbindWrite() {
        RenderSystem.assertOnRenderThread();
        GlStateManager._glBindFramebuffer(36160, 0);
    }

    public void setClearColor(float f, float g, float h, float i) {
        this.clearChannels[0] = f;
        this.clearChannels[1] = g;
        this.clearChannels[2] = h;
        this.clearChannels[3] = i;
    }

    public void blitToScreen(int i, int j) {
        GlStateManager._glBindFramebuffer(36008, this.frameBufferId);
        GlStateManager._glBlitFrameBuffer(0, 0, this.width, this.height, 0, 0, i, j, 16384, 9728);
        GlStateManager._glBindFramebuffer(36008, 0);
    }

    public void blitAndBlendToScreen() {
        RenderSystem.assertOnRenderThread();
        RenderSystem.getQuadVertices()
            .drawWithRenderType(RenderType.entityOutlineBlit(), compiledShaderProgram -> compiledShaderProgram.bindSampler("InSampler", this.colorTexture));
    }

    public void clear() {
        this.clear(this.clearChannels[0], this.clearChannels[1], this.clearChannels[2], this.clearChannels[3]);
    }

    public void clear(float f, float g, float h, float i) {
        RenderSystem.assertOnRenderThread();
        this.bindWrite(true);
        GlStateManager._clearColor(f, g, h, i);
        int j = 16384;
        if (this.useDepth) {
            GlStateManager._clearDepth(1.0);
            j |= 256;
        }

        GlStateManager._clear(j);
        this.unbindWrite();
    }

    @Nullable
    public GpuTexture getColorTexture() {
        return this.colorTexture;
    }

    @Nullable
    public GpuTexture getDepthTexture() {
        return this.depthTexture;
    }
}

