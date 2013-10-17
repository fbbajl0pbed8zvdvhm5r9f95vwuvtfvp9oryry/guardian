package net.minecraft.client.render.pipeline;

import java.nio.ByteBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.texture.TextureUtil;
import net.minecraft.client.render.vertex.Tesselator;
import org.lwjgl.opengl.EXTFramebufferObject;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class RenderTarget {
    public int width;
    public int height;
    public int viewWidth;
    public int viewHeight;
    public boolean useDepth;
    public int frameBufferId;
    public int colorTextureId;
    public int depthBufferId;
    public float[] clearChannels;
    public int filterMode;

    public RenderTarget(int var1, int var2, boolean var3) {
        this.useDepth = var3;
        this.frameBufferId = -1;
        this.colorTextureId = -1;
        this.depthBufferId = -1;
        this.clearChannels = new float[4];
        this.clearChannels[0] = 1.0F;
        this.clearChannels[1] = 1.0F;
        this.clearChannels[2] = 1.0F;
        this.clearChannels[3] = 0.0F;
        this.resize(var1, var2);
    }

    public void resize(int var1, int var2) {
        if (!GLX.useFbo()) {
            this.viewWidth = var1;
            this.viewHeight = var2;
        } else {
            GL11.glEnable(2929);
            if (this.frameBufferId >= 0) {
                this.destroyBuffers();
            }

            this.createBuffers(var1, var2);
            this.checkStatus();
            EXTFramebufferObject.glBindFramebufferEXT(36160, 0);
        }
    }

    public void destroyBuffers() {
        if (GLX.useFbo()) {
            this.unbindRead();
            this.unbindWrite();
            if (this.depthBufferId > -1) {
                EXTFramebufferObject.glDeleteRenderbuffersEXT(this.depthBufferId);
                this.depthBufferId = -1;
            }

            if (this.colorTextureId > -1) {
                TextureUtil.deleteTextures(this.colorTextureId);
                this.colorTextureId = -1;
            }

            if (this.frameBufferId > -1) {
                EXTFramebufferObject.glBindFramebufferEXT(36160, 0);
                EXTFramebufferObject.glDeleteFramebuffersEXT(this.frameBufferId);
                this.frameBufferId = -1;
            }
        }
    }

    public void createBuffers(int var1, int var2) {
        this.viewWidth = var1;
        this.viewHeight = var2;
        this.width = var1;
        this.height = var2;
        if (!GLX.useFbo()) {
            this.clear();
        } else {
            this.frameBufferId = EXTFramebufferObject.glGenFramebuffersEXT();
            this.colorTextureId = TextureUtil.genTextures();
            if (this.useDepth) {
                this.depthBufferId = EXTFramebufferObject.glGenRenderbuffersEXT();
            }

            this.setFilterMode(9729);
            GL11.glBindTexture(3553, this.colorTextureId);
            GL11.glTexImage2D(3553, 0, 32856, this.width, this.height, 0, 6408, 5121, (ByteBuffer)null);
            EXTFramebufferObject.glBindFramebufferEXT(36160, this.frameBufferId);
            EXTFramebufferObject.glFramebufferTexture2DEXT(36160, 36064, 3553, this.colorTextureId, 0);
            if (this.useDepth) {
                EXTFramebufferObject.glBindRenderbufferEXT(36161, this.depthBufferId);
                EXTFramebufferObject.glRenderbufferStorageEXT(36161, 33190, this.width, this.height);
                EXTFramebufferObject.glFramebufferRenderbufferEXT(36160, 36096, 36161, this.depthBufferId);
            }

            this.clear();
            this.unbindRead();
        }
    }

    public void setFilterMode(int var1) {
        if (GLX.useFbo()) {
            this.filterMode = var1;
            GL11.glBindTexture(3553, this.colorTextureId);
            GL11.glTexParameterf(3553, 10241, var1);
            GL11.glTexParameterf(3553, 10240, var1);
            GL11.glTexParameterf(3553, 10242, 10496.0F);
            GL11.glTexParameterf(3553, 10243, 10496.0F);
            GL11.glBindTexture(3553, 0);
        }
    }

    public void checkStatus() {
        int var1 = EXTFramebufferObject.glCheckFramebufferStatusEXT(36160);
        switch (var1) {
            case 36053:
                return;
            case 36054:
                throw new RuntimeException("GL_FRAMEBUFFER_INCOMPLETE_ATTACHMENT_EXT");
            case 36055:
                throw new RuntimeException("GL_FRAMEBUFFER_INCOMPLETE_MISSING_ATTACHMENT_EXT");
            case 36056:
            default:
                throw new RuntimeException("glCheckFramebufferStatusEXT returned unknown status:" + var1);
            case 36057:
                throw new RuntimeException("GL_FRAMEBUFFER_INCOMPLETE_DIMENSIONS_EXT");
            case 36058:
                throw new RuntimeException("GL_FRAMEBUFFER_INCOMPLETE_FORMATS_EXT");
            case 36059:
                throw new RuntimeException("GL_FRAMEBUFFER_INCOMPLETE_DRAW_BUFFER_EXT");
            case 36060:
                throw new RuntimeException("GL_FRAMEBUFFER_INCOMPLETE_READ_BUFFER_EXT");
        }
    }

    public void bindRead() {
        if (GLX.useFbo()) {
            GL11.glBindTexture(3553, this.colorTextureId);
        }
    }

    public void unbindRead() {
        if (GLX.useFbo()) {
            GL11.glBindTexture(3553, 0);
        }
    }

    public void bindWrite(boolean var1) {
        if (GLX.useFbo()) {
            EXTFramebufferObject.glBindFramebufferEXT(36160, this.frameBufferId);
            if (var1) {
                GL11.glViewport(0, 0, this.viewWidth, this.viewHeight);
            }
        }
    }

    public void unbindWrite() {
        if (GLX.useFbo()) {
            EXTFramebufferObject.glBindFramebufferEXT(36160, 0);
        }
    }

    public void setClearColor(float var1, float var2, float var3, float var4) {
        this.clearChannels[0] = var1;
        this.clearChannels[1] = var2;
        this.clearChannels[2] = var3;
        this.clearChannels[3] = var4;
    }

    public void draw(int var1, int var2) {
        if (GLX.useFbo()) {
            GL11.glColorMask(true, true, true, false);
            GL11.glDisable(2929);
            GL11.glDepthMask(false);
            GL11.glMatrixMode(5889);
            GL11.glLoadIdentity();
            GL11.glOrtho(0.0, var1, var2, 0.0, 1000.0, 3000.0);
            GL11.glMatrixMode(5888);
            GL11.glLoadIdentity();
            GL11.glTranslatef(0.0F, 0.0F, -2000.0F);
            GL11.glViewport(0, 0, var1, var2);
            GL11.glEnable(3553);
            GL11.glDisable(2896);
            GL11.glDisable(3008);
            GL11.glDisable(3042);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glEnable(2903);
            this.bindRead();
            float var3 = var1;
            float var4 = var2;
            float var5 = (float)this.viewWidth / this.width;
            float var6 = (float)this.viewHeight / this.height;
            Tesselator var7 = Tesselator.INSTANCE;
            var7.begin();
            var7.color(-1);
            var7.vertex(0.0, var4, 0.0, 0.0, 0.0);
            var7.vertex(var3, var4, 0.0, var5, 0.0);
            var7.vertex(var3, 0.0, 0.0, var5, var6);
            var7.vertex(0.0, 0.0, 0.0, 0.0, var6);
            var7.end();
            this.unbindRead();
            GL11.glDepthMask(true);
            GL11.glColorMask(true, true, true, true);
        }
    }

    public void clear() {
        this.bindWrite(true);
        GL11.glClearColor(this.clearChannels[0], this.clearChannels[1], this.clearChannels[2], this.clearChannels[3]);
        short var1 = 16384;
        if (this.useDepth) {
            GL11.glClearDepth(1.0);
            var1 |= 256;
        }

        GL11.glClear(var1);
        this.unbindWrite();
    }
}

