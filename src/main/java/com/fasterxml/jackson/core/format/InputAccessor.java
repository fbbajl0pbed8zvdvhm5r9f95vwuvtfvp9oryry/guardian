package com.fasterxml.jackson.core.format;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface InputAccessor {
    boolean hasMoreBytes();

    byte nextByte();

    void reset();
}

