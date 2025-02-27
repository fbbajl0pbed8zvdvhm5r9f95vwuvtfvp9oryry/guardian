package net.minecraft.client.gl;

import com.mojang.blaze3d.platform.GlConst;
import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.ARBDirectStateAccess;

@Environment(EnvType.CLIENT)
public class ARBDirectFramebufferManager implements FramebufferManager {
    @Override
    public int makeFramebuffer() {
        return ARBDirectStateAccess.glCreateFramebuffers();
    }

    @Override
    public void setupFramebuffer(int framebuffer, int colorAttachment, int depthAttachment, int mipLevel, boolean bindFramebuffer) {
        ARBDirectStateAccess.glNamedFramebufferTexture(framebuffer, 36064, colorAttachment, mipLevel);
        ARBDirectStateAccess.glNamedFramebufferTexture(framebuffer, 36096, depthAttachment, mipLevel);
        if (bindFramebuffer) {
            GlStateManager._glBindFramebuffer(GlConst.GL_FRAMEBUFFER, framebuffer);
        }
    }
}

