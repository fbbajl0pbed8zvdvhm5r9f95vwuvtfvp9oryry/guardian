package com.fasterxml.jackson.core.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum BufferRecycler$ByteBufferType {
    READ_IO_BUFFER(4000),
    WRITE_ENCODING_BUFFER(4000),
    WRITE_CONCAT_BUFFER(2000);

    private final int size;

    BufferRecycler$ByteBufferType(int var3) {
        this.size = var3;
    }
}

