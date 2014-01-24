package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum BlockLayer {
    SOLID,
    CUTOUT_MIPPED,
    CUTOUT,
    TRANSLUCENT;
}

