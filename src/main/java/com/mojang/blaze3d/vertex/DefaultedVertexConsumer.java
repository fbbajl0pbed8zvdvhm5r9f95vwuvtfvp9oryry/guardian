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
    public void defaultColor(int defaultR, int defaultG, int defaultB, int defaultA) {
        this.defaultR = defaultR;
        this.defaultG = defaultG;
        this.defaultB = defaultB;
        this.defaultA = defaultA;
        this.defaultColorSet = true;
    }

    @Override
    public void unsetDefaultColor() {
        this.defaultColorSet = false;
    }
}

