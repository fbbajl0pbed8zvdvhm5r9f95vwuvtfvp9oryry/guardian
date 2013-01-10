package net.minecraft.client.render.texture;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public interface Sprite {
    @Environment(EnvType.CLIENT)
    int getX();

    @Environment(EnvType.CLIENT)
    int getY();

    @Environment(EnvType.CLIENT)
    float getUMin();

    @Environment(EnvType.CLIENT)
    float getUMax();

    @Environment(EnvType.CLIENT)
    float getU(double d);

    @Environment(EnvType.CLIENT)
    float getVMin();

    @Environment(EnvType.CLIENT)
    float getVMax();

    @Environment(EnvType.CLIENT)
    float getV(double d);

    @Environment(EnvType.CLIENT)
    String getName();

    @Environment(EnvType.CLIENT)
    int getWidth();

    @Environment(EnvType.CLIENT)
    int getHeight();
}

