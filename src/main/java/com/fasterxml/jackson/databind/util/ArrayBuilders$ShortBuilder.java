package com.fasterxml.jackson.databind.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class ArrayBuilders$ShortBuilder extends PrimitiveArrayBuilder<short[]> {
    public final short[] _constructArray(int var1) {
        return new short[var1];
    }
}

