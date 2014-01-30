package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum BlockRenderer__Rotation {
    FLIP_NONE,
    FLIP_CW,
    FLIP_CCW,
    FLIP_180;
}

