package net.minecraft.client.texture;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum ClampedTexture {
    REPEAT,
    CLAMP_TO_EDGE;
}

