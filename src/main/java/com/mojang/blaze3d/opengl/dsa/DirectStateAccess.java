package com.mojang.blaze3d.opengl.dsa;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface DirectStateAccess {
    int createFrameBufferObject();

    void bindFrameBufferTextures(int i, int j, int k, int l, boolean bl);
}

