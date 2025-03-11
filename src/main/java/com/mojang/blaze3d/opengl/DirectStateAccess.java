package com.mojang.blaze3d.opengl;

import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.ARBDirectStateAccess;
import org.lwjgl.opengl.GLCapabilities;

@Environment(EnvType.CLIENT)
public abstract class DirectStateAccess {
    public static DirectStateAccess create(GLCapabilities gLCapabilities, Set<String> set) {
        if (gLCapabilities.GL_ARB_direct_state_access && GlDevice.USE_GL_ARB_direct_state_access) {
            set.add("GL_ARB_direct_state_access");
            return new DirectStateAccess.Core();
        } else {
            return new DirectStateAccess.Emulated();
        }
    }

    abstract int createFrameBufferObject();

    abstract void bindFrameBufferTextures(int i, int j, int k, int l, int m);

    abstract void blitFrameBuffers(int i, int j, int k, int l, int m, int n, int o, int p, int q, int r, int s, int t);

    @Environment(EnvType.CLIENT)
    static class Core extends DirectStateAccess {
        @Override
        public int createFrameBufferObject() {
            return ARBDirectStateAccess.glCreateFramebuffers();
        }

        @Override
        public void bindFrameBufferTextures(int i, int j, int k, int l, int m) {
            ARBDirectStateAccess.glNamedFramebufferTexture(i, 36064, j, l);
            ARBDirectStateAccess.glNamedFramebufferTexture(i, 36096, k, l);
            if (m != 0) {
                GlStateManager._glBindFramebuffer(m, i);
            }
        }

        @Override
        public void blitFrameBuffers(int i, int j, int k, int l, int m, int n, int o, int p, int q, int r, int s, int t) {
            ARBDirectStateAccess.glBlitNamedFramebuffer(i, j, k, l, m, n, o, p, q, r, s, t);
        }
    }

    @Environment(EnvType.CLIENT)
    static class Emulated extends DirectStateAccess {
        @Override
        public int createFrameBufferObject() {
            return GlStateManager.glGenFramebuffers();
        }

        @Override
        public void bindFrameBufferTextures(int i, int j, int k, int l, int m) {
            int n = m == 0 ? 36009 : m;
            int o = GlStateManager.getFrameBuffer(n);
            GlStateManager._glBindFramebuffer(n, i);
            GlStateManager._glFramebufferTexture2D(n, 36064, 3553, j, l);
            GlStateManager._glFramebufferTexture2D(n, 36096, 3553, k, l);
            if (m == 0) {
                GlStateManager._glBindFramebuffer(n, o);
            }
        }

        @Override
        public void blitFrameBuffers(int i, int j, int k, int l, int m, int n, int o, int p, int q, int r, int s, int t) {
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

