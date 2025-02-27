package com.mojang.blaze3d.opengl.dsa;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class EmulatedDsa implements DirectStateAccess {
    @Override
    public int createFrameBufferObject() {
        return GlStateManager.glGenFramebuffers();
    }

    @Override
    public void bindFrameBufferTextures(int i, int j, int k, int l, boolean bl) {
        GlStateManager._glBindFramebuffer(36160, i);
        GlStateManager._glFramebufferTexture2D(36160, 36064, 3553, j, l);
        GlStateManager._glFramebufferTexture2D(36160, 36096, 3553, k, l);
        if (!bl) {
            GlStateManager._glBindFramebuffer(36160, 0);
        }
    }
}

