package com.fasterxml.jackson.databind.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class ArrayBuilders$ByteBuilder extends PrimitiveArrayBuilder<byte[]> {
    public final byte[] _constructArray(int var1) {
        return new byte[var1];
    }
}

