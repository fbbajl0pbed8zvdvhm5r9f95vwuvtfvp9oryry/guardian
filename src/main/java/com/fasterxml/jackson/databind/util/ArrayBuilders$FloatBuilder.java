package com.fasterxml.jackson.databind.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class ArrayBuilders$FloatBuilder extends PrimitiveArrayBuilder<float[]> {
    public final float[] _constructArray(int var1) {
        return new float[var1];
    }
}

