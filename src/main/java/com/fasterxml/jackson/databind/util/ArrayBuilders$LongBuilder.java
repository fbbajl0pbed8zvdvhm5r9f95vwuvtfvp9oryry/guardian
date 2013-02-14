package com.fasterxml.jackson.databind.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class ArrayBuilders$LongBuilder extends PrimitiveArrayBuilder<long[]> {
    public final long[] _constructArray(int var1) {
        return new long[var1];
    }
}

