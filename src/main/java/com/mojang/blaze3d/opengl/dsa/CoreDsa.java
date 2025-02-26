package com.mojang.blaze3d.opengl.dsa;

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
    public void bindFrameBufferTextures(int i, int j, int k, int l) {
        ARBDirectStateAccess.glNamedFramebufferTexture(i, 36064, j, l);
        ARBDirectStateAccess.glNamedFramebufferTexture(i, 36096, k, l);
    }
}

