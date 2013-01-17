package com.fasterxml.jackson.core;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface FormatSchema {
    String getSchemaType();
}

