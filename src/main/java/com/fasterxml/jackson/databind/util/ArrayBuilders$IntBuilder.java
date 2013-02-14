package com.fasterxml.jackson.databind.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class ArrayBuilders$IntBuilder extends PrimitiveArrayBuilder<int[]> {
    public final int[] _constructArray(int var1) {
        return new int[var1];
    }
}

