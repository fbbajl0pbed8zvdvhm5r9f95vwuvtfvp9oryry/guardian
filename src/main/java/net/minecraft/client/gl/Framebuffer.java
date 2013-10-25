package net.minecraft.client.gl;

import com.mojang.blaze3d.platform.GLX;
import java.nio.ByteBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.texture.TextureUtil;
import org.lwjgl.opengl.EXTFramebufferObject;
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
            GL11.glEnable(2929);
            if (this.fbo >= 0) {
                this.delete();
            }

            this.attachTexture(var1, var2);
            this.checkFramebufferStatus();
            EXTFramebufferObject.glBindFramebufferEXT(36160, 0);
        }
    }

    public void delete() {
        if (GLX.supportsFbo()) {
            this.endRead();
            this.unbind();
            if (this.depthAttachment > -1) {
                EXTFramebufferObject.glDeleteRenderbuffersEXT(this.depthAttachment);
                this.depthAttachment = -1;
            }

            if (this.colorAttachment > -1) {
                TextureUtil.deleteTexture(this.colorAttachment);
                this.colorAttachment = -1;
            }

            if (this.fbo > -1) {
                EXTFramebufferObject.glBindFramebufferEXT(36160, 0);
                EXTFramebufferObject.glDeleteFramebuffersEXT(this.fbo);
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
            this.fbo = EXTFramebufferObject.glGenFramebuffersEXT();
            this.colorAttachment = TextureUtil.getTexLevelParameter();
            if (this.useDepthAttachment) {
                this.depthAttachment = EXTFramebufferObject.glGenRenderbuffersEXT();
            }

            this.setTexFilter(9729);
            GL11.glBindTexture(3553, this.colorAttachment);
            GL11.glTexImage2D(3553, 0, 32856, this.textureWidth, this.textureHeight, 0, 6408, 5121, (ByteBuffer)null);
            EXTFramebufferObject.glBindFramebufferEXT(36160, this.fbo);
            EXTFramebufferObject.glFramebufferTexture2DEXT(36160, 36064, 3553, this.colorAttachment, 0);
            if (this.useDepthAttachment) {
                EXTFramebufferObject.glBindRenderbufferEXT(36161, this.depthAttachment);
                EXTFramebufferObject.glRenderbufferStorageEXT(36161, 33190, this.textureWidth, this.textureHeight);
                EXTFramebufferObject.glFramebufferRenderbufferEXT(36160, 36096, 36161, this.depthAttachment);
            }

            this.clear();
            this.endRead();
        }
    }

    public void setTexFilter(int var1) {
        if (GLX.supportsFbo()) {
            this.texFilter = var1;
            GL11.glBindTexture(3553, this.colorAttachment);
            GL11.glTexParameterf(3553, 10241, var1);
            GL11.glTexParameterf(3553, 10240, var1);
            GL11.glTexParameterf(3553, 10242, 10496.0F);
            GL11.glTexParameterf(3553, 10243, 10496.0F);
            GL11.glBindTexture(3553, 0);
        }
    }

    public void checkFramebufferStatus() {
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

    public void beginRead() {
        if (GLX.supportsFbo()) {
            GL11.glBindTexture(3553, this.colorAttachment);
        }
    }

    public void endRead() {
        if (GLX.supportsFbo()) {
            GL11.glBindTexture(3553, 0);
        }
    }

    public void bind(boolean var1) {
        if (GLX.supportsFbo()) {
            EXTFramebufferObject.glBindFramebufferEXT(36160, this.fbo);
            if (var1) {
                GL11.glViewport(0, 0, this.viewportWidth, this.viewportHeight);
            }
        }
    }

    public void unbind() {
        if (GLX.supportsFbo()) {
            EXTFramebufferObject.glBindFramebufferEXT(36160, 0);
        }
    }

    public void setClearColor(float var1, float var2, float var3, float var4) {
        this.clearColor[0] = var1;
        this.clearColor[1] = var2;
        this.clearColor[2] = var3;
        this.clearColor[3] = var4;
    }

    public void draw(int var1, int var2) {
        if (GLX.supportsFbo()) {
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
            this.beginRead();
            float var3 = var1;
            float var4 = var2;
            float var5 = (float)this.viewportWidth / this.textureWidth;
            float var6 = (float)this.viewportHeight / this.textureHeight;
            Tessellator var7 = Tessellator.INSTANCE;
            var7.begin();
            var7.color(-1);
            var7.vertex(0.0, var4, 0.0, 0.0, 0.0);
            var7.vertex(var3, var4, 0.0, var5, 0.0);
            var7.vertex(var3, 0.0, 0.0, var5, var6);
            var7.vertex(0.0, 0.0, 0.0, 0.0, var6);
            var7.end();
            this.endRead();
            GL11.glDepthMask(true);
            GL11.glColorMask(true, true, true, true);
        }
    }

    public void clear() {
        this.bind(true);
        GL11.glClearColor(this.clearColor[0], this.clearColor[1], this.clearColor[2], this.clearColor[3]);
        short var1 = 16384;
        if (this.useDepthAttachment) {
            GL11.glClearDepth(1.0);
            var1 |= 256;
        }

        GL11.glClear(var1);
        this.unbind();
    }
}

