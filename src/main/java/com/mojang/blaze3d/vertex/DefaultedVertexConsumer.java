package com.mojang.blaze3d.vertex;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class DefaultedVertexConsumer implements VertexConsumer {
    protected boolean defaultColorSet;
    protected int defaultR = 255;
    protected int defaultG = 255;
    protected int defaultB = 255;
    protected int defaultA = 255;

    @Override
    public void defaultColor(int red, int green, int blue, int alpha) {
        this.defaultR = red;
        this.defaultG = green;
        this.defaultB = blue;
        this.defaultA = alpha;
        this.defaultColorSet = true;
    }

    @Override
    public void unsetDefaultColor() {
        this.defaultColorSet = false;
    }
}

