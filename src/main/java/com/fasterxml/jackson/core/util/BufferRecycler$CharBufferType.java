package com.fasterxml.jackson.core.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum BufferRecycler$CharBufferType {
    TOKEN_BUFFER(2000),
    CONCAT_BUFFER(2000),
    TEXT_BUFFER(200),
    NAME_COPY_BUFFER(200);

    private final int size;

    BufferRecycler$CharBufferType(int var3) {
        this.size = var3;
    }
}

