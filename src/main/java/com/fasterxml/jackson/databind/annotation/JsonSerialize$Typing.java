package com.fasterxml.jackson.databind.annotation;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum JsonSerialize$Typing {
    DYNAMIC,
    STATIC;
}

