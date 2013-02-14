package com.fasterxml.jackson.databind.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class ArrayBuilders$DoubleBuilder extends PrimitiveArrayBuilder<double[]> {
    public final double[] _constructArray(int var1) {
        return new double[var1];
    }
}

