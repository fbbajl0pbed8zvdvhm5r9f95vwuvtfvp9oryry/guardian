package net.minecraft.client.gl;

import com.mojang.blaze3d.platform.GlConst;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.texture.ClampedTexture;
import net.minecraft.client.texture.DrawableTexture;
import net.minecraft.client.texture.FilteredTexture;
import net.minecraft.client.texture.TextureType;
import net.minecraft.util.Util;

@Environment(EnvType.CLIENT)
public abstract class Framebuffer {
    private static int index = 0;
    private static final int red = 0;
    private static final int green = 1;
    private static final int blue = 2;
    private static final int alpha = 3;
    public int textureWidth;
    public int textureHeight;
    public int viewportWidth;
    public int viewportHeight;
    protected final String name;
    public final boolean useDepthAttachment;
    public int fbo;
    @Nullable
    protected DrawableTexture colorAttachment;
    @Nullable
    protected DrawableTexture textureAttachment;
    private final float[] clearColor = Util.make(() -> new float[]{1.0F, 1.0F, 1.0F, 0.0F});
    public FilteredTexture texFilter;

    public Framebuffer(@Nullable String name, boolean useDepthAttachment) {
        this.name = name == null ? "FBO " + index++ : name;
        this.useDepthAttachment = useDepthAttachment;
        this.fbo = -1;
    }

    public void resize(int width, int height) {
        RenderSystem.assertOnRenderThread();
        GlStateManager._enableDepthTest();
        if (this.fbo >= 0) {
            this.delete();
        }

        this.initFbo(width, height);
        GlStateManager._glBindFramebuffer(GlConst.GL_FRAMEBUFFER, 0);
    }

    public void delete() {
        RenderSystem.assertOnRenderThread();
        this.endRead();
        this.endWrite();
        if (this.textureAttachment != null) {
            this.textureAttachment.close();
            this.textureAttachment = null;
        }

        if (this.colorAttachment != null) {
            this.colorAttachment.close();
            this.colorAttachment = null;
        }

        if (this.fbo > -1) {
            GlStateManager._glBindFramebuffer(GlConst.GL_FRAMEBUFFER, 0);
            GlStateManager._glDeleteFramebuffers(this.fbo);
            this.fbo = -1;
        }
    }

    public void copyDepthFrom(Framebuffer framebuffer) {
        RenderSystem.assertOnRenderThread();
        GlStateManager._glBindFramebuffer(GlConst.GL_READ_FRAMEBUFFER, framebuffer.fbo);
        GlStateManager._glBindFramebuffer(GlConst.GL_DRAW_FRAMEBUFFER, this.fbo);
        GlStateManager._glBlitFrameBuffer(
            0, 0, framebuffer.textureWidth, framebuffer.textureHeight, 0, 0, this.textureWidth, this.textureHeight, 256, GlConst.GL_NEAREST
        );
        GlStateManager._glBindFramebuffer(GlConst.GL_FRAMEBUFFER, 0);
    }

    public void initFbo(int width, int height) {
        RenderSystem.assertOnRenderThread();
        int i = RenderSystem.maxSupportedTextureSize();
        if (width > 0 && width <= i && height > 0 && height <= i) {
            this.viewportWidth = width;
            this.viewportHeight = height;
            this.textureWidth = width;
            this.textureHeight = height;
            this.fbo = GlStateManager.glGenFramebuffers();
            if (this.useDepthAttachment) {
                this.textureAttachment = new DrawableTexture(() -> this.name + " / Depth", TextureType.DEPTH32, width, height, 1);
                this.textureAttachment.setFilter(FilteredTexture.NEAREST, false);
                this.textureAttachment.setClamp(ClampedTexture.CLAMP_TO_EDGE);
            }

            this.colorAttachment = new DrawableTexture(() -> this.name + " / Color", TextureType.RGBA8, width, height, 1);
            this.colorAttachment.setClamp(ClampedTexture.CLAMP_TO_EDGE);
            this.setTexFilter(FilteredTexture.NEAREST, true);
            GlStateManager._glBindFramebuffer(GlConst.GL_FRAMEBUFFER, this.fbo);
            GlStateManager._glFramebufferTexture2D(
                GlConst.GL_FRAMEBUFFER, GlConst.GL_COLOR_ATTACHMENT0, GlConst.GL_TEXTURE_2D, this.colorAttachment.getGlId(), 0
            );
            if (this.useDepthAttachment) {
                GlStateManager._glFramebufferTexture2D(
                    GlConst.GL_FRAMEBUFFER, GlConst.GL_DEPTH_ATTACHMENT, GlConst.GL_TEXTURE_2D, this.textureAttachment.getGlId(), 0
                );
            }

            this.checkFramebufferStatus();
            this.clear();
            this.endRead();
        } else {
            throw new IllegalArgumentException("Window " + width + "x" + height + " size out of bounds (max. size: " + i + ")");
        }
    }

    public void setTexFilter(FilteredTexture filter) {
        this.setTexFilter(filter, false);
    }

    private void setTexFilter(FilteredTexture filter, boolean force) {
        if (this.colorAttachment == null) {
            throw new IllegalStateException("Can't change filter mode, color texture doesn't exist yet");
        }

        if (force || filter != this.texFilter) {
            this.texFilter = filter;
            this.colorAttachment.setFilter(filter, false);
        }
    }

    public void checkFramebufferStatus() {
        RenderSystem.assertOnRenderThread();
        int i = GlStateManager.glCheckFramebufferStatus(GlConst.GL_FRAMEBUFFER);
        if (i != GlConst.GL_FRAMEBUFFER_COMPLETE) {
            if (i == GlConst.GL_FRAMEBUFFER_INCOMPLETE_ATTACHMENT) {
                throw new RuntimeException("GL_FRAMEBUFFER_INCOMPLETE_ATTACHMENT");
            } else if (i == GlConst.GL_FRAMEBUFFER_INCOMPLETE_MISSING_ATTACHMENT) {
                throw new RuntimeException("GL_FRAMEBUFFER_INCOMPLETE_MISSING_ATTACHMENT");
            } else if (i == GlConst.GL_FRAMEBUFFER_INCOMPLETE_DRAW_BUFFER) {
                throw new RuntimeException("GL_FRAMEBUFFER_INCOMPLETE_DRAW_BUFFER");
            } else if (i == GlConst.GL_FRAMEBUFFER_INCOMPLETE_READ_BUFFER) {
                throw new RuntimeException("GL_FRAMEBUFFER_INCOMPLETE_READ_BUFFER");
            } else if (i == GlConst.GL_FRAMEBUFFER_UNSUPPORTED) {
                throw new RuntimeException("GL_FRAMEBUFFER_UNSUPPORTED");
            } else if (i == GlConst.GL_OUT_OF_MEMORY) {
                throw new RuntimeException("GL_OUT_OF_MEMORY");
            } else {
                throw new RuntimeException("glCheckFramebufferStatus returned unknown status:" + i);
            }
        }
    }

    public void endRead() {
        RenderSystem.assertOnRenderThread();
        GlStateManager._bindTexture(0);
    }

    public void beginWrite(boolean setViewport) {
        RenderSystem.assertOnRenderThread();
        GlStateManager._glBindFramebuffer(GlConst.GL_FRAMEBUFFER, this.fbo);
        if (setViewport) {
            GlStateManager._viewport(0, 0, this.viewportWidth, this.viewportHeight);
        }
    }

    public void endWrite() {
        RenderSystem.assertOnRenderThread();
        GlStateManager._glBindFramebuffer(GlConst.GL_FRAMEBUFFER, 0);
    }

    public void setClearColor(float r, float g, float b, float a) {
        this.clearColor[0] = r;
        this.clearColor[1] = g;
        this.clearColor[2] = b;
        this.clearColor[3] = a;
    }

    public void draw(int width, int height) {
        GlStateManager._glBindFramebuffer(GlConst.GL_READ_FRAMEBUFFER, this.fbo);
        GlStateManager._glBlitFrameBuffer(0, 0, this.textureWidth, this.textureHeight, 0, 0, width, height, 16384, GlConst.GL_NEAREST);
        GlStateManager._glBindFramebuffer(GlConst.GL_READ_FRAMEBUFFER, 0);
    }

    public void drawInternal() {
        RenderSystem.assertOnRenderThread();
        RenderSystem.getQuadVertices()
            .draw(RenderLayer.getEntityOutlines(), shaderProgram -> shaderProgram.addSamplerTexture("InSampler", this.colorAttachment));
    }

    public void clear() {
        this.clear(this.clearColor[0], this.clearColor[1], this.clearColor[2], this.clearColor[3]);
    }

    public void clear(float red, float green, float blue, float alpha) {
        RenderSystem.assertOnRenderThread();
        this.beginWrite(true);
        GlStateManager._clearColor(red, green, blue, alpha);
        int i = 16384;
        if (this.useDepthAttachment) {
            GlStateManager._clearDepth(1.0);
            i |= 256;
        }

        GlStateManager._clear(i);
        this.endWrite();
    }

    @Nullable
    public DrawableTexture getColorAttachment() {
        return this.colorAttachment;
    }

    @Nullable
    public DrawableTexture getDepthAttachment() {
        return this.textureAttachment;
    }
}

