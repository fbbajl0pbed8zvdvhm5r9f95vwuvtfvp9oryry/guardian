package net.minecraft.client.gl;

import com.mojang.blaze3d.opengl.GlConst;
import com.mojang.blaze3d.opengl.GlStateManager;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.ARBDirectStateAccess;
import org.lwjgl.opengl.GLCapabilities;

@Environment(EnvType.CLIENT)
public abstract class FramebufferManager {
    public static FramebufferManager createFramebuffer(GLCapabilities gLCapabilities, Set<String> set) {
        if (gLCapabilities.GL_ARB_direct_state_access && GlBackend.allowGlArbDirectAccess) {
            set.add("GL_ARB_direct_state_access");
            return new FramebufferManager.DirectFramebuffer();
        } else {
            return new FramebufferManager.GlFramebuffer();
        }
    }

    abstract int createFramebuffer();

    abstract void setupFramebuffer(int framebuffer, int colorAttachment, int depthAttachment, int mipLevel, int i);

    abstract void setupBlitFramebuffer(int i, int j, int k, int l, int m, int n, int o, int p, int q, int r, int s, int t);

    @Environment(EnvType.CLIENT)
    static class DirectFramebuffer extends FramebufferManager {
        @Override
        public int createFramebuffer() {
            return ARBDirectStateAccess.glCreateFramebuffers();
        }

        @Override
        public void setupFramebuffer(int framebuffer, int colorAttachment, int depthAttachment, int mipLevel, int i) {
            ARBDirectStateAccess.glNamedFramebufferTexture(framebuffer, GlConst.GL_COLOR_ATTACHMENT0, colorAttachment, mipLevel);
            ARBDirectStateAccess.glNamedFramebufferTexture(framebuffer, GlConst.GL_DEPTH_ATTACHMENT, depthAttachment, mipLevel);
            if (i != 0) {
                GlStateManager._glBindFramebuffer(i, framebuffer);
            }
        }

        @Override
        public void setupBlitFramebuffer(int i, int j, int k, int l, int m, int n, int o, int p, int q, int r, int s, int t) {
            ARBDirectStateAccess.glBlitNamedFramebuffer(i, j, k, l, m, n, o, p, q, r, s, t);
        }
    }

    @Environment(EnvType.CLIENT)
    static class GlFramebuffer extends FramebufferManager {
        @Override
        public int createFramebuffer() {
            return GlStateManager.glGenFramebuffers();
        }

        @Override
        public void setupFramebuffer(int framebuffer, int colorAttachment, int depthAttachment, int mipLevel, int i) {
            int j = i == 0 ? 36009 : i;
            int k = GlStateManager.getFrameBuffer(j);
            GlStateManager._glBindFramebuffer(j, framebuffer);
            GlStateManager._glFramebufferTexture2D(j, 36064, 3553, colorAttachment, mipLevel);
            GlStateManager._glFramebufferTexture2D(j, 36096, 3553, depthAttachment, mipLevel);
            if (i == 0) {
                GlStateManager._glBindFramebuffer(j, k);
            }
        }

        @Override
        public void setupBlitFramebuffer(int i, int j, int k, int l, int m, int n, int o, int p, int q, int r, int s, int t) {
            int u = GlStateManager.getFrameBuffer(36008);
            int v = GlStateManager.getFrameBuffer(36009);
            GlStateManager._glBindFramebuffer(36008, i);
            GlStateManager._glBindFramebuffer(36009, j);
            GlStateManager._glBlitFrameBuffer(k, l, m, n, o, p, q, r, s, t);
            GlStateManager._glBindFramebuffer(36008, u);
            GlStateManager._glBindFramebuffer(36009, v);
        }
    }
}

