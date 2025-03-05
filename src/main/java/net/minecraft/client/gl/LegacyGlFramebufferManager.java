package net.minecraft.client.gl;

import com.mojang.blaze3d.platform.GlConst;
import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class LegacyGlFramebufferManager implements FramebufferManager {
    @Override
    public int createFramebuffer() {
        return GlStateManager.glGenFramebuffers();
    }

    @Override
    public void setupFramebuffer(int framebuffer, int colorAttachment, int depthAttachment, int mipLevel, boolean bindFramebuffer) {
        GlStateManager._glBindFramebuffer(GlConst.GL_FRAMEBUFFER, framebuffer);
        GlStateManager._glFramebufferTexture2D(GlConst.GL_FRAMEBUFFER, GlConst.GL_COLOR_ATTACHMENT0, GlConst.GL_TEXTURE_2D, colorAttachment, mipLevel);
        GlStateManager._glFramebufferTexture2D(GlConst.GL_FRAMEBUFFER, GlConst.GL_DEPTH_ATTACHMENT, GlConst.GL_TEXTURE_2D, depthAttachment, mipLevel);
        if (!bindFramebuffer) {
            GlStateManager._glBindFramebuffer(GlConst.GL_FRAMEBUFFER, 0);
        }
    }
}

