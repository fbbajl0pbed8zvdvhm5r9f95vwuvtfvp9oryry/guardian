package net.minecraft.client.gl;

import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import java.nio.ByteBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.texture.TextureUtil;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class Framebuffer {
    public int textureWidth;
    public int textureHeight;
    public int viewportWidth;
    public int viewportHeight;
    public boolean useDepthAttachment;
    public int fbo;
    public int colorAttachment;
    public int depthAttachment;
    public float[] clearColor;
    public int texFilter;

    public Framebuffer(int var1, int var2, boolean var3) {
        this.useDepthAttachment = var3;
        this.fbo = -1;
        this.colorAttachment = -1;
        this.depthAttachment = -1;
        this.clearColor = new float[4];
        this.clearColor[0] = 1.0F;
        this.clearColor[1] = 1.0F;
        this.clearColor[2] = 1.0F;
        this.clearColor[3] = 0.0F;
        this.resize(var1, var2);
    }

    public void resize(int var1, int var2) {
        if (!GLX.supportsFbo()) {
            this.viewportWidth = var1;
            this.viewportHeight = var2;
        } else {
            GlStateManager.enableDepthTest();
            if (this.fbo >= 0) {
                this.delete();
            }

            this.attachTexture(var1, var2);
            this.checkFramebufferStatus();
            GLX.advancedBindFramebuffer(GLX.framebuffer, 0);
        }
    }

    public void delete() {
        if (GLX.supportsFbo()) {
            this.endRead();
            this.unbind();
            if (this.depthAttachment > -1) {
                GLX.advancedDeleteRenderBuffers(this.depthAttachment);
                this.depthAttachment = -1;
            }

            if (this.colorAttachment > -1) {
                TextureUtil.deleteTexture(this.colorAttachment);
                this.colorAttachment = -1;
            }

            if (this.fbo > -1) {
                GLX.advancedBindFramebuffer(GLX.framebuffer, 0);
                GLX.advancedDeleteFrameBuffers(this.fbo);
                this.fbo = -1;
            }
        }
    }

    public void attachTexture(int var1, int var2) {
        this.viewportWidth = var1;
        this.viewportHeight = var2;
        this.textureWidth = var1;
        this.textureHeight = var2;
        if (!GLX.supportsFbo()) {
            this.clear();
        } else {
            this.fbo = GLX.advancedGenFrameBuffers();
            this.colorAttachment = TextureUtil.getTexLevelParameter();
            if (this.useDepthAttachment) {
                this.depthAttachment = GLX.advancedGenRenderBuffers();
            }

            this.setTexFilter(9728);
            GlStateManager.bindTexture(this.colorAttachment);
            GL11.glTexImage2D(3553, 0, 32856, this.textureWidth, this.textureHeight, 0, 6408, 5121, (ByteBuffer)null);
            GLX.advancedBindFramebuffer(GLX.framebuffer, this.fbo);
            GLX.advancedFrameBufferTexture2D(GLX.framebuffer, GLX.colorAttachment, 3553, this.colorAttachment, 0);
            if (this.useDepthAttachment) {
                GLX.advancedBindRenderBuffer(GLX.renderbuffer, this.depthAttachment);
                GLX.advancedRenderBufferStorage(GLX.renderbuffer, 33190, this.textureWidth, this.textureHeight);
                GLX.advancedFramebufferRenderbuffer(GLX.framebuffer, GLX.depthAttachment, GLX.renderbuffer, this.depthAttachment);
            }

            this.clear();
            this.endRead();
        }
    }

    public void setTexFilter(int var1) {
        if (GLX.supportsFbo()) {
            this.texFilter = var1;
            GlStateManager.bindTexture(this.colorAttachment);
            GL11.glTexParameterf(3553, 10241, var1);
            GL11.glTexParameterf(3553, 10240, var1);
            GL11.glTexParameterf(3553, 10242, 10496.0F);
            GL11.glTexParameterf(3553, 10243, 10496.0F);
            GlStateManager.bindTexture(0);
        }
    }

    public void checkFramebufferStatus() {
        int var1 = GLX.advancedCheckFrameBufferStatus(GLX.framebuffer);
        if (var1 != GLX.completeFramebuffer) {
            if (var1 == GLX.incompleteFramebufferAttachment) {
                throw new RuntimeException("GL_FRAMEBUFFER_INCOMPLETE_ATTACHMENT");
            } else if (var1 == GLX.incompleteFramebufferAttachmentMiss) {
                throw new RuntimeException("GL_FRAMEBUFFER_INCOMPLETE_MISSING_ATTACHMENT");
            } else if (var1 == GLX.incompleteFramebufferAttachmentDraw) {
                throw new RuntimeException("GL_FRAMEBUFFER_INCOMPLETE_DRAW_BUFFER");
            } else if (var1 == GLX.incompleteFramebufferAttachmentRead) {
                throw new RuntimeException("GL_FRAMEBUFFER_INCOMPLETE_READ_BUFFER");
            } else {
                throw new RuntimeException("glCheckFramebufferStatus returned unknown status:" + var1);
            }
        }
    }

    public void beginRead() {
        if (GLX.supportsFbo()) {
            GlStateManager.bindTexture(this.colorAttachment);
        }
    }

    public void endRead() {
        if (GLX.supportsFbo()) {
            GlStateManager.bindTexture(0);
        }
    }

    public void bind(boolean var1) {
        if (GLX.supportsFbo()) {
            GLX.advancedBindFramebuffer(GLX.framebuffer, this.fbo);
            if (var1) {
                GlStateManager.viewport(0, 0, this.viewportWidth, this.viewportHeight);
            }
        }
    }

    public void unbind() {
        if (GLX.supportsFbo()) {
            GLX.advancedBindFramebuffer(GLX.framebuffer, 0);
        }
    }

    public void setClearColor(float var1, float var2, float var3, float var4) {
        this.clearColor[0] = var1;
        this.clearColor[1] = var2;
        this.clearColor[2] = var3;
        this.clearColor[3] = var4;
    }

    public void draw(int var1, int var2) {
        this.drawInternal(var1, var2, true);
    }

    public void drawInternal(int var1, int var2, boolean var3) {
        if (GLX.supportsFbo()) {
            GlStateManager.colorMask(true, true, true, false);
            GlStateManager.disableDepthTest();
            GlStateManager.depthMask(false);
            GlStateManager.matrixMode(5889);
            GlStateManager.loadIdentity();
            GlStateManager.ortho(0.0, var1, var2, 0.0, 1000.0, 3000.0);
            GlStateManager.matrixMode(5888);
            GlStateManager.loadIdentity();
            GlStateManager.translate(0.0F, 0.0F, -2000.0F);
            GlStateManager.viewport(0, 0, var1, var2);
            GlStateManager.enableTexture();
            GlStateManager.disableLighting();
            GlStateManager.disableAlphaTest();
            if (var3) {
                GlStateManager.disableBlend();
                GlStateManager.enableColorMaterial();
            }

            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            this.beginRead();
            float var4 = var1;
            float var5 = var2;
            float var6 = (float)this.viewportWidth / this.textureWidth;
            float var7 = (float)this.viewportHeight / this.textureHeight;
            Tessellator var8 = Tessellator.getInstance();
            BufferBuilder var9 = var8.getBuffer();
            var9.method_21806();
            var9.method_21807(-1);
            var9.method_9728(0.0, var5, 0.0, 0.0, 0.0);
            var9.method_9728(var4, var5, 0.0, var6, 0.0);
            var9.method_9728(var4, 0.0, 0.0, var6, var7);
            var9.method_9728(0.0, 0.0, 0.0, 0.0, var7);
            var8.method_9927();
            this.endRead();
            GlStateManager.depthMask(true);
            GlStateManager.colorMask(true, true, true, true);
        }
    }

    public void clear() {
        this.bind(true);
        GlStateManager.clearColor(this.clearColor[0], this.clearColor[1], this.clearColor[2], this.clearColor[3]);
        short var1 = 16384;
        if (this.useDepthAttachment) {
            GlStateManager.clearDepth(1.0);
            var1 |= 256;
        }

        GlStateManager.clear(var1);
        this.unbind();
    }
}

