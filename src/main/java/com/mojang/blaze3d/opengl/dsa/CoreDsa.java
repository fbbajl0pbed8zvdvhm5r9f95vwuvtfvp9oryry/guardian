package com.mojang.blaze3d.opengl.dsa;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.ARBDirectStateAccess;

@Environment(EnvType.CLIENT)
public class CoreDsa implements DirectStateAccess {
    @Override
    public int createFrameBufferObject() {
        return ARBDirectStateAccess.glCreateFramebuffers();
    }

    @Override
    public void bindFrameBufferTextures(int i, int j, int k, int l, boolean bl) {
        ARBDirectStateAccess.glNamedFramebufferTexture(i, 36064, j, l);
        ARBDirectStateAccess.glNamedFramebufferTexture(i, 36096, k, l);
        if (bl) {
            GlStateManager._glBindFramebuffer(36160, i);
        }
    }
}

