package com.fasterxml.jackson.databind.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class ArrayBuilders$BooleanBuilder extends PrimitiveArrayBuilder<boolean[]> {
    public final boolean[] _constructArray(int var1) {
        return new boolean[var1];
    }
}

