package com.mojang.blaze3d.textures;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum TextureFormat {
    RGBA8(4),
    RED8(1),
    DEPTH32(4);

    private final int pixelSize;

    TextureFormat(final int i) {
        this.pixelSize = i;
    }

    public int pixelSize() {
        return this.pixelSize;
    }
}

