package com.mojang.blaze3d.textures;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum TextureFormat {
    RGBA8(32856, 6408, 5121, 4),
    RED8(33321, 6403, 5121, 1),
    DEPTH32(33191, 6402, 5126, 4);

    private final int internalId;
    private final int externalId;
    private final int type;
    private final int pixelSize;

    TextureFormat(final int i, final int j, final int k, final int l) {
        this.internalId = i;
        this.externalId = j;
        this.type = k;
        this.pixelSize = l;
    }

    int glInternalFormatId() {
        return this.internalId;
    }

    int glExternalFormatId() {
        return this.externalId;
    }

    int glType() {
        return this.type;
    }

    public int pixelSize() {
        return this.pixelSize;
    }
}

