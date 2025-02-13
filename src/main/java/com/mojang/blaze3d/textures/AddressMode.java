package com.mojang.blaze3d.textures;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum AddressMode {
    REPEAT(10497),
    CLAMP_TO_EDGE(33071);

    final int id;

    AddressMode(final int i) {
        this.id = i;
    }
}

