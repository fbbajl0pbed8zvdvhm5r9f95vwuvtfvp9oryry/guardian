package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public interface Texture {
    @Environment(EnvType.CLIENT)
    int getWidth();

    @Environment(EnvType.CLIENT)
    int getHeight();

    @Environment(EnvType.CLIENT)
    float getMinU();

    @Environment(EnvType.CLIENT)
    float getMaxU();

    @Environment(EnvType.CLIENT)
    float getFrameU(double d);

    @Environment(EnvType.CLIENT)
    float getMinV();

    @Environment(EnvType.CLIENT)
    float getMaxV();

    @Environment(EnvType.CLIENT)
    float getFrameV(double d);

    @Environment(EnvType.CLIENT)
    String getName();

    @Environment(EnvType.CLIENT)
    int method_5349();

    @Environment(EnvType.CLIENT)
    int method_5350();
}

