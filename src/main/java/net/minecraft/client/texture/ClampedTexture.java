package net.minecraft.client.texture;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum ClampedTexture {
    REPEAT(10497),
    CLAMP_TO_EDGE(33071);

    final int identifier;

    ClampedTexture(final int id) {
        this.identifier = id;
    }
}

